package com.houseilla.houseillabackend.configuration;

import com.houseilla.houseillabackend.model.*;
import com.houseilla.houseillabackend.model.enums.*;
import com.houseilla.houseillabackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class H2DataSeeder implements CommandLineRunner {

    private final AdvertiserRepository advertiserRepository;
    private final AdvertisementRepository advertisementRepository;
    private final LandDetailRepository landDetailRepository;

    @Override
    @Transactional
    public void run(String... args) {

        boolean sampleAdvertiserExists = advertiserRepository.findAll().stream()
                .anyMatch(a -> "subrata.chatterjee@example.com".equalsIgnoreCase(a.getEmail()));
        if (sampleAdvertiserExists) {
            return;
        }

        // 1. Seed Advertisers (Individual, Builder, Broker)
        Advertiser individualOwner = new Advertiser();
        individualOwner.setName("Subrata Chatterjee");
        individualOwner.setPhone("9830112233");
        individualOwner.setEmail("subrata.chatterjee@example.com");
        individualOwner.setAddress("BD-142, Sector I, Salt Lake, Kolkata");
        individualOwner.setLocation("Kolkata");
        individualOwner.setAdvertiserType(AdvertiserType.INDIVIDUAL);
        individualOwner.setContractualStatus(AdvertiserContractual.values()[0]);
        individualOwner = advertiserRepository.save(individualOwner);

        Advertiser verifiedBuilder = new Advertiser();
        verifiedBuilder.setName("Bengal Skyline Developers");
        verifiedBuilder.setPhone("9831099887");
        verifiedBuilder.setEmail("sales@bengalskyline.in");
        verifiedBuilder.setAddress("DN-36, Sector V, Salt Lake, Kolkata");
        verifiedBuilder.setLocation("Kolkata");
        verifiedBuilder.setAdvertiserType(AdvertiserType.BUILDER);
        verifiedBuilder.setContractualStatus(
                AdvertiserContractual.values().length > 1
                        ? AdvertiserContractual.values()[1]
                        : AdvertiserContractual.values()[0]
        );
        verifiedBuilder = advertiserRepository.save(verifiedBuilder);

        Advertiser localBroker = new Advertiser();
        localBroker.setName("Ananya Sen Properties");
        localBroker.setPhone("9007654321");
        localBroker.setEmail("ananya.sen@example.com");
        localBroker.setAddress("42 Gariahat Road, South Kolkata");
        localBroker.setLocation("Kolkata");
        localBroker.setAdvertiserType(AdvertiserType.BROKER);
        localBroker.setContractualStatus(AdvertiserContractual.values()[0]);
        localBroker = advertiserRepository.save(localBroker);

        // =====================================================================
        // LAND LISTINGS ONLY (Matching exact sellWizardEnums.ts landType values)
        // =====================================================================

        // 1. Private Land (Vastu / Bastu) for Sale — Sonarpur (3 Katha = 2,160 sq.ft)
        Advertisement land1 = createAd(
                localBroker.getId(),
                AdvertisementPropertyType.PRIVATE_LAND,
                AdvertisementPurpose.SALE,
                AdvertisementStatus.ACTIVE,
                new BigDecimal("3200000.00"),
                "Boundary-walled Bastu residential plot 10 mins from Sonarpur Station with 20 ft concrete approach road.",
                "Dag 412",
                "Sonarpur",
                "Kamalgazi-Sonarpur Road",
                "Near Mission Pally",
                "South 24 Parganas",
                "700150",
                new BigDecimal("22.4491000"),
                new BigDecimal("88.4256000"),
                AdvertisementPremiumStatus.STANDARD,
                AdvertisementVerificationStatus.VERIFIED
        );
        LandDetail ld1 = new LandDetail();
        ld1.setAdvertisementId(land1.getId());
        ld1.setLandArea(2160);
        ld1.setLandType("Vastu / Bastu");
        ld1.setRoadFacing("East");
        ld1.setRoadWidth(20);
        ld1.setBoundaryWall(true);
        ld1.setCornerPlot(false);
        ld1.setDescription("Clear title Bastu land, boundary wall completed, electricity and municipality water line adjacent.");
        landDetailRepository.save(ld1);

        // 2. Private Land (Sali / Agricultural) for Sale — Baruipur (1 Bigha = 14,400 sq.ft)
        Advertisement land2 = createAd(
                individualOwner.getId(),
                AdvertisementPropertyType.PRIVATE_LAND,
                AdvertisementPurpose.SALE,
                AdvertisementStatus.ACTIVE,
                new BigDecimal("2800000.00"),
                "Fertile 1 Bigha Sali agricultural plot near Baruipur Bypass with 12 ft morum road and canal irrigation access.",
                "JL No. 34, Plot 118",
                "Baruipur",
                "Baruipur-Canning Road",
                "Near Padmapukur",
                "South 24 Parganas",
                "700144",
                new BigDecimal("22.3654000"),
                new BigDecimal("88.4321000"),
                AdvertisementPremiumStatus.STANDARD,
                AdvertisementVerificationStatus.UNVERIFIED
        );
        LandDetail ld2 = new LandDetail();
        ld2.setAdvertisementId(land2.getId());
        ld2.setLandArea(14400);
        ld2.setLandType("Sali / Agricultural");
        ld2.setRoadFacing("North-East");
        ld2.setRoadWidth(12);
        ld2.setBoundaryWall(false);
        ld2.setCornerPlot(false);
        ld2.setDescription("Single owner mutated Sali land with updated Porcha (ROR) and year-round water access.");
        landDetailRepository.save(ld2);

        // 3. Commercial Land (Commercial / Non-Agricultural) for Sale — Rajarhat (10 Katha = 7,200 sq.ft)
        Advertisement land3 = createAd(
                verifiedBuilder.getId(),
                AdvertisementPropertyType.COMMERCIAL_LAND,
                AdvertisementPurpose.SALE,
                AdvertisementStatus.ACTIVE,
                new BigDecimal("38500000.00"),
                "Prime 10 Katha commercial corner plot on Rajarhat Main Road suitable for hospital, hotel, or corporate hub.",
                "Plot C-19",
                "Rajarhat",
                "Rajarhat Main Road, Chinar Park",
                "Near City Centre 2",
                "North 24 Parganas",
                "700135",
                new BigDecimal("22.6251000"),
                new BigDecimal("88.4442000"),
                AdvertisementPremiumStatus.PREMIUM,
                AdvertisementVerificationStatus.VERIFIED
        );
        LandDetail ld3 = new LandDetail();
        ld3.setAdvertisementId(land3.getId());
        ld3.setLandArea(7200);
        ld3.setLandType("Commercial / Non-Agricultural");
        ld3.setRoadFacing("North");
        ld3.setRoadWidth(40);
        ld3.setBoundaryWall(true);
        ld3.setCornerPlot(true);
        ld3.setDescription("40 ft wide main road frontage, commercial conversion approved, immediate possession.");
        landDetailRepository.save(ld3);

        // 4. Commercial Land (Industrial) for Lease — Dankuni (2 Bigha = 28,800 sq.ft)
        Advertisement land4 = createAd(
                verifiedBuilder.getId(),
                AdvertisementPropertyType.COMMERCIAL_LAND,
                AdvertisementPurpose.LEASE,
                AdvertisementStatus.ACTIVE,
                new BigDecimal("180000.00"),
                "2 Bigha industrial converted land on NH-19 Dankuni corridor suitable for logistics yard or warehouse.",
                "Plot IND-08",
                "Dankuni",
                "Delhi Road (NH-19)",
                "Near Dankuni Toll Plaza",
                "Hooghly",
                "712311",
                new BigDecimal("22.6745000"),
                new BigDecimal("88.2974000"),
                AdvertisementPremiumStatus.PREMIUM,
                AdvertisementVerificationStatus.UNVERIFIED
        );
        LandDetail ld4 = new LandDetail();
        ld4.setAdvertisementId(land4.getId());
        ld4.setLandArea(28800);
        ld4.setLandType("Industrial");
        ld4.setRoadFacing("East");
        ld4.setRoadWidth(30);
        ld4.setBoundaryWall(true);
        ld4.setCornerPlot(true);
        ld4.setDescription("30 ft heavy-vehicle approach road, boundary walled, industrial conversion completed.");
        landDetailRepository.save(ld4);
    }

    private Advertisement createAd(
            Long advertiserId,
            AdvertisementPropertyType propertyType,
            AdvertisementPurpose purpose,
            AdvertisementStatus status,
            BigDecimal price,
            String description,
            String propertyNumber,
            String areaName,
            String addressLine1,
            String addressLine2,
            String district,
            String pincode,
            BigDecimal latitude,
            BigDecimal longitude,
            AdvertisementPremiumStatus isPremium,
            AdvertisementVerificationStatus isVerified
    ) {
        Advertisement ad = new Advertisement();
        ad.setAdvertiserId(advertiserId);
        ad.setPropertyType(propertyType);
        ad.setPurpose(purpose);
        ad.setListingStatus(status);
        ad.setPrice(price);
        ad.setDescription(description);
        ad.setPropertyNumber(propertyNumber);
        ad.setAreaName(areaName);
        ad.setAddressLine1(addressLine1);
        ad.setAddressLine2(addressLine2);
        ad.setDistrict(district);
        ad.setPincode(pincode);
        ad.setLatitude(latitude);
        ad.setLongitude(longitude);
        ad.setIsPremium(isPremium);
        ad.setIsVerified(isVerified);
        return advertisementRepository.save(ad);
    }
}
