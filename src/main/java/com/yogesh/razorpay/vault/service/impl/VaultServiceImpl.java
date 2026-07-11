package com.yogesh.razorpay.vault.service.impl;

import com.yogesh.razorpay.vault.dto.request.TokenizeRequest;
import com.yogesh.razorpay.vault.dto.response.TokenizeResponse;
import com.yogesh.razorpay.vault.repository.CardTokenRepository;
import com.yogesh.razorpay.vault.repository.VaultCardRepository;
import com.yogesh.razorpay.vault.service.VaultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VaultServiceImpl implements VaultService {

    private final VaultCardRepository vaultCardRepository;
    private final CardTokenRepository cardTokenRepository;

    @Override
    public TokenizeResponse tokenize(TokenizeRequest tokenizeRequest, UUID merchantId) {
        return null;
    }
}
