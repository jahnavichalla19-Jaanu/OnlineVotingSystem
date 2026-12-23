package com.onlinevoting.repository;

import com.onlinevoting.entity.Voter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VoterRepository extends JpaRepository<Voter, Integer> {
    Optional<Voter> findByRegistrationId(String registrationId);
    boolean existsByRegistrationId(String registrationId);
    boolean existsByAadhaarNumber(String aadhaarNumber);
    boolean existsByEmail(String email);
    List<Voter> findAllByOrderByCreatedAtDesc();
}
