package com.example.AppImpl.service.impl;

import com.example.AppImpl.dto.PostDto;
import com.example.AppImpl.enity.Post;
import com.example.AppImpl.enity.Post.PostStatus;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.exceptions.*;
import com.example.AppImpl.repository.PostRepository;
import com.example.AppImpl.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostServiceImpl {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // ── CREATE POST ─────────────────────────────
    public PostDto createPost(PostDto dto, Long userId) {
        log.info("Starting post creation for user with id: {} on platform: {}", userId, dto.getPlatform());
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("User not found in database for user id: {}", userId);
                        return new ResourceNotFoundException("User not found with id: " + userId);
                    });

            log.info("User found with name: {}, building post entity", user.getName());
            Post post = Post.builder()
                    .content(dto.getContent())
                    .imageUrl(dto.getImageUrl())
                    .platform(dto.getPlatform())
                    .status(PostStatus.ACTIVE)
                    .user(user)
                    .build();
            Post saved = postRepository.save(post);
            log.info("Post created successfully with id: {} for user id: {} on platform: {}", saved.getId(), userId, saved.getPlatform());
            return mapToDto(saved);
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception during post creation for user id: {}", userId);
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Database constraint violation during post creation for user id: {}, error: {}", userId, ex.getMessage());
            throw new DataPersistenceException(
                    "Failed to save post due to a data constraint.", ex);
        } catch (DataAccessException ex) {
            log.error("Database access error during post creation for user id: {}, error: {}", userId, ex.getMessage(), ex);
            throw new DataPersistenceException(
                    "Failed to save post due to a database error.", ex);
        }
    }

    // ── GET ALL POSTS ────────────────────────────
    @Transactional(readOnly = true)
    public List<PostDto> getAllPosts() {
        log.info("Fetching all active posts from database");
        try {
            List<Post> posts = postRepository.findAllActivePosts();
            log.info("Successfully fetched {} active posts from database", posts.size());
            return posts.stream().map(this::mapToDto).collect(Collectors.toList());
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching all posts, error: {}", ex.getMessage(), ex);
            throw new DataFetchException("Failed to fetch posts from database.", ex);
        }
    }

    // ── GET POST BY ID ───────────────────────────
    @Transactional(readOnly = true)
    public PostDto getPostById(Long id) {
        log.info("Fetching post with id: {}", id);
        try {
            Post post = postRepository.findById(id)
                    .orElseThrow(() -> {
                        log.error("Post not found in database for id: {}", id);
                        return new ResourceNotFoundException("Post not found with id: " + id);
                    });

            log.info("Post found successfully with id: {} for user: {}", id, post.getUser().getName());
            return mapToDto(post);
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching post with id: {}", id);
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching post with id: {}, error: {}", id, ex.getMessage(), ex);
            throw new DataFetchException("Failed to fetch post from database.", ex);
        }
    }

    // ── GET POSTS BY USER ────────────────────────
    @Transactional(readOnly = true)
    public List<PostDto> getPostsByUser(Long userId) {
        log.info("Fetching all posts for user with id: {}", userId);
        try {
            userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("User not found in database for user id: {}", userId);
                        return new ResourceNotFoundException("User not found with id: " + userId);
                    });
            List<Post> posts = postRepository.findAllByUserId(userId);
            log.info("Successfully fetched {} posts for user with id: {}", posts.size(), userId);
            return posts.stream().map(this::mapToDto).collect(Collectors.toList());
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching posts for user id: {}", userId);
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching posts for user id: {}, error: {}", userId, ex.getMessage(), ex);
            throw new DataFetchException("Failed to fetch user posts from database.", ex);
        }
    }

//    @Transactional(readOnly = true)
//    public List<PostDto> getPostsByPlatform(String platform) {
//        log.info("Fetching all posts for platform: {}", platform);
//        try {
//            List<Post> posts = postRepository.findAllByPlatform(platform);
//            log.info("Successfully fetched {} posts for platform: {}", posts.size(), platform);
//            return posts.stream().map(this::mapToDto).collect(Collectors.toList());
//
//        } catch (DataAccessException ex) {
//            log.error("Database access error while fetching posts for platform: {}, error: {}", platform, ex.getMessage(), ex);
//            throw new DataFetchException("Failed to fetch posts by platform.", ex);
//        }
//    }

    // ── DELETE POST ──────────────────────────────
    public void deletePost(Long id, Long userId) {
        log.info("Starting soft delete for post with id: {} requested by user id: {}", id, userId);
        try {
            Post post = postRepository.findById(id)
                    .orElseThrow(() -> {
                        log.error("Post not found in database for id: {} during delete request by user id: {}", id, userId);
                        return new ResourceNotFoundException("Post not found with id: " + id);
                    });

            if (!post.getUser().getId().equals(userId)) {
                log.warn("Unauthorized delete attempt for post id: {} by user id: {} who is not the owner", id, userId);
                throw new UnauthorizedActionException(
                        "You are not allowed to delete this post.");
            }
            post.setStatus(PostStatus.DELETED);
            postRepository.save(post);
            log.info("Post with id: {} soft deleted successfully by user id: {}", id, userId);
        } catch (ResourceNotFoundException | UnauthorizedActionException ex) {
            log.error("Exception during post delete for post id: {}, error: {}", id, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error during delete for post id: {}, error: {}", id, ex.getMessage(), ex);
            throw new DataPersistenceException("Failed to delete post from database.", ex);
        }
    }

    private PostDto mapToDto(Post post) {
        return PostDto.builder()
                .id(post.getId())
                .content(post.getContent())
                .imageUrl(post.getImageUrl())
                .platform(post.getPlatform())
                .status(post.getStatus())
                .userId(post.getUser().getId())
                .userName(post.getUser().getName())
                .userProfilePicture(post.getUser().getProfilePicture())
                .likeCount(postRepository.countLikesByPostId(post.getId()))
                .commentCount(postRepository.countCommentsByPostId(post.getId()))
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }
}