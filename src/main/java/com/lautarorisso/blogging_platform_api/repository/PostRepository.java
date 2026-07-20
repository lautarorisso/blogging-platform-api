package com.lautarorisso.blogging_platform_api.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.lautarorisso.blogging_platform_api.model.PostEntity;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    Page<PostEntity> findByTitleContainingIgnoreCase(String term, Pageable pageable);
}
