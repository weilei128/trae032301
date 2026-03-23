package com.example.blogcms.service;

import com.example.blogcms.entity.User;
import com.example.blogcms.util.CsvUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UserService {

    private static final String USER_CSV = "users.csv";

    public User register(String username, String password, String email) {
        List<User> users = CsvUtil.readCsv(User.class, USER_CSV);
        
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return null;
            }
        }

        User newUser = new User();
        newUser.setId(CsvUtil.getNextId(users));
        newUser.setUsername(username);
        newUser.setPassword(DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8)));
        newUser.setEmail(email);
        newUser.setCreateTime(CsvUtil.getCurrentTime());

        users.add(newUser);
        CsvUtil.writeCsv(users, USER_CSV);
        return newUser;
    }

    public User login(String username, String password) {
        List<User> users = CsvUtil.readCsv(User.class, USER_CSV);
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(md5Password)) {
                return user;
            }
        }
        return null;
    }

    public User getUserById(Long id) {
        List<User> users = CsvUtil.readCsv(User.class, USER_CSV);
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }
}
