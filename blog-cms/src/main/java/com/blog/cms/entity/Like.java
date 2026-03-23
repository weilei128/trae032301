package com.blog.cms.entity;

import java.time.LocalDateTime;

public class Like {
    private Long id;
    private Long userId;
    private Long articleId;
    private LocalDateTime createTime;

    public Like() {
    }

    public Like(Long userId, Long articleId) {
        this.userId = userId;
        this.articleId = articleId;
        this.createTime = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
