package com.gymsaas.member.dto;

import com.gymsaas.member.enums.Gender;
import com.gymsaas.member.enums.MemberStatus;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class MemberResponse {

    private UUID id;
    private UUID gymId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String profilePicUrl;
    private String bloodGroup;
    private String medicalNotes;
    private MemberStatus status;
    private LocalDate joinedAt;
    private String memberCode;
    private Instant createdAt;
    private Instant updatedAt;
}
