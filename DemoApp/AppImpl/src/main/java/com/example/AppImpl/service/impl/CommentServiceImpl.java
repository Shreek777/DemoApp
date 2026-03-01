package com.example.AppImpl.service.impl;

import com.example.AppImpl.dto.CommentDto;
import com.example.AppImpl.enity.Comment;
import com.example.AppImpl.enity.Post;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.exceptions.*;
import com.example.AppImpl.repository.CommentRepository;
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
public class CommentServiceImpl {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // ── ADD COMMENT ──────────────────────────────
    public CommentDto addComment(CommentDto dto, Long userId) {
        log.info("Starting add comment for post id: {} by user id: {}", dto.getPostId(), userId);
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("User not found in database for user id: {} while adding comment", userId);
                        return new ResourceNotFoundException("User not found with id: " + userId);
                    });

            log.info("User found with name: {}, looking up post with id: {}", user.getName(), dto.getPostId());

            Post post = postRepository.findById(dto.getPostId())
                    .orElseThrow(() -> {
                        log.error("Post not found in database for post id: {} while adding comment by user id: {}", dto.getPostId(), userId);
                        return new ResourceNotFoundException("Post not found with id: " + dto.getPostId());
                    });

            log.info("Post found, building comment entity for post id: {}", post.getId());
            Comment comment = Comment.builder()
                    .content(dto.getContent())
                    .post(post)
                    .user(user)
                    .build();

            Comment saved = commentRepository.save(comment);
            log.info("Comment added successfully with id: {} on post id: {} by user id: {}", saved.getId(), post.getId(), userId);
            return mapToDto(saved);
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while adding comment on post id: {} by user id: {}, message: {}", dto.getPostId(), userId, ex.getMessage());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Database constraint violation while adding comment on post id: {}, error: {}", dto.getPostId(), ex.getMessage());
            throw new DataPersistenceException(
                    "Failed to save comment due to a data constraint.", ex);
        } catch (DataAccessException ex) {
            log.error("Database access error while adding comment on post id: {}, error: {}", dto.getPostId(), ex.getMessage(), ex);
            throw new DataPersistenceException(
                    "Failed to save comment due to a database error.", ex);
        }
    }

    /**
     *
     * @param postId
     * @return List<CommentDto>
     */
    // ── GET COMMENTS BY POST ─────────────────────
    @Transactional(readOnly = true)
    public List<CommentDto> getCommentsByPost(Long postId) {
        log.info("Fetching all comments for post with id: {}", postId);

        try {
            postRepository.findById(postId)
                    .orElseThrow(() -> {
                        log.error("Post not found in database for post id: {} while fetching comments", postId);
                        return new ResourceNotFoundException("Post not found with id: " + postId);
                    });

            List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
            log.info("Successfully fetched {} comments for post with id: {}", comments.size(), postId);
            return comments.stream().map(this::mapToDto).collect(Collectors.toList());
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception while fetching comments for post id: {}, message: {}", postId, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while fetching comments for post id: {}, error: {}", postId, ex.getMessage(), ex);
            throw new DataFetchException("Failed to fetch comments from database.", ex);
        }
    }

    /**
     *
     * @param commentId
     * @param userId
     */
    // ── DELETE COMMENT ───────────────────────────
    public void deleteComment(Long commentId, Long userId) {
        log.info("Starting delete for comment with id: {} requested by user id: {}", commentId, userId);
        try {
            Comment comment = commentRepository.findById(commentId)
                    .orElseThrow(() -> {
                        log.error("Comment not found in database for comment id: {} during delete by user id: {}", commentId, userId);
                        return new ResourceNotFoundException("Comment not found with id: " + commentId);
                    });
            log.info("Comment found, verifying ownership for comment id: {} by user id: {}", commentId, userId);
            if (!comment.getUser().getId().equals(userId)) {
                log.warn("Unauthorized delete attempt for comment id: {} by user id: {} who is not the owner", commentId, userId);
                throw new UnauthorizedActionException(
                        "You are not allowed to delete this comment.");
            }
            commentRepository.delete(comment);
            log.info("Comment with id: {} deleted successfully by user id: {}", commentId, userId);
        } catch (ResourceNotFoundException | UnauthorizedActionException ex) {
            log.error("Exception during comment delete for comment id: {}, error: {}", commentId, ex.getMessage());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error while deleting comment id: {}, error: {}", commentId, ex.getMessage(), ex);
            throw new DataPersistenceException("Failed to delete comment from database.", ex);
        }
    }


    private CommentDto mapToDto(Comment comment) {
        return CommentDto.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .postId(comment.getPost().getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getName())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}