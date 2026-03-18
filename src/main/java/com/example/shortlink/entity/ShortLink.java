package com.example.shortlink.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ShortLink {
    private Long id;
    private String originalUrl;
    private String shortCode;
    private LocalDateTime createdAt;
    private LocalDateTime expireAt;
    private Long visitCount;
}