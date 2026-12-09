package com.houseilla.houseillabackend.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class PropertySearchRequest {
    private List<Integer> purposes;
    private List<Integer> types;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;
    private BigDecimal saleMin;
    private BigDecimal saleMax;
    private BigDecimal rentMin;
    private BigDecimal rentMax;
    private BigDecimal leaseMin;
    private BigDecimal leaseMax;
    private List<String> pincodes;
    private String q;
    private Integer isPremium;
    private Integer isVerified;

    // Common refinements
    private String advertiserName;
    private List<Integer> advertiserTypes;
    private Integer minArea;
    private Integer maxArea;

    // Polymorphic Land Search
    private LandSearch landSearch;

    private int page = 0;
    private int size = 12;
}