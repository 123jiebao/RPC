package com.lzy.provider;

import com.lzy.common.service.UserService;
import com.lzy.rpccore.bootstrap.ProviderBootstrap;
import com.lzy.rpccore.model.ServiceRegisterInfo;

import java.util.ArrayList;
import java.util.List;

public class Provider {

    public static void main(String[] args){

        List<ServiceRegisterInfo<?>> serviceRegisterInfoList = new ArrayList<>();
        ServiceRegisterInfo serviceRegisterInfo = new ServiceRegisterInfo(UserService.class.getName(), UserServiceImpl.class);
        serviceRegisterInfoList.add(serviceRegisterInfo);

        ProviderBootstrap.init(serviceRegisterInfoList);


    }
}
