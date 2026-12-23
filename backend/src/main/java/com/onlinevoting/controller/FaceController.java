package com.onlinevoting.controller;

import com.onlinevoting.config.SessionKeys;
import com.onlinevoting.entity.FaceData;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.FaceDataRepository;
import com.onlinevoting.repository.VoterRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Handles voter face image capture and storage.
 *
 * Matches legacy JSP behavior (saveFace.jsp): stores the captured image bytes
 * in face_data and sets voters.is_verified = 1. Does NOT perform external AI
 * facial recognition or biometric matching.
 */
@Controller
@RequestMapping("/face")
public class FaceController {

    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024; // 5 MB

    private final FaceDataRepository faceDataRepository;
    private final VoterRepository voterRepository;

    public FaceController(FaceDataRepository faceDataRepository, VoterRepository voterRepository) {
        this.faceDataRepository = faceDataRepository;
        this.voterRepository = voterRepository;
    }

    @GetMapping
    public String showFaceVerification(HttpSession session, Model model) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return "redirect:/login";
        }

        boolean hasFaceData = faceDataRepository.findByVoterId(voterId).isPresent();
        String voterName = (String) session.getAttribute(SessionKeys.VOTER_NAME);
        boolean isVerified = false;

        Optional<Voter> voterOpt = voterRepository.findById(voterId);
        if (voterOpt.isPresent()) {
            Voter voter = voterOpt.get();
            if (voterName == null || voterName.isBlank()) {
                voterName = voter.getFullName();
            }
            isVerified = Integer.valueOf(1).equals(voter.getIsVerified());
        }

        model.addAttribute("hasFaceData", hasFaceData);
        model.addAttribute("isVerified", isVerified);
        model.addAttribute("voterName", voterName != null ? voterName : "Voter");
        return "face/faceVerification";
    }

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    @Transactional
    public ResponseEntity<Map<String, Object>> saveFaceJson(@RequestBody(required = false) Map<String, Object> body,
                                                            HttpSession session) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            return jsonError(HttpStatus.UNAUTHORIZED, "Session expired. Please log in again.");
        }

        String rawImage = body != null && body.get("image") != null ? String.valueOf(body.get("image")) : null;
        return processBase64AndSave(voterId, rawImage);
    }

    @PostMapping(value = "/save")
    @Transactional
    public Object saveFaceForm(@RequestParam(value = "image", required = false) String imageParam,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        boolean expectsJson = isAjaxRequest(request);
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        if (voterId == null) {
            if (expectsJson) {
                return jsonError(HttpStatus.UNAUTHORIZED, "Session expired. Please log in again.");
            }
            return "redirect:/login";
        }

        byte[] imageBytes;
        try {
            if (file != null && !file.isEmpty()) {
                String contentType = file.getContentType();
                if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                    return handleSaveError(expectsJson, redirectAttributes, "Please upload a valid image file.");
                }
                if (file.getSize() > MAX_IMAGE_BYTES) {
                    return handleSaveError(expectsJson, redirectAttributes, "Image file is too large (max 5 MB).");
                }
                imageBytes = file.getBytes();
            } else {
                imageBytes = decodeBase64Image(imageParam);
            }
        } catch (IllegalArgumentException e) {
            return handleSaveError(expectsJson, redirectAttributes, e.getMessage());
        } catch (IOException e) {
            return handleSaveError(expectsJson, redirectAttributes, "Could not read uploaded image file.");
        }

        ResponseEntity<Map<String, Object>> result = persistFaceData(voterId, imageBytes);
        if (expectsJson) {
            return result;
        }
        if (result.getStatusCode().is2xxSuccessful()) {
            return "redirect:/voter/dashboard?faceSaved=true";
        }
        Object msg = result.getBody() != null ? result.getBody().get("message") : "Could not save face data.";
        redirectAttributes.addFlashAttribute("error", msg);
        return "redirect:/face";
    }

    @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getStatus(HttpSession session) {
        Integer voterId = (Integer) session.getAttribute(SessionKeys.VOTER_ID);
        Map<String, Object> response = new HashMap<>();
        if (voterId == null) {
            response.put("verified", false);
            response.put("hasFaceData", false);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        boolean hasFaceData = faceDataRepository.findByVoterId(voterId).isPresent();
        boolean verified = voterRepository.findById(voterId)
                .map(v -> Integer.valueOf(1).equals(v.getIsVerified()))
                .orElse(false);

        response.put("verified", verified);
        response.put("hasFaceData", hasFaceData);
        return ResponseEntity.ok(response);
    }

    private ResponseEntity<Map<String, Object>> processBase64AndSave(Integer voterId, String rawImage) {
        try {
            byte[] imageBytes = decodeBase64Image(rawImage);
            return persistFaceData(voterId, imageBytes);
        } catch (IllegalArgumentException e) {
            return jsonError(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private ResponseEntity<Map<String, Object>> persistFaceData(Integer voterId, byte[] imageBytes) {
        Optional<Voter> voterOpt = voterRepository.findById(voterId);
        if (voterOpt.isEmpty()) {
            return jsonError(HttpStatus.NOT_FOUND, "Voter account not found.");
        }

        FaceData faceData = faceDataRepository.findByVoterId(voterId)
                .orElseGet(FaceData::new);
        faceData.setVoterId(voterId);
        faceData.setFaceImage(imageBytes);
        faceDataRepository.save(faceData);

        Voter voter = voterOpt.get();
        voter.setIsVerified(1);
        voterRepository.save(voter);

        Map<String, Object> ok = new HashMap<>();
        ok.put("status", "ok");
        ok.put("message", "Face image saved and account marked as verified.");
        return ResponseEntity.ok(ok);
    }

    private byte[] decodeBase64Image(String rawData) {
        if (rawData == null || rawData.isBlank()) {
            throw new IllegalArgumentException("No face image data provided.");
        }

        String trimmed = rawData.trim();
        String base64Payload = trimmed;
        int commaIdx = trimmed.indexOf(',');
        if (commaIdx >= 0) {
            String prefix = trimmed.substring(0, commaIdx).toLowerCase();
            if (prefix.startsWith("data:") && !prefix.startsWith("data:image/")) {
                throw new IllegalArgumentException("Invalid image data URL.");
            }
            base64Payload = trimmed.substring(commaIdx + 1);
        }

        base64Payload = base64Payload.replaceAll("\\s+", "");
        if (base64Payload.isEmpty()) {
            throw new IllegalArgumentException("Image data is empty.");
        }

        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(base64Payload);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid Base64 image data.");
        }

        if (decoded.length == 0) {
            throw new IllegalArgumentException("Decoded image data is empty.");
        }
        if (decoded.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image is too large (max 5 MB).");
        }
        return decoded;
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE);
    }

    private Object handleSaveError(boolean expectsJson,
                                   RedirectAttributes redirectAttributes,
                                   String message) {
        if (expectsJson) {
            return jsonError(HttpStatus.BAD_REQUEST, message);
        }
        redirectAttributes.addFlashAttribute("error", message);
        return "redirect:/face";
    }

    private ResponseEntity<Map<String, Object>> jsonError(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", "error");
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
