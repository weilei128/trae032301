package com.blog.cms.service.impl;

import com.blog.cms.dto.UserLoginDTO;
import com.blog.cms.dto.UserRegisterDTO;
import com.blog.cms.entity.User;
import com.blog.cms.service.UserService;
import com.blog.cms.util.CsvStorageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final String USER_FILE = "users.csv";

    @Autowired
    private CsvStorageUtil csvStorageUtil;

    @Override
    public User register(UserRegisterDTO dto) {
        User existingUser = findByUsername(dto.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setId(csvStorageUtil.getNextId(USER_FILE, User.class));
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        csvStorageUtil.save(USER_FILE, user);
        return user;
    }

    @Override
    public User login(UserLoginDTO dto) {
        User user = findByUsername(dto.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!user.getPassword().equals(dto.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        return user;
    }

    @Override
    public User findById(Long id) {
        return csvStorageUtil.findById(USER_FILE, User.class, id);
    }

    @Override
    public User findByUsername(String username) {
        return csvStorageUtil.findOneBy(USER_FILE, User.class, 
            user -> user.getUsername().equals(username));
    }

    @Override
    public List<User> findAll() {
        return csvStorageUtil.findAll(USER_FILE, User.class);
    }
}
