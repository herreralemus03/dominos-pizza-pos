package com.dominos.catalogs.models;

import com.dominos.catalogs.entities.WeightUnit;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeightUnitDto {
    private Long id;
    private String name;
    private String symbol;
    private Boolean active;

    public static WeightUnitDto fromEntity(WeightUnit entity) {
        return WeightUnitDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .symbol(entity.getSymbol())
                .active(entity.getActive())
                .build();
    }

    public WeightUnit toEntity() {
        return WeightUnit.builder()
                .id(this.id)
                .name(this.name)
                .symbol(this.symbol)
                .active(this.active != null ? this.active : true)
                .build();
    }
}
