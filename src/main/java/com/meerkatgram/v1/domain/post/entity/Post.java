package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Post {
    // private인데 접근하려면? @Getter
    private Long id;
    private Long userId;
    private String content;
    private String image;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
