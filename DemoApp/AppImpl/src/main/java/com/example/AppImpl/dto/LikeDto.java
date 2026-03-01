package com.example.AppImpl.dto;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LikeDto implements Serializable {
    private Long id;
    private Long postId;
    private Long userId;
    private String userName;
    private LocalDateTime createdAt;
}