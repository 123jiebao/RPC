package com.lzy.consumer;

import com.lzy.common.model.User;
import com.lzy.common.service.UserService;
import com.lzy.rpccore.bootstrap.ConsumerBootstrap;
import com.lzy.rpccore.proxy.ServiceProxyFactory;

public class Consumer {

    public static void main(String[] args) throws InterruptedException {

        ConsumerBootstrap.init();

        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("lzy");

//        while(true){
//            User newUser = userService.getUser(user);
//            if(newUser != null){
//                System.out.println("----------------------");
//                System.out.println(newUser.getName());
//            }else{
//                System.out.println("获取用户失败");
//            }
//            Thread.sleep(1000);
//        }

        User newUser = userService.getUser(user);
        if(newUser != null){
            System.out.println("----------------------");
            System.out.println(newUser.getName());
        }else{
            System.out.println("获取用户失败");
        }

    }

}
