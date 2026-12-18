package com.houseilla.houseillabackend.configuration;

import com.houseilla.houseillabackend.model.*;
import com.houseilla.houseillabackend.model.enums.*;
import com.houseilla.houseillabackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class H2DataSeeder implements CommandLineRunner {

        private final AdvertiserRepository advertiserRepository;
        private final AdvertisementRepository advertisementRepository;
        private final FlatDetailRepository flatDetailRepository;
        private final HouseDetailRepository houseDetailRepository;
        private final LandDetailRepository landDetailRepository;
        private final OfficeDetailRepository officeDetailRepository;
        private final ShopDetailRepository shopDetailRepository;
        private final WarehouseDetailRepository warehouseDetailRepository;

        @Override
        @Transactional
        public void run(String... args) {

                boolean sampleAdvertiserExists = advertiserRepository.findAll().stream()
                                .anyMatch(a -> "subrata.chatterjee@example.com".equalsIgnoreCase(a.getEmail()));
                if (sampleAdvertiserExists) {
                        return;
                }

                // =====================================================================
                // 1. SEED ADVERTISERS (Individual, Builder, Broker)
                // =====================================================================
                Advertiser individualOwner = new Advertiser();
                individualOwner.setName("Subrata Chatterjee");
                individualOwner.setPhone("9830112233");
                individualOwner.setEmail("subrata.chatterjee@example.com");
                individualOwner.setAddress("BD-142, Sector I, Salt Lake, Kolkata");
                individualOwner.setLocation("Kolkata");
                individualOwner.setAdvertiserType(AdvertiserType.INDIVIDUAL);
                individualOwner.setContractualStatus(AdvertiserContractual.FREE);
                individualOwner = advertiserRepository.save(individualOwner);

                Advertiser verifiedBuilder = new Advertiser();
                verifiedBuilder.setName("Bengal Skyline Developers");
                verifiedBuilder.setPhone("9831099887");
                verifiedBuilder.setEmail("sales@bengalskyline.in");
                verifiedBuilder.setAddress("DN-36, Sector V, Salt Lake, Kolkata");
                verifiedBuilder.setLocation("Kolkata");
                verifiedBuilder.setAdvertiserType(AdvertiserType.BUILDER);
                verifiedBuilder.setContractualStatus(AdvertiserContractual.PREMIUM);
                verifiedBuilder = advertiserRepository.save(verifiedBuilder);

                Advertiser localBroker = new Advertiser();
                localBroker.setName("Ananya Sen Properties");
                localBroker.setPhone("9007654321");
                localBroker.setEmail("ananya.sen@example.com");
                localBroker.setAddress("42 Gariahat Road, South Kolkata");
                localBroker.setLocation("Kolkata");
                localBroker.setAdvertiserType(AdvertiserType.BROKER);
                localBroker.setContractualStatus(AdvertiserContractual.FREE);
                localBroker = advertiserRepository.save(localBroker);

                // =====================================================================
                // 2. FLATS (3 BHK Sale, 2 BHK Rent, 4 BHK Penthouse Sale)
                // =====================================================================
                Advertisement flat1 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.FLAT, AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("8800000.00"),
                                "Spacious South-East facing 3 BHK flat in a gated community near Ruby Crossing with covered parking and clubhouse access.",
                                "Tower B, Flat 704", "Kasba", "145 Rash Behari Connector", "Near Acropolis Mall",
                                "Kolkata", "700107", new BigDecimal("22.5146000"), new BigDecimal("88.3932000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.VERIFIED);
                FlatDetail fd1 = new FlatDetail();
                fd1.setAdvertisementId(flat1.getId());
                fd1.setCommunity(true);
                fd1.setBuildingRising("High-Rise (G+12)");
                fd1.setFloorNumber(7);
                fd1.setCarpetArea(1180);
                fd1.setFlatType("3 BHK");
                fd1.setBathrooms(2);
                fd1.setBalconies(2);
                fd1.setFurnishingStatus("Semi-Furnished");
                fd1.setFacing("South-East");
                fd1.setLiftAvailable(true);
                fd1.setParkings(1);
                fd1.setPossessionBy(LocalDate.now().plusMonths(1));
                fd1.setPropertyAge(1);
                fd1.setAmenities("24x7 Security, Power Backup, Gymnasium, Swimming Pool, Community Hall");
                flatDetailRepository.save(fd1);

                Advertisement flat2 = createAd(
                                individualOwner.getId(), AdvertisementPropertyType.FLAT, AdvertisementPurpose.RENT,
                                AdvertisementStatus.ACTIVE, new BigDecimal("24000.00"),
                                "Well-ventilated 2 BHK flat on 3rd floor with lift, modular kitchen, and 2 balconies walking distance from Santoshpur Jora Bridge.",
                                "Flat 3B", "Santoshpur", "78 Santoshpur Avenue", "Near Jora Bridge",
                                "Kolkata", "700075", new BigDecimal("22.4938000"), new BigDecimal("88.3879000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.VERIFIED);
                FlatDetail fd2 = new FlatDetail();
                fd2.setAdvertisementId(flat2.getId());
                fd2.setCommunity(false);
                fd2.setBuildingRising("Mid-Rise (G+4)");
                fd2.setFloorNumber(3);
                fd2.setCarpetArea(860);
                fd2.setFlatType("2 BHK");
                fd2.setBathrooms(2);
                fd2.setBalconies(2);
                fd2.setFurnishingStatus("Fully Furnished");
                fd2.setFacing("South");
                fd2.setLiftAvailable(true);
                fd2.setParkings(0);
                fd2.setPossessionBy(LocalDate.now());
                fd2.setPropertyAge(4);
                fd2.setAmenities("Lift, CCTV Surveillance, 24x7 Water Supply");
                flatDetailRepository.save(fd2);

                Advertisement flat3 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.FLAT, AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("14500000.00"),
                                "Luxury 4 BHK corner apartment in New Town Action Area I with dual balconies, servant room, and 2 covered car parks.",
                                "Block 4, Flat 1102", "New Town", "Action Area I, Street 112", "Near Axis Mall",
                                "North 24 Parganas", "700156", new BigDecimal("22.5794000"),
                                new BigDecimal("88.4598000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.UNVERIFIED);
                FlatDetail fd3 = new FlatDetail();
                fd3.setAdvertisementId(flat3.getId());
                fd3.setCommunity(true);
                fd3.setBuildingRising("High-Rise (G+16)");
                fd3.setFloorNumber(11);
                fd3.setCarpetArea(1680);
                fd3.setFlatType("4 BHK");
                fd3.setBathrooms(4);
                fd3.setBalconies(3);
                fd3.setFurnishingStatus("Unfurnished");
                fd3.setFacing("East");
                fd3.setLiftAvailable(true);
                fd3.setParkings(2);
                fd3.setPossessionBy(LocalDate.now().plusMonths(3));
                fd3.setPropertyAge(0);
                fd3.setAmenities("Clubhouse, Swimming Pool, EV Charging, Landscaped Garden, Power Backup");
                flatDetailRepository.save(fd3);

                // =====================================================================
                // 3. HOUSES (Simplex, Duplex, Half-Duplex)
                // =====================================================================
                Advertisement house1 = createAd(
                                individualOwner.getId(), AdvertisementPropertyType.HOUSE, AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("19500000.00"),
                                "Independent 4 BHK Duplex house in Salt Lake Sector II on 3.5 Katha plot with landscaped sit-out and 2-car garage.",
                                "BJ-88", "Salt Lake", "Sector II, Bidhannagar", "Near Karunamoyee",
                                "North 24 Parganas", "700091", new BigDecimal("22.5867000"),
                                new BigDecimal("88.4214000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.VERIFIED);
                HouseDetail hd1 = new HouseDetail();
                hd1.setAdvertisementId(house1.getId());
                hd1.setLandArea(2520);
                hd1.setCarpetArea(2400);
                hd1.setHouseStructure("Duplex");
                hd1.setBedrooms(4);
                hd1.setBathrooms(4);
                hd1.setBalconies(2);
                hd1.setNoOfParking(2);
                hd1.setRoadFacing("North");
                hd1.setRoadWidth(30);
                hd1.setPropertyAge(6);
                hd1.setFurnishingStatus("Semi-Furnished");
                hd1.setBoundaryWall(true);
                houseDetailRepository.save(hd1);

                Advertisement house2 = createAd(
                                localBroker.getId(), AdvertisementPropertyType.HOUSE, AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("7800000.00"),
                                "Newly built 3 BHK Simplex bungalow on 3 Katha boundary-walled plot near Garia Station with open terrace.",
                                "Plot 29", "Garia", "Boral Main Road", "Near Mahamayatala",
                                "South 24 Parganas", "700084", new BigDecimal("22.4632000"),
                                new BigDecimal("88.3785000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.VERIFIED);
                HouseDetail hd2 = new HouseDetail();
                hd2.setAdvertisementId(house2.getId());
                hd2.setLandArea(2160);
                hd2.setCarpetArea(1350);
                hd2.setHouseStructure("Simplex");
                hd2.setBedrooms(3);
                hd2.setBathrooms(2);
                hd2.setBalconies(1);
                hd2.setNoOfParking(1);
                hd2.setRoadFacing("East");
                hd2.setRoadWidth(18);
                hd2.setPropertyAge(0);
                hd2.setFurnishingStatus("Unfurnished");
                hd2.setBoundaryWall(true);
                houseDetailRepository.save(hd2);
                Advertisement house3 = createAd(
                                localBroker.getId(), AdvertisementPropertyType.HOUSE, AdvertisementPurpose.RENT,
                                AdvertisementStatus.ACTIVE, new BigDecimal("35000.00"),
                                "Spacious 3 BHK Half-Duplex residence in Behala Parnasree with split-level living area and covered parking.",
                                "P-114", "Behala", "Parnasree Pally", "Near Parnasree Bus Stand",
                                "Kolkata", "700060", new BigDecimal("22.5021000"), new BigDecimal("88.3054000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.UNVERIFIED);
                HouseDetail hd3 = new HouseDetail();
                hd3.setAdvertisementId(house3.getId());
                hd3.setLandArea(1800);
                hd3.setCarpetArea(1650);
                hd3.setHouseStructure("Half-Duplex");
                hd3.setBedrooms(3);
                hd3.setBathrooms(3);
                hd3.setBalconies(2);
                hd3.setNoOfParking(1);
                hd3.setRoadFacing("South-East");
                hd3.setRoadWidth(20);
                hd3.setPropertyAge(3);
                hd3.setFurnishingStatus("Semi-Furnished");
                hd3.setBoundaryWall(true);
                houseDetailRepository.save(hd3);
                // =====================================================================
                // 4. PRIVATE & COMMERCIAL LAND (4 Listings)
                // =====================================================================
                Advertisement land1 = createAd(
                                localBroker.getId(), AdvertisementPropertyType.PRIVATE_LAND, AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("3200000.00"),
                                "Boundary-walled Bastu residential plot 10 mins from Sonarpur Station with 20 ft concrete approach road.",
                                "Dag 412", "Sonarpur", "Kamalgazi-Sonarpur Road", "Near Mission Pally",
                                "South 24 Parganas", "700150", new BigDecimal("22.4491000"),
                                new BigDecimal("88.4256000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.VERIFIED);
                LandDetail ld1 = new LandDetail();
                ld1.setAdvertisementId(land1.getId());
                ld1.setLandArea(2160); // 3 Katha
                ld1.setLandType("Vastu / Bastu");
                ld1.setOwnershipType("Freehold");
                ld1.setRoadFacing("East");
                ld1.setRoadWidth(20);
                ld1.setBoundaryWall(true);
                ld1.setCornerPlot(false);
                ld1.setDescription(
                                "Clear title Bastu land, boundary wall completed, electricity and municipality water line adjacent.");
                landDetailRepository.save(ld1);

                Advertisement land2 = createAd(
                                individualOwner.getId(), AdvertisementPropertyType.PRIVATE_LAND,
                                AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("2800000.00"),
                                "Fertile 1 Bigha Sali agricultural plot near Baruipur Bypass with 12 ft morum road and canal irrigation access.",
                                "JL No. 34, Plot 118", "Baruipur", "Baruipur-Canning Road", "Near Padmapukur",
                                "South 24 Parganas", "700144", new BigDecimal("22.3654000"),
                                new BigDecimal("88.4321000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.UNVERIFIED);
                LandDetail ld2 = new LandDetail();
                ld2.setAdvertisementId(land2.getId());
                ld2.setLandArea(14400); // 1 Bigha
                ld2.setLandType("Sali / Agricultural");
                ld2.setOwnershipType("Freehold");
                ld2.setRoadFacing("North-East");
                ld2.setRoadWidth(12);
                ld2.setBoundaryWall(false);
                ld2.setCornerPlot(false);
                ld2.setDescription(
                                "Single owner mutated Sali land with updated Porcha (ROR) and year-round water access.");
                landDetailRepository.save(ld2);

                Advertisement land3 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.COMMERCIAL_LAND,
                                AdvertisementPurpose.SALE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("38500000.00"),
                                "Prime 10 Katha commercial corner plot on Rajarhat Main Road suitable for hospital, hotel, or corporate hub.",
                                "Plot C-19", "Rajarhat", "Rajarhat Main Road, Chinar Park", "Near City Centre 2",
                                "North 24 Parganas", "700135", new BigDecimal("22.6251000"),
                                new BigDecimal("88.4442000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.VERIFIED);
                LandDetail ld3 = new LandDetail();
                ld3.setAdvertisementId(land3.getId());
                ld3.setLandArea(7200); // 10 Katha
                ld3.setLandType("Commercial / Non-Agricultural");
                ld3.setOwnershipType("Freehold");
                ld3.setRoadFacing("North");
                ld3.setRoadWidth(40);
                ld3.setBoundaryWall(true);
                ld3.setCornerPlot(true);
                ld3.setDescription(
                                "40 ft wide main road frontage, commercial conversion approved, immediate possession.");
                landDetailRepository.save(ld3);

                Advertisement land4 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.COMMERCIAL_LAND,
                                AdvertisementPurpose.LEASE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("180000.00"),
                                "2 Bigha industrial converted land on NH-19 Dankuni corridor suitable for logistics yard or warehouse.",
                                "Plot IND-08", "Dankuni", "Delhi Road (NH-19)", "Near Dankuni Toll Plaza",
                                "Hooghly", "712311", new BigDecimal("22.6745000"), new BigDecimal("88.2974000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.UNVERIFIED);
                LandDetail ld4 = new LandDetail();
                ld4.setAdvertisementId(land4.getId());
                ld4.setLandArea(28800); // 2 Bigha
                ld4.setLandType("Industrial");
                ld4.setOwnershipType("Leasehold (KMDA / HIDCO / Govt.)");
                ld4.setRoadFacing("East");
                ld4.setRoadWidth(30);
                ld4.setBoundaryWall(true);
                ld4.setCornerPlot(true);
                ld4.setDescription(
                                "30 ft heavy-vehicle approach road, boundary walled, industrial conversion completed.");
                landDetailRepository.save(ld4);

                // =====================================================================
                // 5. OFFICES (2 Listings)
                // =====================================================================
                Advertisement office1 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.OFFICE, AdvertisementPurpose.RENT,
                                AdvertisementStatus.ACTIVE, new BigDecimal("115000.00"),
                                "Plug-and-play 1,800 sq.ft IT/corporate office in Salt Lake Sector V with 24 workstations, 3 director cabins, and central AC.",
                                "Suite 502", "Salt Lake Sector V", "EP Block, Ring Road", "Near College More",
                                "North 24 Parganas", "700091", new BigDecimal("22.5735000"),
                                new BigDecimal("88.4331000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.VERIFIED);
                OfficeDetail od1 = new OfficeDetail();
                od1.setAdvertisementId(office1.getId());
                od1.setFloorNo(5);
                od1.setArea(1800);
                od1.setFurnishedType("Fully Furnished");
                od1.setCabins(3);
                od1.setWorkstations(24);
                od1.setWashroomAvailable(true);
                od1.setPantryAvailable(true);
                od1.setParkings(2);
                od1.setCentralAc(true);
                od1.setPowerBackup(true);
                officeDetailRepository.save(od1);

                Advertisement office2 = createAd(
                                localBroker.getId(), AdvertisementPropertyType.OFFICE, AdvertisementPurpose.LEASE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("65000.00"),
                                "Semi-furnished 1,100 sq.ft commercial office near Camac Street & Park Street crossing with 100% DG backup.",
                                "3rd Floor, Unit 3A", "Park Street", "24 Camac Street", "Near Vardaan Market",
                                "Kolkata", "700016", new BigDecimal("22.5488000"), new BigDecimal("88.3534000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.VERIFIED);
                OfficeDetail od2 = new OfficeDetail();
                od2.setAdvertisementId(office2.getId());
                od2.setFloorNo(3);
                od2.setArea(1100);
                od2.setFurnishedType("Semi-Furnished");
                od2.setCabins(2);
                od2.setWorkstations(12);
                od2.setWashroomAvailable(true);
                od2.setPantryAvailable(false);
                od2.setParkings(1);
                od2.setCentralAc(false);
                od2.setPowerBackup(true);
                officeDetailRepository.save(od2);

                // =====================================================================
                // 6. SHOP (1 Listing)
                // =====================================================================
                Advertisement shop1 = createAd(
                                individualOwner.getId(), AdvertisementPropertyType.SHOP, AdvertisementPurpose.RENT,
                                AdvertisementStatus.ACTIVE, new BigDecimal("55000.00"),
                                "High-footfall ground floor main-road showroom space on Gariahat Road with 16 ft glass frontage.",
                                "Shop G-04", "Gariahat", "112 Rash Behari Avenue", "Near Gariahat Crossing",
                                "Kolkata", "700029", new BigDecimal("22.5176000"), new BigDecimal("88.3662000"),
                                AdvertisementPremiumStatus.PREMIUM, AdvertisementVerificationStatus.VERIFIED);
                ShopDetail sd1 = new ShopDetail();
                sd1.setAdvertisementId(shop1.getId());
                sd1.setFloorNo(0);
                sd1.setArea(520);
                sd1.setMainRoadFacing(true);
                sd1.setFrontageWidth(16);
                sd1.setWashroomAvailable(true);
                sd1.setPowerBackup(true);
                sd1.setSuitableFor("Retail / Showroom");
                shopDetailRepository.save(sd1);

                // =====================================================================
                // 7. WAREHOUSE (1 Listing)
                // =====================================================================
                Advertisement warehouse1 = createAd(
                                verifiedBuilder.getId(), AdvertisementPropertyType.WAREHOUSE,
                                AdvertisementPurpose.LEASE,
                                AdvertisementStatus.ACTIVE, new BigDecimal("140000.00"),
                                "6,500 sq.ft PEB industrial warehouse on Kona Expressway with 28 ft clear height, loading dock, and Fire NOC.",
                                "Godown W-12", "Howrah", "Kona Expressway, Nibra", "Near Santragachi Junction",
                                "Howrah", "711409", new BigDecimal("22.5928000"), new BigDecimal("88.2684000"),
                                AdvertisementPremiumStatus.STANDARD, AdvertisementVerificationStatus.VERIFIED);
                WarehouseDetail wd1 = new WarehouseDetail();
                wd1.setAdvertisementId(warehouse1.getId());
                wd1.setArea(6500);
                wd1.setUpgradeable(true);
                wd1.setRoofType("PEB / Metal Shed");
                wd1.setCeilingHeight(28);
                wd1.setApproachRoadWidth(40);
                wd1.setLoadingDock(true);
                wd1.setThreePhasePower(true);
                wd1.setFireSafetyNoc(true);
                warehouseDetailRepository.save(wd1);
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
                        AdvertisementVerificationStatus isVerified) {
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