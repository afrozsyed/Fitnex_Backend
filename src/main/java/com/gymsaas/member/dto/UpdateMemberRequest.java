package com.gymsaas.member.dto;

import com.gymsaas.member.enums.Gender;
import com.gymsaas.member.enums.MemberStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateMemberRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String bloodGroup;
    private String medicalNotes;
    private MemberStatus status;
}
