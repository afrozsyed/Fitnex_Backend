package com.gymsaas.member.mapper;

import com.gymsaas.member.dto.CreateMemberRequest;
import com.gymsaas.member.dto.MemberResponse;
import com.gymsaas.member.dto.UpdateMemberRequest;
import com.gymsaas.member.entity.Member;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-28T08:28:11+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.1 (Oracle Corporation)"
)
@Component
public class MemberMapperImpl implements MemberMapper {

    @Override
    public Member toEntity(CreateMemberRequest request) {
        if ( request == null ) {
            return null;
        }

        Member member = new Member();

        member.setFirstName( request.getFirstName() );
        member.setLastName( request.getLastName() );
        member.setEmail( request.getEmail() );
        member.setPhone( request.getPhone() );
        member.setDateOfBirth( request.getDateOfBirth() );
        member.setGender( request.getGender() );
        member.setAddress( request.getAddress() );
        member.setEmergencyContactName( request.getEmergencyContactName() );
        member.setEmergencyContactPhone( request.getEmergencyContactPhone() );
        member.setBloodGroup( request.getBloodGroup() );
        member.setMedicalNotes( request.getMedicalNotes() );
        member.setJoinedAt( request.getJoinedAt() );
        member.setMemberCode( request.getMemberCode() );

        member.setReferredBy( request.getReferredBy() != null ? java.util.UUID.fromString(request.getReferredBy()) : null );

        return member;
    }

    @Override
    public MemberResponse toResponse(Member member) {
        if ( member == null ) {
            return null;
        }

        MemberResponse memberResponse = new MemberResponse();

        memberResponse.setId( member.getId() );
        memberResponse.setGymId( member.getGymId() );
        memberResponse.setFirstName( member.getFirstName() );
        memberResponse.setLastName( member.getLastName() );
        memberResponse.setEmail( member.getEmail() );
        memberResponse.setPhone( member.getPhone() );
        memberResponse.setDateOfBirth( member.getDateOfBirth() );
        memberResponse.setGender( member.getGender() );
        memberResponse.setAddress( member.getAddress() );
        memberResponse.setEmergencyContactName( member.getEmergencyContactName() );
        memberResponse.setEmergencyContactPhone( member.getEmergencyContactPhone() );
        memberResponse.setProfilePicUrl( member.getProfilePicUrl() );
        memberResponse.setBloodGroup( member.getBloodGroup() );
        memberResponse.setMedicalNotes( member.getMedicalNotes() );
        memberResponse.setStatus( member.getStatus() );
        memberResponse.setJoinedAt( member.getJoinedAt() );
        memberResponse.setMemberCode( member.getMemberCode() );
        memberResponse.setCreatedAt( member.getCreatedAt() );
        memberResponse.setUpdatedAt( member.getUpdatedAt() );

        memberResponse.setFullName( member.getFullName() );

        return memberResponse;
    }

    @Override
    public void updateEntityFromRequest(UpdateMemberRequest request, Member member) {
        if ( request == null ) {
            return;
        }

        if ( request.getFirstName() != null ) {
            member.setFirstName( request.getFirstName() );
        }
        if ( request.getLastName() != null ) {
            member.setLastName( request.getLastName() );
        }
        if ( request.getEmail() != null ) {
            member.setEmail( request.getEmail() );
        }
        if ( request.getPhone() != null ) {
            member.setPhone( request.getPhone() );
        }
        if ( request.getDateOfBirth() != null ) {
            member.setDateOfBirth( request.getDateOfBirth() );
        }
        if ( request.getGender() != null ) {
            member.setGender( request.getGender() );
        }
        if ( request.getAddress() != null ) {
            member.setAddress( request.getAddress() );
        }
        if ( request.getEmergencyContactName() != null ) {
            member.setEmergencyContactName( request.getEmergencyContactName() );
        }
        if ( request.getEmergencyContactPhone() != null ) {
            member.setEmergencyContactPhone( request.getEmergencyContactPhone() );
        }
        if ( request.getBloodGroup() != null ) {
            member.setBloodGroup( request.getBloodGroup() );
        }
        if ( request.getMedicalNotes() != null ) {
            member.setMedicalNotes( request.getMedicalNotes() );
        }
        if ( request.getStatus() != null ) {
            member.setStatus( request.getStatus() );
        }
    }
}
