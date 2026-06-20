package com.yogesh.razorpay.merchant.dto.response;

import com.yogesh.razorpay.common.enums.BusinessType;
import com.yogesh.razorpay.common.enums.MerchantStatus;

import java.util.UUID;

public record MerchantResponse(
        UUID id,
        String name,
        String email,
        String businessName,
        BusinessType businessType,
        MerchantStatus merchantStatus
) {
}
