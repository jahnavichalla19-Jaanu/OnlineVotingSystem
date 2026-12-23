package com.onlinevoting.repository;

import com.onlinevoting.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Integer> {
    boolean existsByVoterIdAndElectionId(Integer voterId, Integer electionId);
    List<Vote> findByVoterIdOrderByVoteTimeDesc(Integer voterId);
    List<Vote> findAllByOrderByVoteTimeDesc();
    long countByElectionIdAndCandidateId(Integer electionId, Integer candidateId);
}
