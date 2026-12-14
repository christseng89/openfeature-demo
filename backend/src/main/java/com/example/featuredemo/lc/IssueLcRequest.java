package com.example.featuredemo.lc;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record IssueLcRequest(
    @NotBlank String userId,
    @NotBlank String applicantName,
    @NotBlank String beneficiaryName,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotBlank String currency,
    @NotBlank String documentReference
) {}
