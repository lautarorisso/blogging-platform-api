package com.lautarorisso.blogging_platform_api.mapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lautarorisso.blogging_platform_api.dto.PostRequest;
import com.lautarorisso.blogging_platform_api.dto.PostResponse;
import com.lautarorisso.blogging_platform_api.dto.UserResponse;
import com.lautarorisso.blogging_platform_api.model.PostEntity;
import com.lautarorisso.blogging_platform_api.model.PostStatus;
import com.lautarorisso.blogging_platform_api.model.TagEntity;

public class PostMapper {

    public static PostEntity toEntity(PostRequest request) {
        PostEntity post = new PostEntity();
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        if (request.getStatus() != null) {
            post.setStatus(request.getStatus());
        }
        if (request.getTags() != null) {
            Set<TagEntity> tags = request.getTags().stream()
                    .map(name -> {
                        TagEntity t = new TagEntity();
                        t.setName(name);
                        return t;
                    })
                    .collect(Collectors.toSet());
            post.setTags(tags);
        } else {
            post.setTags(new HashSet<>());
        }
        return post;
    }

    public static PostResponse toPostResponse(PostEntity post) {
        Set<String> tagNames = post.getTags() != null
                ? post.getTags().stream().map(TagEntity::getName).collect(Collectors.toSet())
                : new HashSet<>();
        UserResponse authorResponse = null;
        if (post.getAuthor() != null) {
            authorResponse = new UserResponse(post.getAuthor().getId(), post.getAuthor().getUsername());
        }
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .category(post.getCategory())
                .tags(tagNames)
                .status(post.getStatus())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .author(authorResponse)
                .build();
    }
}
