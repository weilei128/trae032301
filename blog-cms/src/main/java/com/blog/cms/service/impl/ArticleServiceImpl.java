package com.blog.cms.service.impl;

import com.blog.cms.entity.Article;
import com.blog.cms.entity.User;
import com.blog.cms.service.CsvDataService;
import com.blog.cms.service.ArticleService;
import com.blog.cms.util.PageResult;
import com.blog.cms.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private CsvDataService csvDataService;

    private Set<String> viewedArticles = new HashSet<>();

    @Override
    public Result<Article> createArticle(Article article, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        if (article.getTitle() == null || article.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (article.getContent() == null || article.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        article.setAuthorId(currentUser.getId());
        article.setAuthorName(currentUser.getNickname());

        int result = csvDataService.insertArticle(article);
        if (result > 0) {
            return Result.success(article);
        }
        return Result.error("发布失败");
    }

    @Override
    public Result<Article> updateArticle(Article article, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        Article existingArticle = csvDataService.findArticleById(article.getId());
        if (existingArticle == null) {
            return Result.error("文章不存在");
        }

        if (!existingArticle.getAuthorId().equals(currentUser.getId())) {
            return Result.error("无权修改他人文章");
        }

        if (article.getTitle() != null && !article.getTitle().trim().isEmpty()) {
            existingArticle.setTitle(article.getTitle());
        }
        if (article.getContent() != null && !article.getContent().trim().isEmpty()) {
            existingArticle.setContent(article.getContent());
        }

        int result = csvDataService.updateArticle(existingArticle);
        if (result > 0) {
            return Result.success(existingArticle);
        }
        return Result.error("更新失败");
    }

    @Override
    public Result<Void> deleteArticle(Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        Article existingArticle = csvDataService.findArticleById(id);
        if (existingArticle == null) {
            return Result.error("文章不存在");
        }

        if (!existingArticle.getAuthorId().equals(currentUser.getId())) {
            return Result.error("无权删除他人文章");
        }

        int result = csvDataService.deleteArticle(id);
        if (result > 0) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @Override
    public Result<Article> getArticleById(Long id) {
        Article article = csvDataService.findArticleById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }
        return Result.success(article);
    }

    @Override
    public Result<Article> getArticleByIdWithView(Long id, HttpSession session) {
        Article article = csvDataService.findArticleById(id);
        if (article == null) {
            return Result.error("文章不存在");
        }

        // 使用session ID + 文章ID来记录浏览，防止重复计数
        String sessionId = session.getId();
        String viewKey = sessionId + ":" + id;

        if (!viewedArticles.contains(viewKey)) {
            csvDataService.incrementArticleViewCount(id);
            article.setViewCount(article.getViewCount() + 1);
            viewedArticles.add(viewKey);
        }

        return Result.success(article);
    }

    @Override
    public Result<PageResult<Article>> listArticles(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        List<Article> allArticles = csvDataService.findAllArticles();
        Long total = (long) allArticles.size();

        // 手动分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, allArticles.size());

        List<Article> pageList = allArticles.subList(start, end);

        PageResult<Article> pageResult = new PageResult<>(pageNum, pageSize, total, pageList);
        return Result.success(pageResult);
    }

    @Override
    public Result<PageResult<Article>> searchArticles(String title, Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        List<Article> articles;
        Long total;

        if (title == null || title.trim().isEmpty()) {
            articles = csvDataService.findAllArticles();
        } else {
            articles = csvDataService.findArticlesByTitleLike(title.trim());
        }
        total = (long) articles.size();

        // 手动分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, articles.size());

        List<Article> pageList = articles.subList(start, end);

        PageResult<Article> pageResult = new PageResult<>(pageNum, pageSize, total, pageList);
        return Result.success(pageResult);
    }

    @Override
    public Result<PageResult<Article>> listMyArticles(Integer pageNum, Integer pageSize, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        List<Article> allArticles = csvDataService.findArticlesByAuthorId(currentUser.getId());
        Long total = (long) allArticles.size();

        // 手动分页
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, allArticles.size());

        List<Article> pageList = allArticles.subList(start, end);

        PageResult<Article> pageResult = new PageResult<>(pageNum, pageSize, total, pageList);
        return Result.success(pageResult);
    }
}
