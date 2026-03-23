package com.blog.cms.controller;

import com.blog.cms.service.LikeService;
import com.blog.cms.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/like")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping("/article/{articleId}")
    public Result<Boolean> likeArticle(@PathVariable Long articleId, HttpSession session) {
        return likeService.likeArticle(articleId, session);
    }

    @DeleteMapping("/article/{articleId}")
    public Result<Boolean> unlikeArticle(@PathVariable Long articleId, HttpSession session) {
        return likeService.unlikeArticle(articleId, session);
    }

    @GetMapping("/article/{articleId}/status")
    public Result<Boolean> isLiked(@PathVariable Long articleId, HttpSession session) {
        return likeService.isLiked(articleId, session);
    }
}
