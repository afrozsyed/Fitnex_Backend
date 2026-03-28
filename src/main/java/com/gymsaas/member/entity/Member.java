package com.gymsaas.member.entity;

import com.gymsaas.common.audit.AuditableEntity;
import com.gymsaas.member.enums.Gender;
import com.gymsaas.member.enums.MemberStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Gym member entity — people who have memberships at a gym.
 * Scoped to a tenant via gym_id.
 */
@Entity
@Table(name = "members",
        uniqueConstraints = {
            @UniqueConstraint(columnNames = {"gym_id", "phone"}),
            @UniqueConstraint(columnNames = {"gym_id", "member_code"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "gym_id", nullable = false)
    private UUID gymId;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private Gender gender;

    @Column(name = "address", length = 1000)
    private String address;

    @Column(name = "emergency_contact_name", length = 200)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "profile_pic_url", length = 500)
    private String profilePicUrl;

    @Column(name = "blood_group", length = 10)
    private String bloodGroup;

    @Column(name = "medical_notes", length = 2000)
    private String medicalNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private MemberStatus status = MemberStatus.ACTIVE;

    @Column(name = "joined_at", nullable = false)
    @Builder.Default
    private LocalDate joinedAt = LocalDate.now();

    @Column(name = "member_code", length = 50)
    private String memberCode;

    @Column(name = "referred_by")
    private UUID referredBy;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
