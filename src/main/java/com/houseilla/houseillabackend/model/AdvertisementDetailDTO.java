package com.houseilla.houseillabackend.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.houseilla.houseillabackend.model.enums.AdvertiserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AdvertisementDetailDTO {

    @JsonUnwrapped
    private Advertisement advertisement;

    private FlatDetail flatDetail;
    private HouseDetail houseDetail;
    private LandDetail landDetail;
    private OfficeDetail officeDetail;
    private ShopDetail shopDetail;
    private WarehouseDetail warehouseDetail;

    // Single cover photo for Listings & Compare cards
    private AdvertisementImage coverImage;

    // Public Advertiser Name & Role (no phone/email/address exposed)
    private String advertiserName;
    private AdvertiserType advertiserType;
}
