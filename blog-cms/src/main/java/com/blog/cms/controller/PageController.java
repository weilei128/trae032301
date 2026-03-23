package com.blog.cms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/article/detail")
    public String articleDetail() {
        return "article-detail";
    }

    @GetMapping("/article/edit")
    public String articleEdit() {
        return "article-edit";
    }

    @GetMapping("/article/my")
    public String myArticles() {
        return "my-articles";
    }
}
