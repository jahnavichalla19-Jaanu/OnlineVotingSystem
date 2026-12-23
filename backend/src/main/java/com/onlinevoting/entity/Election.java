package com.onlinevoting.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "elections")
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "election_id")
    private Integer electionId;

    @Column(name = "election_name", nullable = false, length = 200)
    private String electionName;

    @Column(name = "election_type", length = 100)
    private String electionType;

    @Column(name = "constituency", length = 150)
    private String constituency;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "status", length = 50)
    private String status;

    @Column(name = "results_published")
    private Integer resultsPublished = 0;

    public Election() {}

    public Integer getElectionId() { return electionId; }
    public void setElectionId(Integer electionId) { this.electionId = electionId; }

    public String getElectionName() { return electionName; }
    public void setElectionName(String electionName) { this.electionName = electionName; }

    public String getElectionType() { return electionType; }
    public void setElectionType(String electionType) { this.electionType = electionType; }

    public String getConstituency() { return constituency; }
    public void setConstituency(String constituency) { this.constituency = constituency; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getResultsPublished() { return resultsPublished; }
    public void setResultsPublished(Integer resultsPublished) { this.resultsPublished = resultsPublished; }
}
