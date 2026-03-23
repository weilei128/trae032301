package com.blog.cms.service.impl;

import com.blog.cms.entity.User;
import com.blog.cms.service.CsvDataService;
import com.blog.cms.service.UserService;
import com.blog.cms.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

@Service
public class UserServiceImpl implements UserService {

    private static final String SESSION_USER_KEY = "currentUser";

    @Autowired
    private CsvDataService csvDataService;

    @Override
    public Result<User> register(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        User existingUser = csvDataService.findUserByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }

        if (user.getNickname() == null || user.getNickname().trim().isEmpty()) {
            user.setNickname(user.getUsername());
        }

        int result = csvDataService.insertUser(user);
        if (result > 0) {
            User savedUser = csvDataService.findUserByUsername(user.getUsername());
            savedUser.setPassword(null);
            return Result.success(savedUser);
        }
        return Result.error("注册失败");
    }

    @Override
    public Result<User> login(String username, String password, HttpSession session) {
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        User user = csvDataService.findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        user.setPassword(null);
        session.setAttribute(SESSION_USER_KEY, user);
        return Result.success(user);
    }

    @Override
    public Result<Void> logout(HttpSession session) {
        session.removeAttribute(SESSION_USER_KEY);
        return Result.success();
    }

    @Override
    public User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute(SESSION_USER_KEY);
    }

    @Override
    public Result<User> getUserById(Long id) {
        User user = csvDataService.findUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result<User> updateUser(User user) {
        int result = csvDataService.updateUser(user);
        if (result > 0) {
            User updatedUser = csvDataService.findUserById(user.getId());
            updatedUser.setPassword(null);
            return Result.success(updatedUser);
        }
        return Result.error("更新失败");
    }
}
