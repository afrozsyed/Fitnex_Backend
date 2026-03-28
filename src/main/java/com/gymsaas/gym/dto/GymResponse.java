package com.gymsaas.gym.dto;

import com.gymsaas.gym.enums.GymStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class GymResponse {
    private UUID id;
    private String name;
    private String slug;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String logoUrl;
    private GymStatus status;
    private String timezone;
    private String currency;
    private Integer maxMembers;
    private Instant createdAt;
}
