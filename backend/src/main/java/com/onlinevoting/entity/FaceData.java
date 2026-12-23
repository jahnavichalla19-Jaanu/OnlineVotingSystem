package com.onlinevoting.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "face_data")
public class FaceData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "face_id")
    private Integer faceId;

    @Column(name = "voter_id", nullable = false)
    private Integer voterId;

    @Lob
    @Column(name = "face_image", columnDefinition = "LONGBLOB")
    private byte[] faceImage;

    public FaceData() {}

    public FaceData(Integer voterId, byte[] faceImage) {
        this.voterId = voterId;
        this.faceImage = faceImage;
    }

    public Integer getFaceId() { return faceId; }
    public void setFaceId(Integer faceId) { this.faceId = faceId; }

    public Integer getVoterId() { return voterId; }
    public void setVoterId(Integer voterId) { this.voterId = voterId; }

    public byte[] getFaceImage() { return faceImage; }
    public void setFaceImage(byte[] faceImage) { this.faceImage = faceImage; }
}
