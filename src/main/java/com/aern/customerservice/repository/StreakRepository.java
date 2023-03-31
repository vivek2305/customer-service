package com.aern.customerservice.repository;

import com.aern.customerservice.entity.StreakEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface StreakRepository extends JpaRepository<StreakEntity , Long> {
     boolean existsByLastUpdatedDate(LocalDate now);

    StreakEntity findByPhoneNumber(String phoneNumber);

    boolean existsByLastUpdatedDateAndPhoneNumber(LocalDate now, String phoneNumber);
}
