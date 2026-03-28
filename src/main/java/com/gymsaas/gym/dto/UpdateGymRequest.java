package com.gymsaas.gym.dto;

import lombok.Data;

@Data
public class UpdateGymRequest {
    private String name;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String logoUrl;
    private String website;
    private String description;
}
