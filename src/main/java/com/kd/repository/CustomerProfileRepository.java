package com.kd.repository;

import com.kd.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {

    boolean existsByPhoneNumber(String phoneNumber);

    Optional<CustomerProfile> findByUserAccountId(Long userAccountId);
}
