package com.onlinevoting.repository;

import com.onlinevoting.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByRegistrationId(String registrationId);
    boolean existsByRegistrationId(String registrationId);
}
