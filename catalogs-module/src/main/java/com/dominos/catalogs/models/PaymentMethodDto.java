package com.dominos.catalogs.models;

import com.dominos.catalogs.entities.PaymentMethod;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaymentMethodDto {
    private Long id;
    private String name;
    private String description;
    private Boolean active;

    public static PaymentMethodDto fromEntity(PaymentMethod entity) {
        return PaymentMethodDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .active(entity.getActive())
                .build();
    }

    public PaymentMethod toEntity() {
        return PaymentMethod.builder()
                .id(this.id)
                .name(this.name)
                .description(this.description)
                .active(this.active != null ? this.active : true)
                .build();
    }
}
