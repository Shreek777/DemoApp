package com.example.AppImpl.controller;

import com.example.AppImpl.dto.CustomResponse;
import com.example.AppImpl.dto.PostDto;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.service.impl.PostServiceImpl;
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
@RequestMapping("/api/v1/posts")
@Tag(name = "Post API", description = "Create, view, delete posts across platforms")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final PostServiceImpl postService;

    @Operation(summary = "Create a post", description = "Creates a new post for the logged in user. Platform can be TWITTER, FACEBOOK, INSTAGRAM or ALL")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Post created successfully", content = @Content(schema = @Schema(implementation = PostDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error in request body"),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping
    public ResponseEntity<CustomResponse<PostDto>> createPost(
            @Valid @RequestBody PostDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        log.info("Received request to create post for user id: {} on platform: {}", userId, dto.getPlatform());
        PostDto saved = postService.createPost(dto, userId);
        return new ResponseEntity<>(
                new CustomResponse<>(true, "Post created successfully on " + saved.getPlatform(), saved),
                HttpStatus.CREATED);
    }


    @Operation(summary = "Get all posts", description = "Fetches all active posts sorted by newest first")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Posts fetched successfully", content = @Content(schema = @Schema(implementation = PostDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid")
    })
    @GetMapping
    public ResponseEntity<CustomResponse<List<PostDto>>> getAllPosts() {
        log.info("Received request to fetch all posts");
        List<PostDto> posts = postService.getAllPosts();
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Posts fetched successfully. Total: " + posts.size(), posts));
    }


    @Operation(summary = "Get post by ID", description = "Fetches a single post by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Post fetched successfully", content = @Content(schema = @Schema(implementation = PostDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CustomResponse<PostDto>> getPostById(
            @Parameter(description = "Post ID", required = true)
            @PathVariable Long id) {

        log.info("Received request to fetch post with id: {}", id);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Post fetched successfully", postService.getPostById(id)));
    }


    @Operation(summary = "Get all posts by user", description = "Fetches all active posts created by a specific user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User posts fetched successfully", content = @Content(schema = @Schema(implementation = PostDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "User not found with given ID")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<CustomResponse<List<PostDto>>> getPostsByUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId) {

        log.info("Received request to fetch all posts for user id: {}", userId);
        List<PostDto> posts = postService.getPostsByUser(userId);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Posts fetched successfully for user id: " + userId, posts));
    }


    @Operation(summary = "Delete own post", description = "Soft deletes a post. Only the owner of the post can delete it.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Post deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "403", description = "Forbidden — you can only delete your own posts"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CustomResponse<Void>> deletePost(
            @Parameter(description = "Post ID to delete", required = true)
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        log.info("Received request to delete post with id: {} by user id: {}", id, userId);
        postService.deletePost(id, userId);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Post deleted successfully"));
    }

    // ── HELPER ───────────────────────────────────
    private Long getUserId(UserDetails userDetails) {
        User user = (User) userDetails;
        return user.getId();
    }
}