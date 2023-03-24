package com.aern.customerservice.repository;

import com.aern.customerservice.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity,Long> {
    CustomerEntity findByPhoneNumber(String phoneNumber);

    CustomerEntity findByPhoneNumberAndOtp(String phoneNumber, String otpNumber);

    CustomerEntity findByReferralId(String referralId);
}
