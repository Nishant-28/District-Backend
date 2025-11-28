package com.nishant.ticketing_backend.catalog.user.service;

import com.workos.WorkOS;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final WorkOS workOS;

    @Value("${workos.client-id}")
    private String clientId;



}
