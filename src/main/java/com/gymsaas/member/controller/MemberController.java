package com.gymsaas.member.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.common.response.PagedResponse;
import com.gymsaas.member.dto.CreateMemberRequest;
import com.gymsaas.member.dto.MemberResponse;
import com.gymsaas.member.dto.UpdateMemberRequest;
import com.gymsaas.member.enums.MemberStatus;
import com.gymsaas.member.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Member management APIs")
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Create a new gym member")
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(
            @Valid @RequestBody CreateMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Member created successfully",
                        memberService.createMember(request)));
    }

    @GetMapping("/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get member by ID")
    public ResponseEntity<ApiResponse<MemberResponse>> getMember(
            @PathVariable UUID memberId) {
        return ResponseEntity.ok(ApiResponse.success(memberService.getMemberById(memberId)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get all members with pagination, search, and status filter")
    public ResponseEntity<ApiResponse<PagedResponse<MemberResponse>>> getAllMembers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) MemberStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PagedResponse<MemberResponse> result = memberService.getAllMembers(
                search, status, PageRequest.of(page, Math.min(size, 100), sort));

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PutMapping("/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'STAFF')")
    @Operation(summary = "Update member details")
    public ResponseEntity<ApiResponse<MemberResponse>> updateMember(
            @PathVariable UUID memberId,
            @Valid @RequestBody UpdateMemberRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Member updated successfully",
                memberService.updateMember(memberId, request)));
    }

    @DeleteMapping("/{memberId}")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Deactivate a member (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteMember(@PathVariable UUID memberId) {
        memberService.deleteMember(memberId);
        return ResponseEntity.ok(ApiResponse.success("Member deactivated successfully"));
    }
}
