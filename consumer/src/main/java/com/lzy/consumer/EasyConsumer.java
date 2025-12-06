package com.lzy.consumer;

import com.lzy.common.model.User;
import com.lzy.common.service.UserService;
import com.lzy.rpccore.RpcApplication;
import com.lzy.rpccore.proxy.ServiceProxyFactory;

public class EasyConsumer  {

    public static void main(String[] args) {

        RpcApplication.init();

        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("lzy");

        User newUser = userService.getUser(user);
        if(newUser != null){
            System.out.println(newUser.getName());
        }else{
            System.out.println("获取用户失败");
        }
        System.out.println(userService.getNumber());
    }
}
