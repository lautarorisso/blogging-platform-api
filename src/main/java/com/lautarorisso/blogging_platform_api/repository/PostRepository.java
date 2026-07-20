package com.lautarorisso.blogging_platform_api.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.lautarorisso.blogging_platform_api.model.PostEntity;
import com.lautarorisso.blogging_platform_api.model.PostStatus;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    @EntityGraph(attributePaths = { "tags", "author" })
    Optional<PostEntity> findById(Long id);

    Page<PostEntity> findByTitleContainingIgnoreCase(String term, Pageable pageable);
    Page<PostEntity> findByStatus(PostStatus status, Pageable pageable);
    Page<PostEntity> findByTitleContainingIgnoreCaseAndStatus(String term, PostStatus status, Pageable pageable);
}
