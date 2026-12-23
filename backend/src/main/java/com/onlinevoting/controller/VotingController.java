package com.onlinevoting.controller;

import com.onlinevoting.config.SessionKeys;
import com.onlinevoting.entity.Candidate;
import com.onlinevoting.entity.Election;
import com.onlinevoting.entity.Vote;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.CandidateRepository;
import com.onlinevoting.repository.ElectionRepository;
import com.onlinevoting.repository.VoteRepository;
import com.onlinevoting.repository.VoterRepository;
import com.onlinevoting.util.MetricsUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class VotingController {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;
    private final VoterRepository voterRepository;
    private final MetricsUtil metricsUtil;

    public VotingController(ElectionRepository electionRepository,
                            CandidateRepository candidateRepository,
                            VoteRepository voteRepository,
                            VoterRepository voterRepository,
                            MetricsUtil metricsUtil) {
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
        this.voterRepository = voterRepository;
        this.metricsUtil = metricsUtil;
    }

    public record CandidateResult(
            Integer candidateId,
            String fullName,
            String partyName,
            String partySymbol,
            String photo,
            String constituency,
            long voteCount,
            double percentage,
            boolean winner
    ) {}

    public record VotingHistoryEntry(
            String electionName,
            String candidateName,
            String partyName,
            String constituency,
            String voterAddress,
            LocalDateTime voteTime
    ) {}

    @GetMapping("/elections")
    public String listElections(Model model, HttpSession session) {
        List<Election> elections = electionRepository.findAllByOrderByStartDateDesc();
        model.addAttribute("elections", elections);
        model.addAttribute("loggedIn", session.getAttribute(SessionKeys.VOTER_ID) != null);
        return "elections";
    }

    @GetMapping("/results")
    public String publishedResults(Model model, HttpSession session) {
        List<Election> publishedElections = electionRepository.findAllByOrderByStartDateDesc().stream()
                .filter(e -> e.getResultsPublished() != null && e.getResultsPublished() == 1)
                .toList();
        model.addAttribute("publishedElections", publishedElections);
        model.addAttribute("listMode", true);
        model.addAttribute("loggedIn", session.getAttribute(SessionKeys.VOTER_ID) != null);
        return "results";
    }

    @GetMapping("/results/{electionId}")
    public String electionResults(@PathVariable Integer electionId, Model model, HttpSession session) {
        model.addAttribute("listMode", false);
        model.addAttribute("loggedIn", session.getAttribute(SessionKeys.VOTER_ID) != null);

        Optional<Election> electionOpt = electionRepository.findById(electionId);
        if (electionOpt.isEmpty()) {
            model.addAttribute("notFound", true);
            return "results";
        }

        Election election = electionOpt.get();
        model.addAttribute("election", election);

        if (election.getResultsPublished() == null || election.getResultsPublished() != 1) {
            model.addAttribute("resultsNotPublished", true);
            return "results";
        }

        List<Candidate> candidates = candidateRepository.findByElectionId(electionId);
        Map<Integer, Long> countsByCandidate = new HashMap<>();
        long totalVotes = 0;
        long maxVotes = 0;

        for (Candidate candidate : candidates) {
            long count = voteRepository.countByElectionIdAndCandidateId(electionId, candidate.getCandidateId());
            countsByCandidate.put(candidate.getCandidateId(), count);
            totalVotes += count;
            if (count > maxVotes) {
                maxVotes = count;
            }
        }

        final long finalTotalVotes = totalVotes;
        final long finalMaxVotes = maxVotes;

        List<CandidateResult> results = candidates.stream()
                .map(c -> {
                    long count = countsByCandidate.getOrDefault(c.getCandidateId(), 0L);
                    double pct = finalTotalVotes > 0 ? (count * 100.0) / finalTotalVotes : 0.0;
                    boolean isWinner = finalMaxVotes > 0 && count == finalMaxVotes;
                    return new CandidateResult(
                            c.getCandidateId(),
                            c.getFullName(),
                            c.getPartyName(),
                            c.getPartySymbol(),
                            c.getPhoto(),
                            c.getConstituency(),
                            count,
                            pct,
                            isWinner
                    );
                })
                .sorted(Comparator.comparingLong(CandidateResult::voteCount).reversed()
                        .thenComparing(CandidateResult::fullName, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();

        model.addAttribute("results", results);
        model.addAttribute("totalVotes", totalVotes);
        model.addAttribute("resultsNotPublished", false);
        return "results";
    }

    @GetMapping("/voter/dashboard")
    public String voterDashboard(HttpSession session, Model model) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        String voterName = (String) session.getAttribute(SessionKeys.VOTER_NAME);
        String registrationId = (String) session.getAttribute(SessionKeys.REGISTRATION_ID);

        List<Election> elections = electionRepository.findAllByOrderByStartDateDesc();
        long activeElectionsCount = elections.stream()
                .filter(e -> "Active".equalsIgnoreCase(e.getStatus()))
                .count();
        int votesCastCount = voteRepository.findByVoterIdOrderByVoteTimeDesc(voterId).size();

        model.addAttribute("voterId", voterId);
        model.addAttribute("voterName", voterName != null ? voterName : "Voter");
        model.addAttribute("registrationId", registrationId != null ? registrationId : "");
        model.addAttribute("activeElectionsCount", activeElectionsCount);
        model.addAttribute("totalElectionsCount", elections.size());
        model.addAttribute("votesCastCount", votesCastCount);
        return "voter/dashboard";
    }

    @GetMapping({"/vote", "/vote/{electionId}"})
    public String castVotePage(@PathVariable(required = false) Integer electionId,
                               @RequestParam(value = "error", required = false) String error,
                               HttpSession session,
                               Model model) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        List<Election> elections = electionRepository.findAllByOrderByStartDateDesc();
        Map<Integer, Election> electionMap = elections.stream()
                .collect(Collectors.toMap(Election::getElectionId, Function.identity(), (a, b) -> a));

        List<Candidate> candidates;
        if (electionId != null) {
            candidates = candidateRepository.findByElectionId(electionId);
            Election selectedElection = electionMap.get(electionId);
            model.addAttribute("selectedElection", selectedElection);
            model.addAttribute("selectedElectionId", electionId);
        } else {
            candidates = candidateRepository.findAll();
        }

        Set<Integer> votedElectionIds = voteRepository.findByVoterIdOrderByVoteTimeDesc(voterId).stream()
                .map(Vote::getElectionId)
                .collect(Collectors.toSet());

        model.addAttribute("elections", elections);
        model.addAttribute("electionMap", electionMap);
        model.addAttribute("candidates", candidates);
        model.addAttribute("votedElectionIds", votedElectionIds);
        model.addAttribute("errorCode", error);
        return "voter/castVote";
    }

    @PostMapping("/vote/cast")
    @Transactional(noRollbackFor = DataIntegrityViolationException.class)
    public String castVote(@RequestParam("candidateId") Integer candidateId,
                           @RequestParam(value = "electionId", required = false) Integer electionId,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        Boolean otpVerified = (Boolean) session.getAttribute(SessionKeys.OTP_VERIFIED);
        if (!Boolean.TRUE.equals(otpVerified)) {
            return "redirect:/otp?required=true";
        }

        Optional<Candidate> candidateOpt = candidateRepository.findById(candidateId);
        if (candidateOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Selected candidate was not found.");
            return "redirect:/vote?error=candidate_not_found";
        }

        Candidate candidate = candidateOpt.get();
        // Always derive electionId from the persisted candidate (matches legacy castVoteProcess.jsp)
        Integer resolvedElectionId = candidate.getElectionId();

        if (voteRepository.existsByVoterIdAndElectionId(voterId, resolvedElectionId)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You have already cast your vote in this election.");
            return "redirect:/vote?error=already_voted";
        }

        try {
            Vote vote = new Vote(voterId, candidateId, resolvedElectionId);
            voteRepository.saveAndFlush(vote);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You have already cast your vote in this election.");
            return "redirect:/vote?error=already_voted";
        }

        voterRepository.findById(voterId).ifPresent(voter -> {
            voter.setHasVoted(1);
            voterRepository.save(voter);
        });

        metricsUtil.incrementVotesCast();

        redirectAttributes.addFlashAttribute("candidateName", candidate.getFullName());
        redirectAttributes.addFlashAttribute("electionId", resolvedElectionId);
        redirectAttributes.addAttribute("electionId", resolvedElectionId);
        redirectAttributes.addAttribute("candidateName", candidate.getFullName());
        return "redirect:/vote/success";
    }

    @GetMapping("/vote/success")
    public String voteSuccess(@RequestParam(value = "electionId", required = false) Integer electionId,
                              @RequestParam(value = "candidateName", required = false) String candidateName,
                              Model model) {
        if (electionId != null && !model.containsAttribute("electionName")) {
            electionRepository.findById(electionId)
                    .ifPresent(e -> model.addAttribute("electionName", e.getElectionName()));
        }
        if (electionId != null && !model.containsAttribute("electionId")) {
            model.addAttribute("electionId", electionId);
        }
        if (candidateName != null && !model.containsAttribute("candidateName")) {
            model.addAttribute("candidateName", candidateName);
        }
        return "voter/voteSuccess";
    }

    @GetMapping("/voter/history")
    public String votingHistory(HttpSession session, Model model) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        List<Vote> votes = voteRepository.findByVoterIdOrderByVoteTimeDesc(voterId);
        Voter voter = voterRepository.findById(voterId).orElse(null);
        String voterAddress = voter != null && voter.getAddress() != null ? voter.getAddress() : "-";
        String voterConstituency = voter != null && voter.getConstituency() != null ? voter.getConstituency() : "-";

        Map<Integer, Election> electionsById = electionRepository.findAll().stream()
                .collect(Collectors.toMap(Election::getElectionId, Function.identity(), (a, b) -> a));
        Map<Integer, Candidate> candidatesById = candidateRepository.findAll().stream()
                .collect(Collectors.toMap(Candidate::getCandidateId, Function.identity(), (a, b) -> a));

        List<VotingHistoryEntry> historyEntries = new ArrayList<>();
        for (Vote vote : votes) {
            Election election = electionsById.get(vote.getElectionId());
            Candidate candidate = candidatesById.get(vote.getCandidateId());

            String electionName = election != null ? election.getElectionName() : "Election #" + vote.getElectionId();
            String candidateName = candidate != null ? candidate.getFullName() : "Candidate #" + vote.getCandidateId();
            String partyName = candidate != null && candidate.getPartyName() != null ? candidate.getPartyName() : "-";
            String constituency = candidate != null && candidate.getConstituency() != null
                    ? candidate.getConstituency()
                    : voterConstituency;

            historyEntries.add(new VotingHistoryEntry(
                    electionName,
                    candidateName,
                    partyName,
                    constituency,
                    voterAddress,
                    vote.getVoteTime()
            ));
        }

        model.addAttribute("history", historyEntries);
        return "voter/votingHistory";
    }
}
