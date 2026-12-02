package com.campus.kb.repository;

import com.campus.kb.domain.entity.Knowledge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface KnowledgeRepository extends JpaRepository<Knowledge, Long> {

    List<Knowledge> findByCategory(String category);

    long countByCategory(String category);

    List<Knowledge> findByTitleIn(Collection<String> titles);
}
