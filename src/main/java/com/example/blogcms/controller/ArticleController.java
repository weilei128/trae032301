package com.example.blogcms.controller;

import com.example.blogcms.common.PageResult;
import com.example.blogcms.common.Result;
import com.example.blogcms.entity.Article;
import com.example.blogcms.entity.User;
import com.example.blogcms.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping
    public Result<Article> createArticle(@RequestBody Map<String, String> request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }

        String title = request.get("title");
        String content = request.get("content");

        if (title == null || title.isEmpty() || content == null || content.isEmpty()) {
            return Result.error("标题和内容不能为空");
        }

        Article article = articleService.createArticle(title, content, user.getId());
        return Result.success(article);
    }

    @PutMapping("/{id}")
    public Result<Article> updateArticle(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }

        String title = request.get("title");
        String content = request.get("content");

        if (title == null || title.isEmpty() || content == null || content.isEmpty()) {
            return Result.error("标题和内容不能为空");
        }

        Article article = articleService.updateArticle(id, title, content, user.getId());
        if (article == null) {
            return Result.error("文章不存在或无权限修改");
        }
        return Result.success(article);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }

        boolean success = articleService.deleteArticle(id, user.getId());
        if (!success) {
            return Result.error("文章不存在或无权限删除");
        }
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getArticle(@PathVariable Long id, HttpSession session) {
        Article article = articleService.getArticleById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("article", article);

        User user = (User) session.getAttribute("user");
        if (user != null) {
            result.put("isLiked", articleService.isLiked(id, user.getId()));
        } else {
            result.put("isLiked", false);
        }

        return Result.success(result);
    }

    @GetMapping
    public Result<PageResult<Article>> listArticles(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        PageResult<Article> pageResult = articleService.listArticles(pageNum, pageSize, keyword);
        return Result.success(pageResult);
    }

    @PostMapping("/{id}/like")
    public Result<Void> likeArticle(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }

        boolean success = articleService.likeArticle(id, user.getId());
        if (!success) {
            return Result.error("已点赞或文章不存在");
        }
        return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlikeArticle(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error(401, "未登录");
        }

        boolean success = articleService.unlikeArticle(id, user.getId());
        if (!success) {
            return Result.error("未点赞或文章不存在");
        }
        return Result.success();
    }
}
