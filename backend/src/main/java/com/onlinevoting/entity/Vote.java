package com.onlinevoting.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "votes",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_voter_election",
        columnNames = {"voter_id", "election_id"}
    )
)
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vote_id")
    private Integer voteId;

    @Column(name = "voter_id", nullable = false)
    private Integer voterId;

    @Column(name = "candidate_id", nullable = false)
    private Integer candidateId;

    @Column(name = "election_id", nullable = false)
    private Integer electionId;

    @Column(name = "vote_time", insertable = false, updatable = false)
    private LocalDateTime voteTime;

    public Vote() {}

    public Vote(Integer voterId, Integer candidateId, Integer electionId) {
        this.voterId = voterId;
        this.candidateId = candidateId;
        this.electionId = electionId;
    }

    public Integer getVoteId() { return voteId; }
    public void setVoteId(Integer voteId) { this.voteId = voteId; }

    public Integer getVoterId() { return voterId; }
    public void setVoterId(Integer voterId) { this.voterId = voterId; }

    public Integer getCandidateId() { return candidateId; }
    public void setCandidateId(Integer candidateId) { this.candidateId = candidateId; }

    public Integer getElectionId() { return electionId; }
    public void setElectionId(Integer electionId) { this.electionId = electionId; }

    public LocalDateTime getVoteTime() { return voteTime; }
    public void setVoteTime(LocalDateTime voteTime) { this.voteTime = voteTime; }
}
