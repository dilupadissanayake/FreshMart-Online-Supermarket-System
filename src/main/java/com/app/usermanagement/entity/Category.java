package com.app.usermanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "categories")
public class    Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String name;

    @NotBlank
    @Column(name = "icon_class", nullable = false, length = 2048)
    private String imageUrl; // mapped to legacy column 'icon_class'

    public Category() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Backward-compatibility: some databases still have a NOT NULL 'image_url' column
    // Populate this field to satisfy legacy schema constraints until a migration is run
    @NotBlank
    @Column(name = "image_url", nullable = false, length = 2048)
    private String legacyImageUrl = "https://i.pinimg.com/1200x/27/3b/22/273b221304609e6cded8843ee325f381.jpg";

    public String getLegacyImageUrl() {
        return legacyImageUrl;
    }

    public void setLegacyImageUrl(String legacyImageUrl) {
        this.legacyImageUrl = legacyImageUrl;
    }
}


