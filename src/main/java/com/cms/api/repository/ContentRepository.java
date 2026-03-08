package com.cms.api.repository;

import com.cms.api.entity.Content;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContentRepository extends JpaRepository<Content, Long> {

    Page<Content> findAll(Pageable pageable);

    @Query("SELECT c FROM Content c WHERE " +
           "(:keyword IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Content> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Content> findByCreatedBy(String createdBy, Pageable pageable);
}
