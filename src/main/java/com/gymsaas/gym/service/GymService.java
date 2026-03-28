package com.gymsaas.gym.service;

import com.gymsaas.common.exception.CrossTenantAccessException;
import com.gymsaas.common.exception.ResourceNotFoundException;
import com.gymsaas.common.tenant.TenantContext;
import com.gymsaas.gym.dto.GymResponse;
import com.gymsaas.gym.entity.Gym;
import com.gymsaas.gym.repository.GymRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GymService {

    private final GymRepository gymRepository;

    @Cacheable(value = "gym-details", key = "#gymId")
    public GymResponse getGymById(UUID gymId) {
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new ResourceNotFoundException("Gym", "id", gymId));
        return toResponse(gym);
    }

    public GymResponse getMyGym() {
        UUID gymId = currentGymId();
        return getGymById(gymId);
    }

    @Transactional
    public GymResponse updateMyGym(com.gymsaas.gym.dto.UpdateGymRequest request) {
        UUID gymId = currentGymId();
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new ResourceNotFoundException("Gym", "id", gymId));

        if (request.getName() != null) gym.setName(request.getName());
        if (request.getPhone() != null) gym.setPhone(request.getPhone());
        if (request.getAddress() != null) gym.setAddress(request.getAddress());
        if (request.getCity() != null) gym.setCity(request.getCity());
        if (request.getState() != null) gym.setState(request.getState());
        if (request.getLogoUrl() != null) gym.setLogoUrl(request.getLogoUrl());
        if (request.getWebsite() != null) gym.setWebsite(request.getWebsite());
        if (request.getDescription() != null) gym.setDescription(request.getDescription());

        gym = gymRepository.save(gym);
        return toResponse(gym);
    }

    private UUID currentGymId() {
        String id = TenantContext.getCurrentGymId();
        if (id == null) throw new CrossTenantAccessException();
        return UUID.fromString(id);
    }

    private GymResponse toResponse(Gym gym) {
        GymResponse r = new GymResponse();
        r.setId(gym.getId());
        r.setName(gym.getName());
        r.setSlug(gym.getSlug());
        r.setEmail(gym.getEmail());
        r.setPhone(gym.getPhone());
        r.setAddress(gym.getAddress());
        r.setCity(gym.getCity());
        r.setState(gym.getState());
        r.setCountry(gym.getCountry());
        r.setLogoUrl(gym.getLogoUrl());
        r.setStatus(gym.getStatus());
        r.setTimezone(gym.getTimezone());
        r.setCurrency(gym.getCurrency());
        r.setMaxMembers(gym.getMaxMembers());
        r.setCreatedAt(gym.getCreatedAt());
        return r;
    }
}
