package com.gymsaas.gym.controller;

import com.gymsaas.common.response.ApiResponse;
import com.gymsaas.gym.dto.GymResponse;
import com.gymsaas.gym.dto.UpdateGymRequest;
import com.gymsaas.gym.service.GymService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/gym")
@RequiredArgsConstructor
@Tag(name = "Gym", description = "Gym profile management")
public class GymController {

    private final GymService gymService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('GYM_ADMIN', 'TRAINER', 'STAFF')")
    @Operation(summary = "Get current gym profile")
    public ResponseEntity<ApiResponse<GymResponse>> getMyGym() {
        return ResponseEntity.ok(ApiResponse.success(gymService.getMyGym()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAnyRole('GYM_ADMIN')")
    @Operation(summary = "Update gym profile")
    public ResponseEntity<ApiResponse<GymResponse>> updateMyGym(
            @RequestBody UpdateGymRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Gym updated",
                gymService.updateMyGym(request)));
    }
}
