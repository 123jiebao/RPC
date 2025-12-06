package com.lzy.common.service;

import com.lzy.common.model.User;

public interface UserService {

    User getUser(User user);

    default short getNumber(){
        return 1;
    }
}
