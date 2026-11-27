package com.houseilla.houseillabackend.model;

import lombok.Data;
import java.util.List;

@Data
public class EnquiryBatchRequest {
    private String name;
    private String email;
    private String phone;
    private String preferredCallTime;
    private String message;
    private List<Long> advertisementIds;
}
