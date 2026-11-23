package com.houseilla.houseillabackend.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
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
}
