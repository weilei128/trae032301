package com.blog.cms.service;

import com.blog.cms.util.Result;

import javax.servlet.http.HttpSession;

public interface LikeService {

    Result<Boolean> likeArticle(Long articleId, HttpSession session);

    Result<Boolean> unlikeArticle(Long articleId, HttpSession session);

    Result<Boolean> isLiked(Long articleId, HttpSession session);
}
