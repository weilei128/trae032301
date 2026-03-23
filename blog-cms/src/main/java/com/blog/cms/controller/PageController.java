package com.blog.cms.controller;

import com.blog.cms.dto.PageResult;
import com.blog.cms.entity.Article;
import com.blog.cms.service.ArticleService;
import com.blog.cms.service.LikeService;
import com.blog.cms.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Controller
public class PageController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private UserService userService;

    @Autowired
    private LikeService likeService;

    @GetMapping("/")
    public String index() {
        return "redirect:/index";
    }

    @GetMapping("/index")
    public String home(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String keyword,
                       HttpSession session,
                       Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("currentUser", userService.findById(userId));
        }

        PageResult<Article> result = articleService.findByPage(pageNum, pageSize, keyword);
        model.addAttribute("pageResult", result);
        model.addAttribute("keyword", keyword);
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            return "redirect:/index";
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            return "redirect:/index";
        }
        return "register";
    }

    @GetMapping("/article/create")
    public String createArticlePage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("currentUser", userService.findById(userId));
        return "article-form";
    }

    @GetMapping("/article/edit/{id}")
    public String editArticlePage(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        Article article = articleService.findById(id);
        if (article == null || !article.getAuthorId().equals(userId)) {
            return "redirect:/index";
        }

        model.addAttribute("article", article);
        model.addAttribute("currentUser", userService.findById(userId));
        return "article-form";
    }

    @GetMapping("/article/{id}")
    public String articleDetail(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("currentUser", userService.findById(userId));
        }

        Article article = articleService.findById(id);
        if (article == null) {
            return "redirect:/index";
        }

        articleService.incrementViewCount(id);

        boolean hasLiked = userId != null && likeService.hasLiked(id, userId);

        model.addAttribute("article", article);
        model.addAttribute("hasLiked", hasLiked);
        return "article-detail";
    }

    @GetMapping("/my-articles")
    public String myArticles(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", userService.findById(userId));
        model.addAttribute("articles", articleService.findByAuthorId(userId));
        return "my-articles";
    }
}
