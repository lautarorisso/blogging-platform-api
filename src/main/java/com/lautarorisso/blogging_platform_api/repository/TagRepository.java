package com.lautarorisso.blogging_platform_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lautarorisso.blogging_platform_api.model.TagEntity;

public interface TagRepository extends JpaRepository<TagEntity, Long> {
    Optional<TagEntity> findByName(String name);
}
