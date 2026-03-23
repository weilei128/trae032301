package com.blog.cms.service;

import com.blog.cms.entity.User;
import com.blog.cms.util.Result;

import javax.servlet.http.HttpSession;

public interface UserService {

    Result<User> register(User user);

    Result<User> login(String username, String password, HttpSession session);

    Result<Void> logout(HttpSession session);

    User getCurrentUser(HttpSession session);

    Result<User> getUserById(Long id);

    Result<User> updateUser(User user);
}
