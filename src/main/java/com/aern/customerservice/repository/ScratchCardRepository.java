package com.aern.customerservice.repository;

import com.aern.customerservice.entity.ScratchCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScratchCardRepository extends JpaRepository<ScratchCardEntity , Long> {
    ScratchCardEntity findByScratchCardNum(String scratchCardNumber);

    List<ScratchCardEntity> findByPhoneNumber(String phoneNumber);
}
