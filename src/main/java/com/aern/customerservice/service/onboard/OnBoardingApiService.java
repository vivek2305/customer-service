package com.aern.customerservice.service.onboard;

import com.aern.customerservice.entity.CustomerEntity;
import com.aern.customerservice.enums.Gender;
import com.aern.customerservice.exception.InvalidDataException;
import com.aern.customerservice.model.onboard.AuthenticationRequest;
import com.aern.customerservice.model.onboard.AuthenticationResponse;
import com.aern.customerservice.model.onboard.OTPRequest;
import com.aern.customerservice.model.onboard.ProfileResponse;
import com.aern.customerservice.model.onboard.ProfileUpdateRequest;
import com.aern.customerservice.repository.CustomerRepository;
import com.aern.customerservice.service.cumulative.CustomerRewardStreakService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Random;

@Service
public class OnBoardingApiService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OnBoardingApiService.class);
    private final SNSService snsService;
    private final CustomerRepository customerRepository;
    private final CustomerRewardStreakService customerRewardStreakService;
    @Autowired
    private JwtEncoder encoder;

    @Autowired
    public OnBoardingApiService(SNSService snsService,
                                CustomerRepository customerRepository,
                                CustomerRewardStreakService customerRewardStreakService) {
        this.snsService = snsService;
        this.customerRepository = customerRepository;
        this.customerRewardStreakService = customerRewardStreakService;
    }


    public void sendOtp(OTPRequest otpRequest) {
        if (Objects.equals(otpRequest.getPhoneNumber(), "8888888888")) {
            save("8888888888", "8825", otpRequest);
            return;
        }
        String phoneNumber = "+91" + otpRequest.getPhoneNumber();
        String otp = String.format("%04d", new Random().nextInt(1000));
        String message = generateSNSTextMessage(otp, otpRequest.getHashKey());
        snsService.sendTextSMS(phoneNumber, message);
        save(otpRequest.getPhoneNumber(), otp, otpRequest);

    }

    private String generateSNSTextMessage(String otp, String hashKey) {
        return "Your Aern app verification code is " + otp + "\n- Thank You.\n" + hashKey;
    }

    private void save(String phoneNumber, String otp, OTPRequest otpRequest) {
        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        if (Objects.isNull(customer)) {
            CustomerEntity customers = new CustomerEntity();
            customers.setOtp(otp);
            customers.setPhoneNumber(phoneNumber);
            customers.setReferralId(referralIdGenerator(phoneNumber));
            customerRepository.save(customers);
            customerRewardStreakService.addRewardPoints(phoneNumber,"200");
        } else {
            customer.setOtp(otp);
            customerRepository.save(customer);
        }
    }

    public ProfileResponse updateProfile(String phoneNumber, ProfileUpdateRequest profileUpdateRequest) {

        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        if (customer == null) {
            throw new InvalidDataException(String.format("customer does not exists with :%s",phoneNumber));
        }
        if (Objects.isNull(customer.getReferralId())) {
            customer.setReferralId(referralIdGenerator(phoneNumber));
        }
        customer.setDateOfBirth(profileUpdateRequest.getDateOfBirth());
        customer.setGender(Gender.valueOf(profileUpdateRequest.getGender()));
        customer.setFullName(profileUpdateRequest.getFullName());
        customer.setEmailId(profileUpdateRequest.getEmailId());
        customer.setDeviceId(profileUpdateRequest.getDeviceId());
        if (Objects.nonNull(profileUpdateRequest.getReferralId())
                && StringUtils.hasText(profileUpdateRequest.getReferralId())) {
            LOGGER.info(String.format(" user registered by referral ID : %s ",profileUpdateRequest.getReferralId()));

            CustomerEntity referralEntity = customerRepository.findByReferralId(profileUpdateRequest.getReferralId());

            if (referralEntity.getReferralId().equals(profileUpdateRequest.getReferralId())) {
                throw new InvalidDataException(
                        String.format("cannot use your referralId : %s", profileUpdateRequest.getReferralId()));
            } else if (referralEntity != null) {
                LOGGER.info(String.format("adding referral points for %s at %s", phoneNumber, LocalDate.now()));
                customerRewardStreakService.addRewardPoints(referralEntity.getPhoneNumber(),"100");
            } else if (referralEntity.getReferralId().equals(profileUpdateRequest.getReferralId())) {
                throw new InvalidDataException(
                        String.format("cannot use your referralId : %s", profileUpdateRequest.getReferralId()));
            } else {
                throw new InvalidDataException(
                        String.format("Invalid referralId provided: %s", profileUpdateRequest.getReferralId()));
            }

        }
        customerRepository.save(customer);
        ProfileResponse profile = new ProfileResponse();
        BeanUtils.copyProperties(customer, profile);
        return profile;
    }

    public ProfileResponse getProfile(String phoneNumber) {
        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        ProfileResponse profileResponse = new ProfileResponse();
        BeanUtils.copyProperties(customer, profileResponse);
        return profileResponse;
    }

    public AuthenticationResponse login(AuthenticationRequest authenticationRequest) {

        CustomerEntity customer =
                customerRepository.findByPhoneNumberAndOtp(authenticationRequest.getPhoneNumber(),
                        authenticationRequest.getOtpNumber());

        String token = generateToken(authenticationRequest.getPhoneNumber());
        return AuthenticationResponse.builder()
                .fullName(customer.getFullName() == null ? "NoName" : customer.getFullName())
                .tokenType("Bearer")
                .token(token).build();
    }

    private String generateToken(String phoneNumber) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("http://aern.money.com")
                .issuedAt(now)
                .subject(phoneNumber)
                .build();
        return this.encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String referralIdGenerator(String phoneNumber) {
        String referralCode = phoneNumber.substring(6, 10);
        char[] chars = "abcdefghijklmnopqrstuvwxyz1234567890".toCharArray();
        StringBuilder sb = new StringBuilder();
        Random random = new SecureRandom();
        for (int i = 0; i < 8; i++) {
            char c = chars[random.nextInt(chars.length)];
            sb.append(c);
        }
        referralCode = referralCode + sb.toString();
        return referralCode;
    }
}
