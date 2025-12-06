package com.lzy.provider;

import com.lzy.common.model.User;
import com.lzy.common.service.UserService;

public class UserServiceImpl implements UserService {
    @Override
    public User getUser(User user) {
        System.out.println("用户名: " + user.getName());
        return user;
    }
}
