package com.dominos.inventory.models;

import com.dominos.inventory.entities.StockMovementLog;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockMovementDto {
    private Long id;
    private Long variantId;
    private String variantName;
    private Integer amount;
    private String operationType;
    private Long referenceId;
    private String notes;
    private String createdAt;
    private String createdBy;

    public static StockMovementDto fromEntity(StockMovementLog entity) {
        StockMovementDtoBuilder builder = StockMovementDto.builder()
                .id(entity.getId())
                .amount(entity.getAmount())
                .operationType(entity.getOperationType())
                .referenceId(entity.getReferenceId())
                .notes(entity.getNotes())
                .createdBy(entity.getCreatedBy());

        if (entity.getVariant() != null) {
            builder.variantId(entity.getVariant().getId());
            builder.variantName(entity.getVariant().getName());
        }

        if (entity.getCreatedAt() != null) {
            builder.createdAt(entity.getCreatedAt().toString());
        }

        return builder.build();
    }
}
