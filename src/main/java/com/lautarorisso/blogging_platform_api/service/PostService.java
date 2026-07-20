package com.lautarorisso.blogging_platform_api.service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lautarorisso.blogging_platform_api.dto.PageResponse;
import com.lautarorisso.blogging_platform_api.dto.PostRequest;
import com.lautarorisso.blogging_platform_api.dto.PostResponse;
import com.lautarorisso.blogging_platform_api.exception.ForbiddenException;
import com.lautarorisso.blogging_platform_api.exception.ResourceNotFoundException;
import com.lautarorisso.blogging_platform_api.exception.UserNotFoundException;
import com.lautarorisso.blogging_platform_api.mapper.PageMapper;
import com.lautarorisso.blogging_platform_api.mapper.PostMapper;
import com.lautarorisso.blogging_platform_api.model.PostEntity;
import com.lautarorisso.blogging_platform_api.model.PostStatus;
import com.lautarorisso.blogging_platform_api.model.TagEntity;
import com.lautarorisso.blogging_platform_api.model.UserEntity;
import com.lautarorisso.blogging_platform_api.repository.PostRepository;
import com.lautarorisso.blogging_platform_api.repository.TagRepository;
import com.lautarorisso.blogging_platform_api.repository.UserRepository;
import com.lautarorisso.blogging_platform_api.security.Role;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final PageMapper pageMapper;

    public PageResponse<PostResponse> getAllPosts(@NonNull Pageable pageable, String term, String username) {
        Page<PostEntity> postPage;
        boolean isAdmin = false;
        if (username != null) {
            UserEntity user = userRepository.findByUsername(username).orElse(null);
            if (user != null && user.getRole() == Role.ADMIN) {
                isAdmin = true;
            }
        }
        if (isAdmin) {
            if (term == null || term.isBlank()) {
                postPage = postRepository.findAll(pageable);
            } else {
                postPage = postRepository.findByTitleContainingIgnoreCase(term, pageable);
            }
        } else {
            if (term == null || term.isBlank()) {
                postPage = postRepository.findByStatus(PostStatus.PUBLISHED, pageable);
            } else {
                postPage = postRepository.findByTitleContainingIgnoreCaseAndStatus(term, PostStatus.PUBLISHED, pageable);
            }
        }
        return pageMapper.toPageResponse(postPage, PostMapper::toPostResponse);
    }

    @Cacheable(value = "posts", key = "#id")
    public PostEntity getPostById(@NonNull Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));
    }

    public PostEntity getPostByIdForUser(@NonNull Long id, String username) {
        PostEntity post = getPostById(id);
        if (post.getStatus() == PostStatus.PUBLISHED) {
            return post;
        }
        if (username == null) {
            throw new ForbiddenException("This post is not publicly available");
        }
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        if (post.getAuthor().getId().equals(user.getId()) || user.getRole() == Role.ADMIN) {
            return post;
        }
        throw new ForbiddenException("This post is not publicly available");
    }

    @Transactional
    @CacheEvict(value = "posts", allEntries = true)
    public PostEntity createPost(PostEntity post, String username) {
        log.info("Creating post with title: {}", post.getTitle());
        UserEntity author = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        post.setAuthor(author);
        if (post.getTags() != null && !post.getTags().isEmpty()) {
            Set<TagEntity> resolvedTags = post.getTags().stream()
                    .map(tag -> tagRepository.findByName(tag.getName())
                            .orElseGet(() -> tagRepository.save(tag)))
                    .collect(Collectors.toSet());
            post.setTags(resolvedTags);
        }
        return postRepository.save(post);
    }

    @Transactional
    @CacheEvict(value = "posts", allEntries = true)
    public PostEntity updatePost(@NonNull Long id, PostRequest request, String username) {
        log.info("Updating post with id: {}", id);
        PostEntity post = getPostById(id);
        UserEntity currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        if (!post.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You are not allowed to update this post");
        }
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setCategory(request.getCategory());
        if (request.getStatus() != null) {
            post.setStatus(request.getStatus());
        }
        if (request.getTags() != null) {
            Set<TagEntity> tags = request.getTags().stream()
                    .map(name -> tagRepository.findByName(name)
                            .orElseGet(() -> {
                                TagEntity t = new TagEntity();
                                t.setName(name);
                                return tagRepository.save(t);
                            }))
                    .collect(Collectors.toSet());
            post.setTags(tags);
        }
        return postRepository.save(post);
    }

    @Transactional
    @CacheEvict(value = "posts", allEntries = true)
    public void deletePost(@NonNull Long id, String username) {
        log.info("Deleting post with id: {}", id);
        PostEntity post = getPostById(id);
        UserEntity currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        if (!post.getAuthor().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You are not allowed to delete this post");
        }
        postRepository.deleteById(id);
    }

}
