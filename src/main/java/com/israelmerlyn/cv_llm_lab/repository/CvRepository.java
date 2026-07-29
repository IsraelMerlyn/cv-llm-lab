package com.israelmerlyn.cv_llm_lab.repository;

import com.israelmerlyn.cv_llm_lab.entity.CvEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CvRepository extends JpaRepository<CvEntity, Long> {
}
