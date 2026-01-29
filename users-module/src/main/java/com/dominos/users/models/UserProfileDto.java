package com.dominos.users.models;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDto {

    private Long id;
    private Long userId;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String companyName;
    private String jobTitle;
    private String department;
    private String bio;
    private String website;
    private String socialLinks;
    private String preferences;
    private String timezone;
    private String language;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
