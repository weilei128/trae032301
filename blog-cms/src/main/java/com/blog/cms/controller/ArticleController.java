package com.blog.cms.controller;

import com.blog.cms.common.Result;
import com.blog.cms.dto.ArticleDTO;
import com.blog.cms.dto.PageResult;
import com.blog.cms.entity.Article;
import com.blog.cms.service.ArticleService;
import com.blog.cms.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private LikeService likeService;

    @PostMapping
    public Result<Article> create(@Valid @RequestBody ArticleDTO dto, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            Article article = articleService.create(dto, userId);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Article> update(@PathVariable Long id, @Valid @RequestBody ArticleDTO dto, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            Article article = articleService.update(id, dto, userId);
            return Result.success(article);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            articleService.delete(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id, HttpSession session) {
        Article article = articleService.findById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        articleService.incrementViewCount(id);

        Long userId = (Long) session.getAttribute("userId");
        boolean hasLiked = userId != null && likeService.hasLiked(id, userId);

        Map<String, Object> result = new HashMap<>();
        result.put("article", article);
        result.put("hasLiked", hasLiked);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<PageResult<Article>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        PageResult<Article> result = articleService.findByPage(pageNum, pageSize, keyword);
        return Result.success(result);
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            likeService.like(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        try {
            likeService.unlike(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
