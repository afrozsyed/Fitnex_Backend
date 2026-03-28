package com.gymsaas.member.mapper;

import com.gymsaas.member.dto.CreateMemberRequest;
import com.gymsaas.member.dto.MemberResponse;
import com.gymsaas.member.entity.Member;
import org.mapstruct.*;
import org.mapstruct.Builder;

/**
 * MapStruct mapper for Member entity <-> DTOs.
 * Component model is spring (set via compiler arg in pom.xml).
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface MemberMapper {

    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gymId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "profilePicUrl", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "referredBy", expression = "java(request.getReferredBy() != null ? java.util.UUID.fromString(request.getReferredBy()) : null)")
    Member toEntity(CreateMemberRequest request);

    @Mapping(target = "fullName", expression = "java(member.getFullName())")
    MemberResponse toResponse(Member member);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gymId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "profilePicUrl", ignore = true)
    @Mapping(target = "joinedAt", ignore = true)
    @Mapping(target = "memberCode", ignore = true)
    @Mapping(target = "referredBy", ignore = true)
    void updateEntityFromRequest(com.gymsaas.member.dto.UpdateMemberRequest request, @MappingTarget Member member);
}
