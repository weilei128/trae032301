package com.blog.cms.controller;

import com.blog.cms.entity.Article;
import com.blog.cms.service.ArticleService;
import com.blog.cms.util.PageResult;
import com.blog.cms.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Map;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @PostMapping
    public Result<Article> createArticle(@RequestBody Article article, HttpSession session) {
        return articleService.createArticle(article, session);
    }

    @PutMapping("/{id}")
    public Result<Article> updateArticle(@PathVariable Long id, @RequestBody Article article, HttpSession session) {
        article.setId(id);
        return articleService.updateArticle(article, session);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id, HttpSession session) {
        return articleService.deleteArticle(id, session);
    }

    @GetMapping("/{id}")
    public Result<Article> getArticle(@PathVariable Long id) {
        return articleService.getArticleById(id);
    }

    @GetMapping("/{id}/detail")
    public Result<Article> getArticleWithView(@PathVariable Long id, HttpSession session) {
        return articleService.getArticleByIdWithView(id, session);
    }

    @GetMapping("/list")
    public Result<PageResult<Article>> listArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return articleService.listArticles(pageNum, pageSize);
    }

    @GetMapping("/search")
    public Result<PageResult<Article>> searchArticles(
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return articleService.searchArticles(title, pageNum, pageSize);
    }

    @GetMapping("/my")
    public Result<PageResult<Article>> listMyArticles(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpSession session) {
        return articleService.listMyArticles(pageNum, pageSize, session);
    }
}
