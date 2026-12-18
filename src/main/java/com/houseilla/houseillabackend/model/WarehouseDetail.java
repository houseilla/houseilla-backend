package com.houseilla.houseillabackend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;

@Entity
@Table(name = "warehouse_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advertisement_id", nullable = false, unique = true)
    private Long advertisementId;

    @Column(name = "area")
    private Integer area;

    @Column(name = "upgradeable", nullable = false)
    private boolean upgradeable;

    @Column(name = "roof_type")
    private String roofType;

    @Column(name = "ceiling_height")
    private Integer ceilingHeight;

    @Column(name = "loading_dock", nullable = false)
    private boolean loadingDock;

    @Column(name = "three_phase_power", nullable = false)
    private boolean threePhasePower;

    @Column(name = "approach_road_width")
    private Integer approachRoadWidth;

    @Column(name = "fire_safety_noc", nullable = false)
    private boolean fireSafetyNoc;

}
