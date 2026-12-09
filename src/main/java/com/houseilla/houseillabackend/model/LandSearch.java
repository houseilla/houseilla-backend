package com.houseilla.houseillabackend.model;

import java.util.List;

import lombok.Data;

@Data
public class LandSearch {
    private List<String> roadFacings;
    private List<String> landTypes;
    private Integer minRoadWidth;
    private Boolean boundaryWall;
    private Boolean cornerPlot;
}