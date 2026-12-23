package com.onlinevoting.controller;

import com.onlinevoting.config.SessionKeys;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.VoterRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Controller
public class RegistrationController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final VoterRepository voterRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path voterPhotosDir;

    public RegistrationController(
            VoterRepository voterRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.voterRepository = voterRepository;
        this.passwordEncoder = passwordEncoder;
        this.voterPhotosDir = Paths.get(uploadDir, "voterPhotos").toAbsolutePath().normalize();
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String registerVoter(
            @RequestParam(name = "registrationId", required = false) String registrationId,
            @RequestParam(name = "aadhaarNumber", required = false) String aadhaarNumber,
            @RequestParam(name = "fullName", required = false) String fullName,
            @RequestParam(name = "gender", required = false) String gender,
            @RequestParam(name = "dob", required = false) String dob,
            @RequestParam(name = "mobile", required = false) String mobile,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "address", required = false) String address,
            @RequestParam(name = "constituency", required = false) String constituency,
            @RequestParam(name = "password", required = false) String password,
            @RequestParam(name = "confirmPassword", required = false) String confirmPassword,
            @RequestParam(name = "photo", required = false) MultipartFile photo,
            Model model) {

        String cleanRegId = trimToNull(registrationId);
        String cleanAadhaar = trimToNull(aadhaarNumber);
        String cleanName = trimToNull(fullName);
        String cleanGender = trimToNull(gender);
        String cleanDob = trimToNull(dob);
        String cleanMobile = trimToNull(mobile);
        String cleanEmail = trimToNull(email);
        String cleanAddress = trimToNull(address);
        String cleanConstituency = trimToNull(constituency);

        List<String> errors = new ArrayList<>();

        if (cleanRegId == null) {
            errors.add("Government Registration ID is required.");
        }
        if (cleanAadhaar == null) {
            errors.add("Aadhaar Number is required.");
        } else if (!cleanAadhaar.matches("\\d{12}")) {
            errors.add("Aadhaar Number must be 12 digits.");
        }
        if (cleanName == null) {
            errors.add("Full Name is required.");
        }
        if (cleanGender == null) {
            errors.add("Gender is required.");
        }

        LocalDate parsedDob = null;
        if (cleanDob == null) {
            errors.add("Date of Birth is required.");
        } else {
            try {
                parsedDob = LocalDate.parse(cleanDob);
            } catch (DateTimeParseException ex) {
                errors.add("Please enter a valid Date of Birth.");
            }
        }

        if (cleanMobile == null) {
            errors.add("Mobile Number is required.");
        } else if (!cleanMobile.matches("\\d{10}")) {
            errors.add("Mobile Number must be 10 digits.");
        }

        if (password == null || password.isBlank()) {
            errors.add("Password is required.");
        } else if (confirmPassword != null && !confirmPassword.isEmpty() && !password.equals(confirmPassword)) {
            errors.add("Passwords do not match.");
        }

        if (cleanRegId != null && voterRepository.existsByRegistrationId(cleanRegId)) {
            errors.add("A voter with this Registration ID is already registered.");
        }
        if (cleanAadhaar != null && voterRepository.existsByAadhaarNumber(cleanAadhaar)) {
            errors.add("A voter with this Aadhaar Number is already registered.");
        }
        if (cleanEmail != null && voterRepository.existsByEmail(cleanEmail)) {
            errors.add("A voter with this email address is already registered.");
        }

        String savedPhotoFilename = null;
        if (errors.isEmpty() && photo != null && !photo.isEmpty()) {
            try {
                savedPhotoFilename = saveVoterPhoto(photo);
            } catch (IllegalArgumentException ex) {
                errors.add(ex.getMessage());
            } catch (IOException ex) {
                errors.add("Failed to upload voter photograph. Please try again.");
            }
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("registrationId", cleanRegId);
            model.addAttribute("aadhaarNumber", cleanAadhaar);
            model.addAttribute("fullName", cleanName);
            model.addAttribute("gender", cleanGender);
            model.addAttribute("dob", cleanDob);
            model.addAttribute("mobile", cleanMobile);
            model.addAttribute("email", cleanEmail);
            model.addAttribute("address", cleanAddress);
            model.addAttribute("constituency", cleanConstituency);
            return "register";
        }

        Voter voter = new Voter();
        voter.setRegistrationId(cleanRegId);
        voter.setAadhaarNumber(cleanAadhaar);
        voter.setFullName(cleanName);
        voter.setGender(cleanGender);
        voter.setDob(parsedDob);
        voter.setMobile(cleanMobile);
        voter.setEmail(cleanEmail);
        voter.setAddress(cleanAddress);
        voter.setConstituency(cleanConstituency);
        voter.setPhoto(savedPhotoFilename);
        voter.setPassword(passwordEncoder.encode(password));
        voter.setIsVerified(0);
        voter.setHasVoted(0);

        voterRepository.save(voter);

        return "redirect:/login?registered=true";
    }

    @GetMapping("/voter/profile")
    public String viewProfile(HttpSession session, Model model) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        Optional<Voter> voterOpt = voterRepository.findById(voterId);
        if (voterOpt.isEmpty()) {
            return "redirect:/login";
        }

        Voter voter = voterOpt.get();
        model.addAttribute("voter", voter);
        model.addAttribute("photoUrl", resolvePhotoUrl(voter.getPhoto()));
        return "voter/profile";
    }

    private String saveVoterPhoto(MultipartFile photo) throws IOException {
        String originalFilename = photo.getOriginalFilename();
        String extension = "";
        if (originalFilename != null) {
            String baseName = Paths.get(originalFilename).getFileName().toString();
            int dotIndex = baseName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = baseName.substring(dotIndex).toLowerCase(Locale.ROOT);
            }
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Invalid photograph file type. Allowed formats: JPG, JPEG, PNG, GIF, WEBP.");
        }

        Files.createDirectories(voterPhotosDir);
        String uniqueFilename = UUID.randomUUID() + extension;
        Path target = voterPhotosDir.resolve(uniqueFilename).normalize();
        if (!target.startsWith(voterPhotosDir)) {
            throw new IllegalArgumentException("Invalid file path.");
        }

        Files.copy(photo.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return uniqueFilename;
    }

    private String resolvePhotoUrl(String photoFilename) {
        if (photoFilename == null || photoFilename.isBlank()) {
            return null;
        }
        String safeName = Paths.get(photoFilename).getFileName().toString();
        Path uploadedFile = voterPhotosDir.resolve(safeName).normalize();
        if (uploadedFile.startsWith(voterPhotosDir) && Files.exists(uploadedFile)) {
            return "/uploads/voterPhotos/" + safeName;
        }
        return "/voterPhotos/" + safeName;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
