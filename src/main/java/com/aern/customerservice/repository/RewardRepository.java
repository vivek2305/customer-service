package com.aern.customerservice.repository;

import com.aern.customerservice.entity.RewardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RewardRepository extends JpaRepository<RewardEntity , Long> {
}
