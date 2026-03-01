package com.example.AppImpl.controller;

import com.example.AppImpl.dto.CustomResponse;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.service.impl.LikeServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/likes")
@Tag(name = "Like API", description = "Like and unlike posts")
@RequiredArgsConstructor
@Slf4j
public class LikeController {

    private final LikeServiceImpl likeService;

    // ── LIKE / UNLIKE ────────────────────────────
    @Operation(summary = "Like or unlike a post", description = "Toggles the like on a post. Call once to like, call again to unlike. Requires authentication.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Like toggled successfully", content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @PostMapping("/toggle/{postId}")
    public ResponseEntity<CustomResponse<String>> toggleLike(
            @Parameter(description = "Post ID to like or unlike", required = true)
            @PathVariable Long postId,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        log.info("Received request to toggle like for post id: {} by user id: {}", postId, userId);
        String result = likeService.toggleLike(postId, userId);
        return ResponseEntity.ok(new CustomResponse<>(true, result));
    }


    @Operation(summary = "Get total like count for a post", description = "Returns the total number of likes on a specific post")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Like count fetched successfully", content = @Content(schema = @Schema(implementation = Integer.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized — token missing or invalid"),
            @ApiResponse(responseCode = "404", description = "Post not found with given ID")
    })
    @GetMapping("/count/{postId}")
    public ResponseEntity<CustomResponse<Integer>> getLikeCount(
            @Parameter(description = "Post ID to get like count for", required = true)
            @PathVariable Long postId) {

        log.info("Received request to fetch like count for post id: {}", postId);
        int count = likeService.getLikeCount(postId);
        return ResponseEntity.ok(
                new CustomResponse<>(true, "Like count fetched successfully for post id: " + postId, count));
    }

    // ── HELPER ───────────────────────────────────
    private Long getUserId(UserDetails userDetails) {
        User user = (User) userDetails;
        return user.getId();
    }
}