package com.gymsaas.member.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.exception.ValidationException;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.member.dto.CreateMemberRequest;
import com.gymsaas.member.dto.MemberResponse;
import com.gymsaas.member.dto.UpdateMemberRequest;
import com.gymsaas.member.entity.Member;
import com.gymsaas.member.enums.MemberStatus;
import com.gymsaas.member.mapper.MemberMapper;
import com.gymsaas.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Member service — enforces multi-tenancy via TenantContext on all operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberMapper memberMapper;

    @Transactional
    public MemberResponse createMember(CreateMemberRequest request) {
        UUID gymId = currentGymId();

        if (memberRepository.existsByGymIdAndPhone(gymId, request.getPhone())) {
            throw new ValidationException("A member with phone " + request.getPhone() + " already exists");
        }

        String memberCode = generateMemberCode(gymId, request);
        if (memberRepository.existsByGymIdAndMemberCode(gymId, memberCode)) {
            memberCode = memberCode + "-" + System.currentTimeMillis() % 1000;
        }

        Member member = memberMapper.toEntity(request);
        member.setGymId(gymId);
        member.setMemberCode(memberCode);
        member.setStatus(MemberStatus.ACTIVE);

        member = memberRepository.save(member);
        log.info("Member created: {} in gym {}", member.getId(), gymId);
        return memberMapper.toResponse(member);
    }

    public MemberResponse getMemberById(UUID memberId) {
        Member member = findMemberInCurrentGym(memberId);
        return memberMapper.toResponse(member);
    }

    public PagedResponse<MemberResponse> getAllMembers(String search, MemberStatus status, Pageable pageable) {
        UUID gymId = currentGymId();
        Page<Member> page;

        if (StringUtils.isNotBlank(search)) {
            page = memberRepository.searchMembers(gymId, search, pageable);
        } else if (status != null) {
            page = memberRepository.findAllByGymIdAndStatus(gymId, status, pageable);
        } else {
            page = memberRepository.findAllByGymId(gymId, pageable);
        }

        return PagedResponse.of(page.map(memberMapper::toResponse));
    }

    @Transactional
    public MemberResponse updateMember(UUID memberId, UpdateMemberRequest request) {
        Member member = findMemberInCurrentGym(memberId);

        // Validate phone uniqueness if changing
        if (StringUtils.isNotBlank(request.getPhone())
                && !request.getPhone().equals(member.getPhone())
                && memberRepository.existsByGymIdAndPhone(member.getGymId(), request.getPhone())) {
            throw new ValidationException("Phone number already in use by another member");
        }

        memberMapper.updateEntityFromRequest(request, member);
        member = memberRepository.save(member);
        log.info("Member updated: {} in gym {}", memberId, member.getGymId());
        return memberMapper.toResponse(member);
    }

    @Transactional
    public void deleteMember(UUID memberId) {
        Member member = findMemberInCurrentGym(memberId);
        member.setStatus(MemberStatus.INACTIVE);
        memberRepository.save(member);
        log.info("Member deactivated: {} in gym {}", memberId, member.getGymId());
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private Member findMemberInCurrentGym(UUID memberId) {
        UUID gymId = currentGymId();
        return memberRepository.findByGymIdAndId(gymId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member", "id", memberId));
    }

    private UUID currentGymId() {
        String gymIdStr = TenantContext.getCurrentGymId();
        if (gymIdStr == null) throw new CrossTenantAccessException("No tenant context available");
        return UUID.fromString(gymIdStr);
    }

    private String generateMemberCode(UUID gymId, CreateMemberRequest request) {
        if (StringUtils.isNotBlank(request.getMemberCode())) {
            return request.getMemberCode().toUpperCase();
        }
        long count = memberRepository.countByGymId(gymId);
        String initials = request.getFirstName().substring(0, 1).toUpperCase()
                + request.getLastName().substring(0, 1).toUpperCase();
        return initials + String.format("%04d", count + 1);
    }
}
