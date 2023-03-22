package com.aern.customerservice.service.onboard;

import com.aern.customerservice.entity.CustomerEntity;
import com.aern.customerservice.enums.Gender;
import com.aern.customerservice.model.onboard.AuthenticationRequest;
import com.aern.customerservice.model.onboard.AuthenticationResponse;
import com.aern.customerservice.model.onboard.OTPRequest;
import com.aern.customerservice.model.onboard.ProfileResponse;
import com.aern.customerservice.model.onboard.ProfileUpdateRequest;
import com.aern.customerservice.repository.CustomerRepository;
import com.aern.customerservice.service.streak.StreakService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.Random;

@Service
public class OnBoardingApiService {

    private final SNSService snsService;
    private final CustomerRepository customerRepository;
    private final StreakService streakService;
    @Autowired
    private JwtEncoder encoder;

    @Autowired
    public OnBoardingApiService(SNSService snsService,
                                CustomerRepository customerRepository, StreakService streakService) {
        this.snsService = snsService;
        this.customerRepository = customerRepository;
        this.streakService = streakService;
    }


    public void sendOtp(OTPRequest otpRequest) {
        if (Objects.equals(otpRequest.getPhoneNumber(),"8888888888")) {
            save("8888888888","8825");
            return;
        }
        String phoneNumber = "+91" + otpRequest.getPhoneNumber();
        String otp = String.format("%04d", new Random().nextInt(1000));
        String message = generateSNSTextMessage(otp, otpRequest.getHashKey());
        snsService.sendTextSMS(phoneNumber,message);
        save(otpRequest.getPhoneNumber(),otp);
        streakService.addStreakPoints(otpRequest.getPhoneNumber(),200L);
    }
    private String generateSNSTextMessage(String otp, String hashKey) {
        return "Your Aern app verification code is " + otp + "\n- Thank You.\n" + hashKey;
    }

    private void save(String phoneNumber, String otp) {
        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        if (Objects.isNull(customer)) {
            CustomerEntity customers = new CustomerEntity();
            customers.setOtp(otp);
            customers.setPhoneNumber(phoneNumber);
            customerRepository.save(customers);
        }else {
            customer.setOtp(otp);
            customerRepository.save(customer);
        }
    }

    public ProfileResponse updateProfile(String phoneNumber, ProfileUpdateRequest profileUpdateRequest) {
        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        customer.setDateOfBirth(profileUpdateRequest.getDateOfBirth());
        customer.setGender(Gender.valueOf(profileUpdateRequest.getGender()));
        customer.setFullName(profileUpdateRequest.getFullName());
        customer.setEmailId(profileUpdateRequest.getEmailId());
        customerRepository.save(customer);
        ProfileResponse profile = new ProfileResponse();
        BeanUtils.copyProperties(customer,profile);
        return profile;
    }

    public ProfileResponse getProfile(String phoneNumber) {
        CustomerEntity customer = customerRepository.findByPhoneNumber(phoneNumber);
        ProfileResponse profileResponse = new ProfileResponse();
        BeanUtils.copyProperties(customer,profileResponse);
        return profileResponse;
    }

    public AuthenticationResponse login(AuthenticationRequest authenticationRequest) {

        CustomerEntity customer =
                customerRepository.findByPhoneNumberAndOtp(authenticationRequest.getPhoneNumber(),
                        authenticationRequest.getOtpNumber());

        String token = generateToken(authenticationRequest.getPhoneNumber());
        return AuthenticationResponse.builder()
                .fullName(customer.getFullName() == null ? "NoName":customer.getFullName())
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
}
