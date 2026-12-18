package com.houseilla.houseillabackend.service;

import com.houseilla.houseillabackend.model.Advertisement;
import com.houseilla.houseillabackend.model.AdvertisementDetailDTO;
import com.houseilla.houseillabackend.model.AdvertisementImage;
import com.houseilla.houseillabackend.model.Advertiser;
import com.houseilla.houseillabackend.model.FlatDetail;
import com.houseilla.houseillabackend.model.HouseDetail;
import com.houseilla.houseillabackend.model.LandDetail;
import com.houseilla.houseillabackend.model.LandSearch;
import com.houseilla.houseillabackend.model.OfficeDetail;
import com.houseilla.houseillabackend.model.PropertySearchRequest;
import com.houseilla.houseillabackend.model.ShopDetail;
import com.houseilla.houseillabackend.model.WarehouseDetail;
import com.houseilla.houseillabackend.model.enums.AdvertisementPremiumStatus;
import com.houseilla.houseillabackend.model.enums.AdvertisementPropertyType;
import com.houseilla.houseillabackend.model.enums.AdvertisementPurpose;
import com.houseilla.houseillabackend.model.enums.AdvertisementStatus;
import com.houseilla.houseillabackend.model.enums.AdvertisementVerificationStatus;
import com.houseilla.houseillabackend.model.enums.AdvertiserType;
import com.houseilla.houseillabackend.repository.AdvertisementImageRepository;
import com.houseilla.houseillabackend.repository.AdvertisementRepository;
import com.houseilla.houseillabackend.repository.AdvertiserRepository;
import com.houseilla.houseillabackend.repository.FlatDetailRepository;
import com.houseilla.houseillabackend.repository.HouseDetailRepository;
import com.houseilla.houseillabackend.repository.LandDetailRepository;
import com.houseilla.houseillabackend.repository.OfficeDetailRepository;
import com.houseilla.houseillabackend.repository.ShopDetailRepository;
import com.houseilla.houseillabackend.repository.WarehouseDetailRepository;
import com.houseilla.houseillabackend.repository.WishlistRepository;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdvertisementService {

    private final AdvertisementRepository advertisementRepository;
    private final LandDetailRepository landDetailRepository;
    private final FlatDetailRepository flatDetailRepository;
    private final HouseDetailRepository houseDetailRepository;
    private final OfficeDetailRepository officeDetailRepository;
    private final ShopDetailRepository shopDetailRepository;
    private final WarehouseDetailRepository warehouseDetailRepository;
    private final AdvertisementImageRepository advertisementImageRepository;
    private final AdvertiserRepository advertiserRepository;
    private final WishlistRepository wishlistRepository;

    public List<Advertisement> getAdvertisementsByAdvertiserId(Long advertiserId) {
        log.info("Fetching all advertisements for advertiser ID: {}", advertiserId);
        return advertisementRepository.findByAdvertiserId(advertiserId);
    }

    @Transactional(readOnly = true)
    public Page<AdvertisementDetailDTO> searchActiveAdvertisements(PropertySearchRequest req) {
        String searchLower = (req.getQ() != null) ? req.getQ().trim().toLowerCase() : "";
        String advertiserSearchLower = (req.getAdvertiserName() != null)
                ? req.getAdvertiserName().trim().toLowerCase()
                : "";
        List<String> cleanPincodes = (req.getPincodes() != null)
                ? req.getPincodes().stream().map(String::trim).filter(s -> !s.isEmpty()).toList()
                : List.of();

        LandSearch landSearch = req.getLandSearch();

        Specification<Advertisement> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only ACTIVE listings appear in public search
            predicates.add(cb.equal(root.get("listingStatus"), AdvertisementStatus.ACTIVE));

            // Scope filters
            if (req.getIsPremium() != null && req.getIsPremium() == AdvertisementPremiumStatus.PREMIUM.ordinal()) {
                predicates.add(cb.equal(root.get("isPremium"), AdvertisementPremiumStatus.PREMIUM));
            }
            if (req.getIsVerified() != null
                    && req.getIsVerified() == AdvertisementVerificationStatus.VERIFIED.ordinal()) {
                predicates.add(cb.equal(root.get("isVerified"), AdvertisementVerificationStatus.VERIFIED));
            }

            // Advertiser filters
            Predicate advertiserPredicate = buildAdvertiserPredicate(
                    cb, query, root, advertiserSearchLower, req.getAdvertiserTypes());
            if (advertiserPredicate != null) {
                predicates.add(advertiserPredicate);
            }

            // Transaction Purpose filter (always array `purposes[]`)
            AdvertisementPurpose[] allPurposes = AdvertisementPurpose.values();
            if (req.getPurposes() != null && !req.getPurposes().isEmpty()) {
                List<AdvertisementPurpose> matchedPurposes = req.getPurposes().stream()
                        .filter(p -> p != null && p >= 0 && p < allPurposes.length)
                        .map(p -> allPurposes[p])
                        .toList();
                if (!matchedPurposes.isEmpty()) {
                    predicates.add(root.get("purpose").in(matchedPurposes));
                }
            }

            // Property Type + Polymorphic LandSearch filters
            List<AdvertisementPropertyType> matchedTypes = List.of();
            if (req.getTypes() != null && !req.getTypes().isEmpty()) {
                AdvertisementPropertyType[] allTypes = AdvertisementPropertyType.values();
                matchedTypes = req.getTypes().stream()
                        .filter(t -> t != null && t >= 0 && t < allTypes.length)
                        .map(t -> allTypes[t])
                        .distinct()
                        .toList();
            }

            Predicate typeAndDetailsPredicate = buildPropertyTypeAndDetailPredicate(
                    cb, query, root, matchedTypes, landSearch);
            if (typeAndDetailsPredicate != null) {
                predicates.add(typeAndDetailsPredicate);
            }

            // Area range filter (in Sq. Ft.)
            if (req.getMinArea() != null || req.getMaxArea() != null) {
                Predicate areaPredicate = buildAreaRangePredicate(
                        cb, query, root, req.getMinArea(), req.getMaxArea());
                if (areaPredicate != null) {
                    predicates.add(areaPredicate);
                }
            }

            // Purpose-aware Budget filter
            Predicate budgetPredicate = buildBudgetPredicate(
                    cb, root, req.getPurposes(),
                    req.getMinBudget(), req.getMaxBudget(),
                    req.getSaleMin(), req.getSaleMax(),
                    req.getRentMin(), req.getRentMax(),
                    req.getLeaseMin(), req.getLeaseMax());
            if (budgetPredicate != null) {
                predicates.add(budgetPredicate);
            }

            // Location filter (`pincodes[]` OR free-text `q`)
            Predicate locationPredicate = buildLocationPredicate(cb, root, cleanPincodes, searchLower);
            if (locationPredicate != null) {
                predicates.add(locationPredicate);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        int safePage = Math.max(req.getPage(), 0);
        int safeSize = Math.max(req.getSize(), 1);
        Sort sort = Sort.by(
                Sort.Order.desc("isPremium"),
                Sort.Order.desc("id"));
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<Advertisement> adPage = advertisementRepository.findAll(spec, pageable);
        List<AdvertisementDetailDTO> hydratedContent = attachPropertyDetails(adPage.getContent());

        return new PageImpl<>(hydratedContent, pageable, adPage.getTotalElements());
    }

    private Predicate buildAdvertiserPredicate(
            CriteriaBuilder cb,
            CriteriaQuery<?> query,
            Root<Advertisement> root,
            String advertiserSearchLower,
            List<Integer> advertiserTypes) {

        boolean hasName = !advertiserSearchLower.isEmpty();
        List<AdvertiserType> matchedAdvTypes = List.of();
        if (advertiserTypes != null && !advertiserTypes.isEmpty()) {
            AdvertiserType[] allAdvTypes = AdvertiserType.values();
            matchedAdvTypes = advertiserTypes.stream()
                    .filter(t -> t != null && t >= 0 && t < allAdvTypes.length)
                    .map(t -> allAdvTypes[t])
                    .toList();
        }
        boolean hasTypes = !matchedAdvTypes.isEmpty();

        if (!hasName && !hasTypes) {
            return null;
        }

        Subquery<Long> sub = query.subquery(Long.class);
        Root<Advertiser> advRoot = sub.from(Advertiser.class);
        sub.select(advRoot.get("id"));

        List<Predicate> advPreds = new ArrayList<>();
        if (hasName) {
            advPreds.add(cb.like(cb.lower(cb.coalesce(advRoot.get("name"), "")), "%" + advertiserSearchLower + "%"));
        }
        if (hasTypes) {
            advPreds.add(advRoot.get("advertiserType").in(matchedAdvTypes));
        }
        sub.where(cb.and(advPreds.toArray(new Predicate[0])));

        return root.get("advertiserId").in(sub);
    }

    private List<String> cleanStrings(List<String> values) {
        if (values == null)
            return List.of();
        return values.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private Predicate buildPropertyTypeAndDetailPredicate(
            CriteriaBuilder cb,
            CriteriaQuery<?> query,
            Root<Advertisement> root,
            List<AdvertisementPropertyType> matchedTypes,
            LandSearch landSearch) {

        List<String> cLandFacings = (landSearch != null) ? cleanStrings(landSearch.getRoadFacings()) : List.of();
        List<String> cLandTypes = (landSearch != null) ? cleanStrings(landSearch.getLandTypes()) : List.of();
        Integer minLandRoadWidth = (landSearch != null) ? landSearch.getMinRoadWidth() : null;
        Boolean landBoundaryWall = (landSearch != null) ? landSearch.getBoundaryWall() : null;
        Boolean landCornerPlot = (landSearch != null) ? landSearch.getCornerPlot() : null;

        boolean hasLandFilter = !cLandFacings.isEmpty()
                || !cLandTypes.isEmpty()
                || minLandRoadWidth != null
                || Boolean.TRUE.equals(landBoundaryWall)
                || Boolean.TRUE.equals(landCornerPlot);

        if (matchedTypes.isEmpty() && !hasLandFilter) {
            return null;
        }

        List<AdvertisementPropertyType> effectiveTypes = matchedTypes.isEmpty()
                ? List.of(AdvertisementPropertyType.PRIVATE_LAND, AdvertisementPropertyType.COMMERCIAL_LAND)
                : matchedTypes;

        List<Predicate> perTypeBranches = new ArrayList<>();
        for (AdvertisementPropertyType type : effectiveTypes) {
            Predicate typeMatch = cb.equal(root.get("propertyType"), type);
            if ((type == AdvertisementPropertyType.PRIVATE_LAND
                    || type == AdvertisementPropertyType.COMMERCIAL_LAND) && hasLandFilter) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<LandDetail> ld = sub.from(LandDetail.class);
                List<Predicate> subPreds = new ArrayList<>();
                subPreds.add(cb.equal(ld.get("advertisementId"), root.get("id")));
                if (!cLandFacings.isEmpty()) {
                    subPreds.add(cb.lower(cb.trim(ld.get("roadFacing"))).in(cLandFacings));
                }
                if (!cLandTypes.isEmpty()) {
                    subPreds.add(cb.lower(cb.trim(ld.get("landType"))).in(cLandTypes));
                }
                if (minLandRoadWidth != null) {
                    subPreds.add(cb.greaterThanOrEqualTo(ld.get("roadWidth"), minLandRoadWidth));
                }
                if (Boolean.TRUE.equals(landBoundaryWall)) {
                    subPreds.add(cb.isTrue(ld.get("boundaryWall")));
                }
                if (Boolean.TRUE.equals(landCornerPlot)) {
                    subPreds.add(cb.isTrue(ld.get("cornerPlot")));
                }
                sub.select(ld.get("advertisementId")).where(cb.and(subPreds.toArray(new Predicate[0])));
                perTypeBranches.add(cb.and(typeMatch, cb.exists(sub)));
            } else {
                perTypeBranches.add(typeMatch);
            }
        }
        return cb.or(perTypeBranches.toArray(new Predicate[0]));
    }

    private Predicate buildAreaRangePredicate(
            CriteriaBuilder cb,
            CriteriaQuery<?> query,
            Root<Advertisement> root,
            Integer minArea,
            Integer maxArea) {

        List<Predicate> areaBranches = new ArrayList<>();

        Subquery<Long> flatSub = query.subquery(Long.class);
        Root<FlatDetail> fRoot = flatSub.from(FlatDetail.class);
        flatSub.select(fRoot.get("advertisementId"));
        List<Predicate> fPreds = new ArrayList<>();
        if (minArea != null)
            fPreds.add(cb.greaterThanOrEqualTo(fRoot.get("carpetArea"), minArea));
        if (maxArea != null)
            fPreds.add(cb.lessThanOrEqualTo(fRoot.get("carpetArea"), maxArea));
        flatSub.where(cb.and(fPreds.toArray(new Predicate[0])));
        areaBranches.add(
                cb.and(cb.equal(root.get("propertyType"), AdvertisementPropertyType.FLAT), root.get("id").in(flatSub)));

        Subquery<Long> houseSub = query.subquery(Long.class);
        Root<HouseDetail> hRoot = houseSub.from(HouseDetail.class);
        houseSub.select(hRoot.get("advertisementId"));
        List<Predicate> hPreds = new ArrayList<>();
        if (minArea != null)
            hPreds.add(cb.greaterThanOrEqualTo(cb.coalesce(hRoot.get("carpetArea"), hRoot.get("landArea")), minArea));
        if (maxArea != null)
            hPreds.add(cb.lessThanOrEqualTo(cb.coalesce(hRoot.get("carpetArea"), hRoot.get("landArea")), maxArea));
        houseSub.where(cb.and(hPreds.toArray(new Predicate[0])));
        areaBranches.add(cb.and(cb.equal(root.get("propertyType"), AdvertisementPropertyType.HOUSE),
                root.get("id").in(houseSub)));

        Subquery<Long> landSub = query.subquery(Long.class);
        Root<LandDetail> lRoot = landSub.from(LandDetail.class);
        landSub.select(lRoot.get("advertisementId"));
        List<Predicate> lPreds = new ArrayList<>();
        if (minArea != null)
            lPreds.add(cb.greaterThanOrEqualTo(lRoot.get("landArea"), minArea));
        if (maxArea != null)
            lPreds.add(cb.lessThanOrEqualTo(lRoot.get("landArea"), maxArea));
        landSub.where(cb.and(lPreds.toArray(new Predicate[0])));
        areaBranches.add(cb.and(
                root.get("propertyType").in(AdvertisementPropertyType.PRIVATE_LAND,
                        AdvertisementPropertyType.COMMERCIAL_LAND),
                root.get("id").in(landSub)));

        Subquery<Long> offSub = query.subquery(Long.class);
        Root<OfficeDetail> oRoot = offSub.from(OfficeDetail.class);
        offSub.select(oRoot.get("advertisementId"));
        List<Predicate> oPreds = new ArrayList<>();
        if (minArea != null)
            oPreds.add(cb.greaterThanOrEqualTo(oRoot.get("area"), minArea));
        if (maxArea != null)
            oPreds.add(cb.lessThanOrEqualTo(oRoot.get("area"), maxArea));
        offSub.where(cb.and(oPreds.toArray(new Predicate[0])));
        areaBranches.add(cb.and(cb.equal(root.get("propertyType"), AdvertisementPropertyType.OFFICE),
                root.get("id").in(offSub)));

        Subquery<Long> shopSub = query.subquery(Long.class);
        Root<ShopDetail> sRoot = shopSub.from(ShopDetail.class);
        shopSub.select(sRoot.get("advertisementId"));
        List<Predicate> sPreds = new ArrayList<>();
        if (minArea != null)
            sPreds.add(cb.greaterThanOrEqualTo(sRoot.get("area"), minArea));
        if (maxArea != null)
            sPreds.add(cb.lessThanOrEqualTo(sRoot.get("area"), maxArea));
        shopSub.where(cb.and(sPreds.toArray(new Predicate[0])));
        areaBranches.add(
                cb.and(cb.equal(root.get("propertyType"), AdvertisementPropertyType.SHOP), root.get("id").in(shopSub)));

        Subquery<Long> whSub = query.subquery(Long.class);
        Root<WarehouseDetail> wRoot = whSub.from(WarehouseDetail.class);
        whSub.select(wRoot.get("advertisementId"));
        List<Predicate> wPreds = new ArrayList<>();
        if (minArea != null)
            wPreds.add(cb.greaterThanOrEqualTo(wRoot.get("area"), minArea));
        if (maxArea != null)
            wPreds.add(cb.lessThanOrEqualTo(wRoot.get("area"), maxArea));
        whSub.where(cb.and(wPreds.toArray(new Predicate[0])));
        areaBranches.add(cb.and(cb.equal(root.get("propertyType"), AdvertisementPropertyType.WAREHOUSE),
                root.get("id").in(whSub)));

        return cb.or(areaBranches.toArray(new Predicate[0]));
    }

    @Transactional(readOnly = true)
    public AdvertisementDetailDTO getAdvertisementDetailById(Long id) {
        Advertisement ad = getAdvertisementById(id);
        return attachPropertyDetails(List.of(ad)).get(0);
    }

    public List<AdvertisementDetailDTO> attachPropertyDetails(List<Advertisement> ads) {
        if (ads == null || ads.isEmpty()) {
            return List.of();
        }

        List<Long> landIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.PRIVATE_LAND
                        || a.getPropertyType() == AdvertisementPropertyType.COMMERCIAL_LAND)
                .map(Advertisement::getId).toList();
        List<Long> flatIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.FLAT)
                .map(Advertisement::getId).toList();
        List<Long> houseIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.HOUSE)
                .map(Advertisement::getId).toList();
        List<Long> officeIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.OFFICE)
                .map(Advertisement::getId).toList();
        List<Long> shopIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.SHOP)
                .map(Advertisement::getId).toList();
        List<Long> warehouseIds = ads.stream()
                .filter(a -> a.getPropertyType() == AdvertisementPropertyType.WAREHOUSE)
                .map(Advertisement::getId).toList();
        List<Long> advertiserIds = ads.stream()
                .map(Advertisement::getAdvertiserId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<Integer> intAdIds = ads.stream()
                .map(a -> a.getId().intValue())
                .toList();

        Map<Long, LandDetail> landMap = landIds.isEmpty() ? Map.of()
                : landDetailRepository.findByAdvertisementIdIn(landIds).stream()
                        .collect(Collectors.toMap(LandDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, FlatDetail> flatMap = flatIds.isEmpty() ? Map.of()
                : flatDetailRepository.findByAdvertisementIdIn(flatIds).stream()
                        .collect(Collectors.toMap(FlatDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, HouseDetail> houseMap = houseIds.isEmpty() ? Map.of()
                : houseDetailRepository.findByAdvertisementIdIn(houseIds).stream()
                        .collect(Collectors.toMap(HouseDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, OfficeDetail> officeMap = officeIds.isEmpty() ? Map.of()
                : officeDetailRepository.findByAdvertisementIdIn(officeIds).stream()
                        .collect(Collectors.toMap(OfficeDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, ShopDetail> shopMap = shopIds.isEmpty() ? Map.of()
                : shopDetailRepository.findByAdvertisementIdIn(shopIds).stream()
                        .collect(Collectors.toMap(ShopDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, WarehouseDetail> warehouseMap = warehouseIds.isEmpty() ? Map.of()
                : warehouseDetailRepository.findByAdvertisementIdIn(warehouseIds).stream()
                        .collect(Collectors.toMap(WarehouseDetail::getAdvertisementId, d -> d, (a, b) -> a));
        Map<Long, Advertiser> advertiserMap = advertiserIds.isEmpty() ? Map.of()
                : advertiserRepository.findAllById(advertiserIds).stream()
                        .collect(Collectors.toMap(Advertiser::getId, a -> a, (a, b) -> a));
        Map<Integer, AdvertisementImage> coverImageMap = intAdIds.isEmpty() ? Map.of()
                : advertisementImageRepository.findByAdvertisementIdInOrderByFileIdAsc(intAdIds).stream()
                        .filter(img -> img.getType() == null || !img.getType().startsWith("video/"))
                        .collect(Collectors.toMap(
                                AdvertisementImage::getAdvertisementId,
                                img -> img,
                                (first, second) -> first));

        return ads.stream().map(ad -> {
            Long adId = ad.getId();
            Advertiser adv = (ad.getAdvertiserId() != null) ? advertiserMap.get(ad.getAdvertiserId()) : null;
            return AdvertisementDetailDTO.builder()
                    .advertisement(ad)
                    .landDetail(landMap.get(adId))
                    .flatDetail(flatMap.get(adId))
                    .houseDetail(houseMap.get(adId))
                    .officeDetail(officeMap.get(adId))
                    .shopDetail(shopMap.get(adId))
                    .warehouseDetail(warehouseMap.get(adId))
                    .coverImage(coverImageMap.get(adId.intValue()))
                    .advertiserName(adv != null ? adv.getName() : null)
                    .advertiserType(adv != null ? adv.getAdvertiserType() : null)
                    .build();
        }).toList();

    }

    private Predicate buildPriceBounds(CriteriaBuilder cb, Root<Advertisement> root, BigDecimal min, BigDecimal max) {
        List<Predicate> bounds = new ArrayList<>();
        if (min != null)
            bounds.add(cb.greaterThanOrEqualTo(root.get("price"), min));
        if (max != null)
            bounds.add(cb.lessThanOrEqualTo(root.get("price"), max));
        return bounds.isEmpty() ? null : cb.and(bounds.toArray(new Predicate[0]));
    }

    private Predicate buildBudgetPredicate(
            CriteriaBuilder cb,
            Root<Advertisement> root,
            List<Integer> purposes,
            BigDecimal minBudget,
            BigDecimal maxBudget,
            BigDecimal saleMin,
            BigDecimal saleMax,
            BigDecimal rentMin,
            BigDecimal rentMax,
            BigDecimal leaseMin,
            BigDecimal leaseMax) {
        if (minBudget != null || maxBudget != null) {
            return buildPriceBounds(cb, root, minBudget, maxBudget);
        }
        boolean hasMultiRanges = saleMin != null || saleMax != null
                || rentMin != null || rentMax != null
                || leaseMin != null || leaseMax != null;
        if (hasMultiRanges) {
            List<Integer> activePurposes = (purposes != null && !purposes.isEmpty())
                    ? purposes
                    : List.of(0, 1, 2);
            List<Predicate> perPurposeOrs = new ArrayList<>();

            for (Integer p : activePurposes) {
                if (p == null)
                    continue;
                if (p == AdvertisementPurpose.SALE.ordinal()) {
                    Predicate pBound = buildPriceBounds(cb, root, saleMin, saleMax);
                    perPurposeOrs.add(pBound != null
                            ? cb.and(cb.equal(root.get("purpose"), AdvertisementPurpose.SALE), pBound)
                            : cb.equal(root.get("purpose"), AdvertisementPurpose.SALE));
                } else if (p == AdvertisementPurpose.RENT.ordinal()) {
                    Predicate pBound = buildPriceBounds(cb, root, rentMin, rentMax);
                    perPurposeOrs.add(pBound != null
                            ? cb.and(cb.equal(root.get("purpose"), AdvertisementPurpose.RENT), pBound)
                            : cb.equal(root.get("purpose"), AdvertisementPurpose.RENT));
                } else if (p == AdvertisementPurpose.LEASE.ordinal()) {
                    Predicate pBound = buildPriceBounds(cb, root, leaseMin, leaseMax);
                    perPurposeOrs.add(pBound != null
                            ? cb.and(cb.equal(root.get("purpose"), AdvertisementPurpose.LEASE), pBound)
                            : cb.equal(root.get("purpose"), AdvertisementPurpose.LEASE));
                }
            }
            return perPurposeOrs.isEmpty() ? null : cb.or(perPurposeOrs.toArray(new Predicate[0]));
        }
        return null;
    }

    private Predicate buildLocationPredicate(
            CriteriaBuilder cb,
            Root<Advertisement> root,
            List<String> pincodes,
            String q) {
        List<Predicate> locationOrs = new ArrayList<>();

        if (!pincodes.isEmpty()) {
            locationOrs.add(cb.trim(root.get("pincode")).in(pincodes));
        }
        if (!q.isEmpty()) {
            String pattern = "%" + q + "%";
            locationOrs.add(cb.like(cb.lower(cb.coalesce(root.get("areaName"), "")), pattern));
            locationOrs.add(cb.like(cb.lower(cb.coalesce(root.get("addressLine1"), "")), pattern));
            locationOrs.add(cb.like(cb.lower(cb.coalesce(root.get("addressLine2"), "")), pattern));
            locationOrs.add(cb.like(cb.lower(cb.coalesce(root.get("district"), "")), pattern));
            locationOrs.add(cb.like(cb.lower(cb.coalesce(root.get("pincode"), "")), pattern));
        }
        return locationOrs.isEmpty() ? null : cb.or(locationOrs.toArray(new Predicate[0]));
    }

    @Transactional(readOnly = true)
    public Advertisement getAdvertisementById(Long id) {
        return advertisementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Advertisement record with ID " + id + " not found."));
    }

    @Transactional
    public Advertisement saveAdvertisement(Advertisement advertisement) {
        if (advertisement.getId() == null || advertisement.getId() == 0) {
            advertisement.setId(null);
            advertisement.setListingStatus(AdvertisementStatus.DRAFT);

            if (advertisement.getIsPremium() == null) {
                advertisement.setIsPremium(AdvertisementPremiumStatus.STANDARD);
            }
            if (advertisement.getIsVerified() == null) {
                advertisement.setIsVerified(AdvertisementVerificationStatus.UNVERIFIED);
            }

            log.info("Persisting a new draft advertisement listing baseline row.");
            return advertisementRepository.save(advertisement);
        }

        return advertisementRepository.findById(advertisement.getId())
                .map(existingRecord -> {
                    log.info("Updating existing advertisement record ID: {}", advertisement.getId());
                    existingRecord.setPrice(advertisement.getPrice());
                    existingRecord.setDescription(advertisement.getDescription());
                    existingRecord.setPropertyNumber(advertisement.getPropertyNumber());
                    existingRecord.setAreaName(advertisement.getAreaName());
                    existingRecord.setAddressLine1(advertisement.getAddressLine1());
                    existingRecord.setAddressLine2(advertisement.getAddressLine2());
                    existingRecord.setDistrict(advertisement.getDistrict());
                    existingRecord.setPincode(advertisement.getPincode());
                    existingRecord.setLatitude(advertisement.getLatitude());
                    existingRecord.setLongitude(advertisement.getLongitude());
                    if (advertisement.getIsPremium() != null) {
                        existingRecord.setIsPremium(advertisement.getIsPremium());
                    }
                    if (advertisement.getIsVerified() != null) {
                        existingRecord.setIsVerified(advertisement.getIsVerified());
                    }
                    existingRecord.setPropertyType(advertisement.getPropertyType());
                    existingRecord.setPurpose(advertisement.getPurpose());

                    if (advertisement.getListingStatus() != null) {
                        existingRecord.setListingStatus(advertisement.getListingStatus());
                    }

                    return advertisementRepository.save(existingRecord);
                })
                .orElseThrow(() -> new IllegalArgumentException(
                        "Advertisement record with ID " + advertisement.getId() + " not found."));
    }

    @Transactional
    public void deleteAdvertisement(Long id) {
        Advertisement existing = advertisementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Advertisement record with ID " + id + " not found."));

        log.info("Deleting media, property details, and advertisement record for ID: {} (Type: {})", id,
                existing.getPropertyType());

        advertisementImageRepository.deleteByAdvertisementId(id.intValue());

        if (existing.getPropertyType() != null) {
            switch (existing.getPropertyType()) {
                case PRIVATE_LAND:
                case COMMERCIAL_LAND:
                    landDetailRepository.deleteByAdvertisementId(id);
                    break;
                case FLAT:
                    flatDetailRepository.deleteByAdvertisementId(id);
                    break;
                case HOUSE:
                    houseDetailRepository.deleteByAdvertisementId(id);
                    break;
                case OFFICE:
                    officeDetailRepository.deleteByAdvertisementId(id);
                    break;
                case SHOP:
                    shopDetailRepository.deleteByAdvertisementId(id);
                    break;
                case WAREHOUSE:
                    warehouseDetailRepository.deleteByAdvertisementId(id);
                    break;
            }
        }

        advertisementRepository.delete(existing);
        log.info("Successfully deleted advertisement ID: {}", id);

        wishlistRepository.deleteByAdvertisementId(id);
    }

    @Transactional
    public LandDetail saveLandDetail(LandDetail landDetail) {
        landDetailRepository.findByAdvertisementId(landDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    landDetailRepository.delete(existing);
                    landDetailRepository.flush();
                });

        landDetail.setId(null);
        return landDetailRepository.save(landDetail);
    }

    @Transactional
    public FlatDetail saveFlatDetail(FlatDetail flatDetail) {
        flatDetailRepository.findByAdvertisementId(flatDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    flatDetailRepository.delete(existing);
                    flatDetailRepository.flush();
                });

        flatDetail.setId(null);
        return flatDetailRepository.save(flatDetail);
    }

    @Transactional
    public HouseDetail saveHouseDetail(HouseDetail houseDetail) {
        houseDetailRepository.findByAdvertisementId(houseDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    houseDetailRepository.delete(existing);
                    houseDetailRepository.flush();
                });

        houseDetail.setId(null);
        return houseDetailRepository.save(houseDetail);
    }

    @Transactional
    public OfficeDetail saveOfficeDetail(OfficeDetail officeDetail) {
        officeDetailRepository.findByAdvertisementId(officeDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    officeDetailRepository.delete(existing);
                    officeDetailRepository.flush();
                });

        officeDetail.setId(null);
        return officeDetailRepository.save(officeDetail);
    }

    @Transactional
    public ShopDetail saveShopDetail(ShopDetail shopDetail) {
        shopDetailRepository.findByAdvertisementId(shopDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    shopDetailRepository.delete(existing);
                    shopDetailRepository.flush();
                });

        shopDetail.setId(null);
        return shopDetailRepository.save(shopDetail);
    }

    @Transactional
    public WarehouseDetail saveWarehouseDetail(WarehouseDetail warehouseDetail) {
        warehouseDetailRepository.findByAdvertisementId(warehouseDetail.getAdvertisementId())
                .ifPresent(existing -> {
                    warehouseDetailRepository.delete(existing);
                    warehouseDetailRepository.flush();
                });

        warehouseDetail.setId(null);
        return warehouseDetailRepository.save(warehouseDetail);
    }

    @Transactional(readOnly = true)
    public List<AdvertisementImage> getAdvertisementImages(int advertisementId) {
        return advertisementImageRepository.findByAdvertisementId(advertisementId);
    }

    @Transactional
    public List<AdvertisementImage> saveAdvertisementImages(int advertisementId, List<AdvertisementImage> images) {
        for (AdvertisementImage image : images) {
            image.setFileId(0);
            image.setAdvertisementId(advertisementId);
        }
        return advertisementImageRepository.saveAll(images);
    }

    @Transactional
    public void deleteAdvertisementImage(int fileId) {
        advertisementImageRepository.deleteById(fileId);
    }

    @Transactional
    public AdvertisementImage updateAdvertisementImageLabel(int fileId, String newName) {
        AdvertisementImage image = advertisementImageRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("Media item not found with ID: " + fileId));
        image.setName(newName);
        return advertisementImageRepository.save(image);
    }
}