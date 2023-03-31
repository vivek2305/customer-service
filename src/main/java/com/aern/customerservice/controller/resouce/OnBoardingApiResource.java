package com.aern.customerservice.controller.resouce;

import com.aern.customerservice.controller.api.OnBoardingApi;
import com.aern.customerservice.model.onboard.AuthenticationRequest;
import com.aern.customerservice.model.onboard.AuthenticationResponse;
import com.aern.customerservice.model.onboard.OTPRequest;
import com.aern.customerservice.model.onboard.ProfileResponse;
import com.aern.customerservice.model.onboard.ProfileUpdateRequest;
import com.aern.customerservice.service.onboard.OnBoardingApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OnBoardingApiResource implements OnBoardingApi {

    private final static Logger LOGGER = LoggerFactory.getLogger(OnBoardingApiResource.class);

    private final OnBoardingApiService onBoardingApiService;

    public OnBoardingApiResource(OnBoardingApiService onBoardingApiService) {
        this.onBoardingApiService = onBoardingApiService;
    }

    @Override
    public ResponseEntity<ProfileResponse> updateProfile(String phoneNumber, ProfileUpdateRequest updateRequest) {
        LOGGER.info("Update profile referralId : {} , phoneNumber : {}", updateRequest.getReferralId(),phoneNumber);
        ProfileResponse response = onBoardingApiService.updateProfile(phoneNumber,updateRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Override
    public ResponseEntity<ProfileResponse> getProfile(String phoneNumber) {
        ProfileResponse response = onBoardingApiService.getProfile(phoneNumber);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Override
    public ResponseEntity<?> sendOtp(OTPRequest otpRequest) {
        LOGGER.info("Received request to send otp for phoneNumber: {}" , otpRequest.getPhoneNumber());
        onBoardingApiService.sendOtp(otpRequest);
        return ResponseEntity.status(HttpStatus.OK).body("");
    }

    @Override
    public ResponseEntity<AuthenticationResponse> login(AuthenticationRequest authenticationRequest) {
        LOGGER.info("login request received for phoneNumber : {}", authenticationRequest.getPhoneNumber());
        AuthenticationResponse authResponse = onBoardingApiService.login(authenticationRequest);
        return ResponseEntity.status(HttpStatus.OK)
                .body(authResponse);
    }
}
