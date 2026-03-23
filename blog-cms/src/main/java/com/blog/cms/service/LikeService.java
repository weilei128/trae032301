package com.blog.cms.service;

import com.blog.cms.entity.ArticleLike;

public interface LikeService {
    boolean like(Long articleId, Long userId);
    boolean unlike(Long articleId, Long userId);
    boolean hasLiked(Long articleId, Long userId);
    int countByArticleId(Long articleId);
}
