package com.example.AppImpl.service.impl;

import com.example.AppImpl.enity.Like;
import com.example.AppImpl.enity.Post;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.exceptions.*;
import com.example.AppImpl.repository.LikeRepository;
import com.example.AppImpl.repository.PostRepository;
import com.example.AppImpl.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LikeServiceImpl {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;


    public String toggleLike(Long postId, Long userId) {
        log.info("Starting like toggle for post id: {} by user id: {}", postId, userId);
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("User not found in database for user id: {} during like toggle", userId);
                        return new ResourceNotFoundException("User not found with id: " + userId);
                    });
            log.info("User found with name: {}, looking up post with id: {}", user.getName(), postId);
            Post post = postRepository.findById(postId)
                    .orElseThrow(() -> {
                        log.error("Post not found in database for post id: {} during like toggle by user id: {}", postId, userId);
                        return new ResourceNotFoundException("Post not found with id: " + postId);
                    });
            log.info("Post found, checking existing like for post id: {} by user id: {}", postId, userId);
            Optional<Like> existing = likeRepository.findByUserIdAndPostId(userId, postId);
            if (existing.isPresent()) {
                likeRepository.delete(existing.get());
                log.info("Like removed successfully for post id: {} by user id: {}", postId, userId);
                return "Post unliked successfully";
            } else {
                likeRepository.save(Like.builder().user(user).post(post).build());
                log.info("Like added successfully for post id: {} by user id: {}", postId, userId);
                return "Post liked successfully";
            }
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception during like toggle for post id: {} by user id: {}, message: {}", postId, userId, ex.getMessage());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Database constraint violation during like toggle for post id: {} by user id: {}, error: {}", postId, userId, ex.getMessage());
            throw new DataPersistenceException(
                    "Failed to process like due to a data constraint.", ex);
        } catch (DataAccessException ex) {
            log.error("Database access error during like toggle for post id: {} by user id: {}, error: {}", postId, userId, ex.getMessage(), ex);
            throw new DataPersistenceException(
                    "Failed to process like due to a database error.", ex);
        }
    }

    // ── GET LIKE COUNT ───────────────────────────
    @Transactional(readOnly = true)
    public int getLikeCount(Long postId) {
        log.info("Fetching like count for post with id: {}", postId);
        try {
            postRepository.findById(postId)
                    .orElseThrow(() -> {
                        log.error("Post not found in database for post id: {} while fetching like count", postId);
                        return new ResourceNotFoundException("Post not found with id: " + postId);
                    });

            int count = likeRepository.findByPostId(postId).size();
            log.info("Like count fetched successfully for post id: {}, total likes: {}", postId, count);
            return count;
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching like count for post id: {}, message: {}", postId, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching like count for post id: {}, error: {}", postId, ex.getMessage(), ex);
            throw new DataFetchException("Failed to fetch like count from database.", ex);
        }
    }
}