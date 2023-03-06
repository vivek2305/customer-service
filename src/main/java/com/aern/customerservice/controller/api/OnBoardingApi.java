package com.aern.customerservice.controller.api;

import com.aern.customerservice.model.onboard.AuthenticationRequest;
import com.aern.customerservice.model.onboard.AuthenticationResponse;
import com.aern.customerservice.model.onboard.OTPRequest;
import com.aern.customerservice.model.onboard.ProfileResponse;
import com.aern.customerservice.model.onboard.ProfileUpdateRequest;
import com.aern.customerservice.utils.RegexUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@RequestMapping(path = "/api/v1/")
public interface OnBoardingApi {

    @PutMapping(path = "/profile/{phoneNumber}")
    ResponseEntity<ProfileResponse> updateProfile(@PathVariable String phoneNumber,
                                                  @RequestBody @Valid ProfileUpdateRequest updateRequest);

    @GetMapping(path = "/profile/{phoneNumber}")
    ResponseEntity<ProfileResponse> getProfile(@PathVariable("phoneNumber") String phoneNumber);

    @PostMapping(path = "/otp")
    ResponseEntity<?> sendOtp(@RequestBody @Valid OTPRequest otpRequest);

    @PostMapping(path = "/login")
    ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid AuthenticationRequest authenticationRequest);

}
