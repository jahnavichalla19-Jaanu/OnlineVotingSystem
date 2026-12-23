package com.onlinevoting.repository;

import com.onlinevoting.entity.FaceData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FaceDataRepository extends JpaRepository<FaceData, Integer> {
    Optional<FaceData> findByVoterId(Integer voterId);
}
