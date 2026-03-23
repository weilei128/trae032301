package com.blog.cms.service;

import com.blog.cms.dto.UserLoginDTO;
import com.blog.cms.dto.UserRegisterDTO;
import com.blog.cms.entity.User;
import java.util.List;

public interface UserService {
    User register(UserRegisterDTO dto);
    User login(UserLoginDTO dto);
    User findById(Long id);
    User findByUsername(String username);
    List<User> findAll();
}
