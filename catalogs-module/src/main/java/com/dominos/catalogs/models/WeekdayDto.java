package com.dominos.catalogs.models;

import com.dominos.catalogs.entities.Weekday;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WeekdayDto {
    private Long id;
    private String name;
    private String description;
    private Boolean active;

    public static WeekdayDto fromEntity(Weekday entity) {
        return WeekdayDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .active(entity.getActive())
                .build();
    }

    public Weekday toEntity() {
        return Weekday.builder()
                .id(this.id)
                .name(this.name)
                .description(this.description)
                .active(this.active != null ? this.active : true)
                .build();
    }
}
