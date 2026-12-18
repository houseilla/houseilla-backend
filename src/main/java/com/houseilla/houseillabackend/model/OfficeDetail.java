package com.houseilla.houseillabackend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.io.Serializable;

@Entity
@Table(name = "office_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfficeDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "advertisement_id", nullable = false, unique = true)
    private Long advertisementId;

    @Column(name = "floor_no")
    private Integer floorNo;

    @Column(name = "area")
    private Integer area;

    @Column(name = "furnished_type")
    private String furnishedType;

    @Column(name = "cabins")
    private Integer cabins;

    @Column(name = "workstations")
    private Integer workstations;

    @Column(name = "washroom_available", nullable = false)
    private boolean washroomAvailable;

    @Column(name = "pantry_available", nullable = false)
    private boolean pantryAvailable;

    @Column(name = "parkings")
    private Integer parkings;

    @Column(name = "central_ac", nullable = false)
    private boolean centralAc;

    @Column(name = "power_backup", nullable = false)
    private boolean powerBackup;

}
