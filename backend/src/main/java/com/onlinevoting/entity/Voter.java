package com.onlinevoting.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "voters")
public class Voter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "voter_id")
    private Integer voterId;

    @Column(name = "registration_id", nullable = false, unique = true, length = 100)
    private String registrationId;

    @Column(name = "aadhaar_number", nullable = false, unique = true, length = 20)
    private String aadhaarNumber;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "mobile", length = 20)
    private String mobile;

    @Column(name = "email", unique = true, length = 150)
    private String email;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "constituency", length = 150)
    private String constituency;

    @Column(name = "photo", length = 255)
    private String photo;

    @Column(name = "face_encoding", columnDefinition = "LONGTEXT")
    private String faceEncoding;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "is_verified")
    private Integer isVerified = 0;

    @Column(name = "has_voted")
    private Integer hasVoted = 0;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Voter() {}

    public Integer getVoterId() { return voterId; }
    public void setVoterId(Integer voterId) { this.voterId = voterId; }

    public String getRegistrationId() { return registrationId; }
    public void setRegistrationId(String registrationId) { this.registrationId = registrationId; }

    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String aadhaarNumber) { this.aadhaarNumber = aadhaarNumber; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getConstituency() { return constituency; }
    public void setConstituency(String constituency) { this.constituency = constituency; }

    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }

    public String getFaceEncoding() { return faceEncoding; }
    public void setFaceEncoding(String faceEncoding) { this.faceEncoding = faceEncoding; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getIsVerified() { return isVerified; }
    public void setIsVerified(Integer isVerified) { this.isVerified = isVerified; }

    public Integer getHasVoted() { return hasVoted; }
    public void setHasVoted(Integer hasVoted) { this.hasVoted = hasVoted; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
