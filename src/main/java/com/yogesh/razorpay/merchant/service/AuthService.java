package com.yogesh.razorpay.merchant.service;

import com.yogesh.razorpay.merchant.dto.request.LoginRequest;
import com.yogesh.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.yogesh.razorpay.merchant.dto.response.LoginResponse;
import com.yogesh.razorpay.merchant.dto.response.MerchantResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

public interface AuthService {
    MerchantResponse signup(MerchantSignUpRequest request);

    LoginResponse login(LoginRequest request);
}
