package com.houseilla.houseillabackend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Base64;

@Data
@Entity
@Table(name = "advertisement_images")
public class AdvertisementImage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id")
    private int fileId;

    @Column(name = "advertisement_id")
    private int advertisementId;

    @Column(name = "name")
    private String name;

    @Column(name = "type")
    private String type;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Lob
    @Column(name = "file")
    private byte[] file;

    @Transient
    public String getBase64Data() {
        if (this.file == null || this.file.length == 0) {
            return null;
        }
        String base64Data = Base64.getEncoder().encodeToString(this.file);
        return "data:" + (this.type != null ? this.type : "image/jpeg") + ";base64," + base64Data;
    }
}
