package com.dominos.users.models;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionDto {

    private Long id;
    private String name;
    private String description;
    private String resource;
    private String action;
    private Boolean isSystemPermission;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
