package com.yogesh.razorpay.merchant.dto.request;

import com.yogesh.razorpay.common.enums.Environment;

public record CreateApiKeyRequest(
        Environment environment
) {
}
