package com.aern.customerservice.repository;

import com.aern.customerservice.entity.MerchantEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MerchantRepository extends JpaRepository<MerchantEntity , Long> {
}
