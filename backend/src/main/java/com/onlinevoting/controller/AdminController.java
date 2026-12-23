package com.onlinevoting.controller;

import com.onlinevoting.entity.Candidate;
import com.onlinevoting.entity.Election;
import com.onlinevoting.entity.Party;
import com.onlinevoting.entity.Vote;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.CandidateRepository;
import com.onlinevoting.repository.ElectionRepository;
import com.onlinevoting.repository.PartyRepository;
import com.onlinevoting.repository.VoteRepository;
import com.onlinevoting.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final VoterRepository voterRepository;
    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final PartyRepository partyRepository;
    private final VoteRepository voteRepository;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public AdminController(VoterRepository voterRepository,
                           ElectionRepository electionRepository,
                           CandidateRepository candidateRepository,
                           PartyRepository partyRepository,
                           VoteRepository voteRepository) {
        this.voterRepository = voterRepository;
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.partyRepository = partyRepository;
        this.voteRepository = voteRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("voterCount", voterRepository.count());
        model.addAttribute("electionCount", electionRepository.count());
        model.addAttribute("candidateCount", candidateRepository.count());
        model.addAttribute("partyCount", partyRepository.count());
        model.addAttribute("voteCount", voteRepository.count());
        return "admin/dashboard";
    }

    @GetMapping("/elections")
    public String manageElections(Model model) {
        List<Election> elections = electionRepository.findAllByOrderByStartDateDesc();
        model.addAttribute("elections", elections);
        return "admin/manageElections";
    }

    @GetMapping("/elections/new")
    public String createElectionForm() {
        return "admin/createElection";
    }

    @PostMapping("/elections/new")
    public String createElection(
            @RequestParam("electionName") String electionName,
            @RequestParam("electionType") String electionType,
            @RequestParam("constituency") String constituency,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam("status") String status) {

        Election election = new Election();
        election.setElectionName(electionName.trim());
        election.setElectionType(electionType.trim());
        election.setConstituency(constituency.trim());
        election.setStartDate(startDate);
        election.setEndDate(endDate);
        election.setStatus(status.trim());
        election.setResultsPublished(0);

        electionRepository.save(election);
        return "redirect:/admin/elections?created=true";
    }

    @PostMapping("/elections/{id}/delete")
    public String deleteElection(@PathVariable("id") Integer id) {
        if (electionRepository.existsById(id)) {
            electionRepository.deleteById(id);
        }
        return "redirect:/admin/elections?deleted=true";
    }

    @GetMapping("/results")
    public String publishResultsPage(Model model) {
        List<Election> elections = electionRepository.findAllByOrderByStartDateDesc();
        model.addAttribute("elections", elections);
        return "admin/publishResults";
    }

    @PostMapping("/results/{id}/publish")
    public String publishResults(@PathVariable("id") Integer id) {
        electionRepository.findById(id).ifPresent(election -> {
            election.setResultsPublished(1);
            electionRepository.save(election);
        });
        return "redirect:/admin/results?published=true";
    }

    @GetMapping("/parties")
    public String manageParties(Model model) {
        List<Party> parties = partyRepository.findAll();
        model.addAttribute("parties", parties);
        return "admin/manageParties";
    }

    @PostMapping("/parties/new")
    public String createParty(
            @RequestParam("partyName") String partyName,
            @RequestParam(value = "partyPresident", required = false) String partyPresident,
            @RequestParam(value = "headquarters", required = false) String headquarters,
            @RequestParam(value = "partySymbolFile", required = false) MultipartFile partySymbolFile,
            RedirectAttributes redirectAttributes) {

        String trimmedName = partyName != null ? partyName.trim() : "";
        if (trimmedName.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Party name is required.");
            return "redirect:/admin/parties?error=true";
        }

        Party party = new Party();
        party.setPartyName(trimmedName);
        party.setPartyPresident(partyPresident != null ? partyPresident.trim() : null);
        party.setHeadquarters(headquarters != null ? headquarters.trim() : null);

        try {
            if (partySymbolFile != null && !partySymbolFile.isEmpty()) {
                party.setPartySymbol(saveImageFile(partySymbolFile, "partySymbols"));
            }
        } catch (IllegalArgumentException | IOException ex) {
            redirectAttributes.addFlashAttribute("error", "File upload failed: " + ex.getMessage());
            return "redirect:/admin/parties?error=true";
        }

        partyRepository.save(party);
        return "redirect:/admin/parties?created=true";
    }

    @PostMapping("/parties/{id}/delete")
    public String deleteParty(@PathVariable("id") Integer id) {
        if (partyRepository.existsById(id)) {
            partyRepository.deleteById(id);
        }
        return "redirect:/admin/parties?deleted=true";
    }

    @GetMapping("/candidates")
    public String manageCandidates(Model model) {
        List<Candidate> candidates = candidateRepository.findAll(Sort.by(Sort.Direction.DESC, "candidateId"));
        Map<Integer, String> electionNames = new HashMap<>();
        for (Election election : electionRepository.findAll()) {
            electionNames.put(election.getElectionId(), election.getElectionName());
        }
        model.addAttribute("candidates", candidates);
        model.addAttribute("electionNames", electionNames);
        return "admin/manageCandidates";
    }

    @PostMapping("/candidates/{id}/delete")
    public String deleteCandidate(@PathVariable("id") Integer id) {
        if (candidateRepository.existsById(id)) {
            candidateRepository.deleteById(id);
        }
        return "redirect:/admin/candidates?deleted=true";
    }

    @GetMapping("/candidates/new")
    public String candidateRegistrationForm(Model model) {
        model.addAttribute("elections", electionRepository.findAllByOrderByStartDateDesc());
        return "admin/candidateRegistration";
    }

    @PostMapping("/candidates/new")
    public String registerCandidate(
            @RequestParam("electionId") Integer electionId,
            @RequestParam("fullName") String fullName,
            @RequestParam("gender") String gender,
            @RequestParam("dob") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dob,
            @RequestParam("partyName") String partyName,
            @RequestParam(value = "qualification", required = false) String qualification,
            @RequestParam(value = "manifesto", required = false) String manifesto,
            @RequestParam("constituency") String constituency,
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "partySymbolFile", required = false) MultipartFile partySymbolFile,
            RedirectAttributes redirectAttributes) {

        Candidate candidate = new Candidate();
        candidate.setElectionId(electionId);
        candidate.setFullName(fullName.trim());
        candidate.setGender(gender.trim());
        candidate.setDob(dob);
        candidate.setPartyName(partyName.trim());
        candidate.setQualification(qualification != null ? qualification.trim() : null);
        candidate.setManifesto(manifesto != null ? manifesto.trim() : null);
        candidate.setConstituency(constituency.trim());

        try {
            if (photo != null && !photo.isEmpty()) {
                candidate.setPhoto(saveImageFile(photo, "candidatePhotos"));
            }
            if (partySymbolFile != null && !partySymbolFile.isEmpty()) {
                candidate.setPartySymbol(saveImageFile(partySymbolFile, "partySymbols"));
            }
        } catch (IllegalArgumentException | IOException ex) {
            redirectAttributes.addFlashAttribute("error", "File upload failed: " + ex.getMessage());
            return "redirect:/admin/candidates/new?error=true";
        }

        candidateRepository.save(candidate);
        return "redirect:/admin/candidates/new?created=true";
    }

    @GetMapping("/voters")
    public String manageVoters(
            @RequestParam(value = "registrationId", required = false) String registrationId,
            Model model) {

        List<Voter> voters;
        String query = registrationId != null ? registrationId.trim() : "";
        if (!query.isEmpty()) {
            voters = voterRepository.findByRegistrationId(query)
                    .map(Collections::singletonList)
                    .orElse(Collections.emptyList());
        } else {
            voters = voterRepository.findAllByOrderByCreatedAtDesc();
        }

        model.addAttribute("voters", voters);
        model.addAttribute("registrationId", query);
        return "admin/manageVoters";
    }

    @PostMapping("/voters/{id}/delete")
    public String deleteVoter(@PathVariable("id") Integer id) {
        if (voterRepository.existsById(id)) {
            voterRepository.deleteById(id);
        }
        return "redirect:/admin/voters?deleted=true";
    }

    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {
        List<Voter> voters = voterRepository.findAllByOrderByCreatedAtDesc();
        List<Candidate> candidates = candidateRepository.findAll(Sort.by(Sort.Direction.DESC, "candidateId"));
        List<Vote> votes = voteRepository.findAllByOrderByVoteTimeDesc();

        model.addAttribute("voters", voters);
        model.addAttribute("candidates", candidates);
        model.addAttribute("votes", votes);
        return "admin/auditLogs";
    }

    private String saveImageFile(MultipartFile file, String subFolder) throws IOException {
        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null) {
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex).toLowerCase(Locale.ROOT);
            }
        }
        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only image files (.jpg, .jpeg, .png, .gif, .webp) are allowed.");
        }

        Path targetDir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(subFolder).normalize();
        Files.createDirectories(targetDir);

        String safeFileName = UUID.randomUUID() + extension;
        Path targetFile = targetDir.resolve(safeFileName).normalize();
        if (!targetFile.startsWith(targetDir)) {
            throw new SecurityException("Invalid file path.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
        return safeFileName;
    }
}
