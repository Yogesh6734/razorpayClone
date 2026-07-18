package com.yogesh.razorpay.merchant.service.iml;

import com.yogesh.razorpay.common.enums.MerchantStatus;
import com.yogesh.razorpay.common.enums.UserRole;
import com.yogesh.razorpay.common.exception.DuplicateResourceException;
import com.yogesh.razorpay.common.exception.ResourceNotFoundException;
import com.yogesh.razorpay.merchant.dto.request.LoginRequest;
import com.yogesh.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.yogesh.razorpay.merchant.dto.response.LoginResponse;
import com.yogesh.razorpay.merchant.dto.response.MerchantResponse;
import com.yogesh.razorpay.merchant.entity.AppUser;
import com.yogesh.razorpay.merchant.entity.Merchant;
import com.yogesh.razorpay.merchant.mapper.MerchantMapper;
import com.yogesh.razorpay.merchant.repository.AppUserRepository;
import com.yogesh.razorpay.merchant.repository.MerchantRepository;
import com.yogesh.razorpay.merchant.security.JwtUtil;
import com.yogesh.razorpay.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final MerchantRepository merchantRepository;
    private final MerchantMapper merchantMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignUpRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Merchant with email " + request.email() + " already exists", "DUPLICATE_MERCHANT_EMAIL");
        }

        Merchant merchant = merchantMapper.toEntityFromSignUpRequest(request);
        merchant.setStatus(MerchantStatus.PENDING_KYC);

        merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .merchant(merchant)
                .role(UserRole.OWNER)
                .build();

        appUserRepository.save(appUser);

        return merchantMapper.toResponse(merchant);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        AppUser appUser = appUserRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.email()));

        String token = jwtUtil.generateAccessToken(request.email(), appUser.getMerchant().getId(), appUser.getRole().toString());

        return new LoginResponse(token);
    }
}
