package com.onlinevoting.repository;

import com.onlinevoting.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Integer> {
    List<Candidate> findByElectionId(Integer electionId);
}
