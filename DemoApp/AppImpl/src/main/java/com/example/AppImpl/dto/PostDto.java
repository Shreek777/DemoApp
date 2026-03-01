package com.example.AppImpl.dto;
import com.example.AppImpl.enity.Post.Platform;
import com.example.AppImpl.enity.Post.PostStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostDto implements Serializable {
    private Long id;

    @NotBlank(message = "Content is required")
    private String content;

    private String imageUrl;

    @NotNull(message = "Platform is required")
    private Platform platform;  // TWITTER, FACEBOOK, INSTAGRAM, ALL

    private PostStatus status;
    private Long userId;
    private String userName;
    private String userProfilePicture;
    private int likeCount;
    private int commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}