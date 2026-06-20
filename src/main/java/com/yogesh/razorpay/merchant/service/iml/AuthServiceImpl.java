package com.yogesh.razorpay.merchant.service.iml;

import com.yogesh.razorpay.common.enums.UserRole;
import com.yogesh.razorpay.common.exception.DuplicateResourceException;
import com.yogesh.razorpay.merchant.dto.request.MerchantSignUpRequest;
import com.yogesh.razorpay.merchant.dto.response.MerchantResponse;
import com.yogesh.razorpay.merchant.entity.AppUser;
import com.yogesh.razorpay.merchant.entity.Merchant;
import com.yogesh.razorpay.merchant.repository.AppUserRepository;
import com.yogesh.razorpay.merchant.repository.MerchantRepository;
import com.yogesh.razorpay.merchant.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final MerchantRepository merchantRepository;

    @Override
    @Transactional
    public MerchantResponse signup(MerchantSignUpRequest request) {
        if (merchantRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Merchant with email " + request.email() + " already exists", "DUPLICATE_MERCHANT_EMAIL");
        }

        Merchant merchant = Merchant.builder()
                .businessName(request.businessName())
                .businessType(request.businessType())
                .name(request.email())
                .email(request.email())
                .build();

        merchantRepository.save(merchant);

        AppUser appUser = AppUser.builder()
                .email(request.email())
                .passwordHash(request.password())
                .merchant(merchant)
                .role(UserRole.OWNER)
                .build();

        appUserRepository.save(appUser);

        return new MerchantResponse(merchant.getId(),merchant.getName(),
                merchant.getEmail(), merchant.getBusinessName(),
                merchant.getBusinessType(),merchant.getStatus());
    }
}
