package com.gymsaas.membership.dto;

import com.gymsaas.membership.enums.BillingCycle;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class CreateMembershipPlanRequest {

    @NotBlank(message = "Plan name is required")
    @Size(max = 200)
    private String name;

    private String description;

    @NotNull(message = "Duration in days is required")
    @Min(value = 1, message = "Duration must be at least 1 day")
    private Integer durationDays;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    private BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Min(0)
    private Integer maxFreezes = 0;

    private Map<String, Object> features;

    private Integer sortOrder = 0;
}
