package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.TemplateQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TemplateQuestionRepository
        extends JpaRepository<TemplateQuestion, Long> {

    List<TemplateQuestion> findByTemplateIdOrderByDisplayOrderAsc(Long templateId);
}