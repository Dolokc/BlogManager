package org.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long articleId;
    private String nickname;
    private String email;
    private String content;
    private Integer deleted;
    private LocalDateTime createTime;
}
