package com.aern.customerservice.repository;

import com.aern.customerservice.entity.StreakEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StreakRepository extends JpaRepository<StreakEntity , Long> {
    StreakEntity findByPhoneNumber(String phoneNumber);
}
