package com.dominos.inventory.models;

import com.dominos.inventory.entities.Brand;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BrandDto {
    private Long id;
    private String name;
    private Boolean active;

    public static BrandDto fromEntity(Brand entity) {
        return BrandDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .active(entity.getActive())
                .build();
    }

    public Brand toEntity() {
        return Brand.builder()
                .id(this.id)
                .name(this.name)
                .active(this.active != null ? this.active : true)
                .build();
    }
}
