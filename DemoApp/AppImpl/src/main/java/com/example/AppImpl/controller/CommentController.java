package com.example.AppImpl.controller;

import com.example.AppImpl.dto.CommentDto;
import com.example.AppImpl.dto.CustomResponse;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.service.impl.CommentServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/comments")
@Tag(name = "Comment API", description = "Add, view and delete comments on posts")
@RequiredArgsConstructor
@Slf4j
public class CommentController {

    private final CommentServiceImpl commentService;

    // ── ADD COMMENT ──────────────────────────────
    @Operation(summary = "Add a comment to a post", description = "Adds a new comment on a specific post by the logged in user. Requires authentication.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Comment added successfully", content = @Content(schema = @Schema(implementation = CommentDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error in request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @PostMapping
    public ResponseEntity<CustomResponse<CommentDto>> addComment(
            @Valid @RequestBody CommentDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        log.info("Received request to add comment on post id: {} by user id: {}", dto.getPostId(), userId);
        CommentDto saved = commentService.addComment(dto, userId);
        return new ResponseEntity<>(
                new CustomResponse<>(true, "Comment added successfully", saved),
                HttpStatus.CREATED);
    }

    // ── GET COMMENTS BY POST ─────────────────────
    @Operation(
            summary = "Get all comments for a post",
            description = "Fetches all comments on a specific post sorted by newest first"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comments fetched successfully",
                    content = @Content(schema = @Schema(implementation = CommentDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @GetMapping("/post/{postId}")
    public ResponseEntity<CustomResponse<List<CommentDto>>> getCommentsByPost(
            @Parameter(description = "Post ID to fetch comments for", required = true)
            @PathVariable Long postId) {

        log.info("Received request to fetch all comments for post id: {}", postId);
        List<CommentDto> comments = commentService.getCommentsByPost(postId);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Comments fetched successfully. Total: " + comments.size(), comments));
    }

    // ── DELETE COMMENT ───────────────────────────
    @Operation(
            summary = "Delete own comment",
            description = "Deletes a comment by its ID. Only the owner of the comment can delete it."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Comment deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "403", description = "Forbidden — you can only delete your own comments"),
            @ApiResponse(responseCode = "404", description = "Comment not found with given ID")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deleteComment(
            @Parameter(description = "Comment ID to delete", required = true)
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        log.info("Received request to delete comment with id: {} by user id: {}", id, userId);
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Comment deleted successfully"));
    }

    // ── HELPER ───────────────────────────────────
    private Long getUserId(UserDetails userDetails) {
        User user = (User) userDetails;
        return user.getId();
    }
}