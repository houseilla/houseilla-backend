package com.houseilla.houseillabackend.service;

import com.houseilla.houseillabackend.model.Advertisement;
import com.houseilla.houseillabackend.model.AdvertisementDetailDTO;
import com.houseilla.houseillabackend.model.WishlistItem;
import com.houseilla.houseillabackend.model.enums.AdvertisementStatus;
import com.houseilla.houseillabackend.repository.AdvertisementRepository;
import com.houseilla.houseillabackend.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final AdvertisementRepository advertisementRepository;
    private final AdvertisementService advertisementService;

    private String normalizeEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Authenticated user email is required.");
        }
        return email.trim().toLowerCase();
    }

    @Transactional(readOnly = true)
    public List<Long> getWishlistedIds(String email) {
        String cleanEmail = normalizeEmail(email);
        return wishlistRepository.findAdvertisementIdsByUserEmail(cleanEmail);
    }

    @Transactional(readOnly = true)
    public List<AdvertisementDetailDTO> getWishlistedProperties(String email) {
        String cleanEmail = normalizeEmail(email);
        List<Long> orderedAdIds = wishlistRepository.findAdvertisementIdsByUserEmail(cleanEmail);
        if (orderedAdIds.isEmpty()) {
            return List.of();
        }

        Map<Long, Advertisement> activeAdsById = advertisementRepository.findAllById(orderedAdIds).stream()
                .filter(ad -> ad.getListingStatus() == AdvertisementStatus.ACTIVE)
                .collect(Collectors.toMap(Advertisement::getId, Function.identity()));

        List<Advertisement> orderedActiveAds = orderedAdIds.stream()
                .map(activeAdsById::get)
                .filter(Objects::nonNull)
                .toList();

        return advertisementService.attachPropertyDetails(orderedActiveAds);
    }

    @Transactional
    public boolean toggleWishlist(String email, Long advertisementId) {
        String cleanEmail = normalizeEmail(email);
        if (advertisementId == null || !advertisementRepository.existsById(advertisementId)) {
            throw new IllegalArgumentException("Property with ID " + advertisementId + " does not exist.");
        }

        return wishlistRepository.findByUserEmailAndAdvertisementId(cleanEmail, advertisementId)
                .map(existing -> {
                    wishlistRepository.delete(existing);
                    log.info("Removed advertisement {} from wishlist for {}", advertisementId, cleanEmail);
                    return false;
                })
                .orElseGet(() -> {
                    WishlistItem item = WishlistItem.builder()
                            .userEmail(cleanEmail)
                            .advertisementId(advertisementId)
                            .build();
                    wishlistRepository.save(item);
                    log.info("Added advertisement {} to wishlist for {}", advertisementId, cleanEmail);
                    return true;
                });
    }

    @Transactional
    public void removeFromWishlist(String email, Long advertisementId) {
        String cleanEmail = normalizeEmail(email);
        wishlistRepository.deleteByUserEmailAndAdvertisementId(cleanEmail, advertisementId);
    }
}
