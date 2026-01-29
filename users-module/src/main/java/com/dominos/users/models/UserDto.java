package com.dominos.users.models;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String avatarUrl;
    private Long roleId;
    private String roleName;
    private Set<String> permissions;
    private Long userTypeId;
    private String userTypeName;
    private Long userStatusId;
    private String userStatusName;
    private Boolean isActive;
    private Boolean isVerified;
    private LocalDateTime emailVerifiedAt;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;
    private Integer failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private Boolean mustChangePassword;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserProfileDto profile;
}
