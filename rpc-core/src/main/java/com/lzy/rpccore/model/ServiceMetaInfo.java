package com.lzy.rpccore.model;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

@Data
public class ServiceMetaInfo {

    private String serviceName;

    private String serviceVersion = "1.0";

    private String serviceHost;

    private Integer servicePort;

    private String serviceGroup;

    public String getServiceKey() {
        return String.format("%s:%s", serviceName, serviceVersion);
    }

    public String getServiceNodeKey() {
        return String.format("%s/%s:%s", getServiceKey(), serviceHost, servicePort);
    }

    public String getServiceAddress() {
        if (!StrUtil.contains(serviceHost, "http")) {
            return String.format("http://%s:%s", serviceHost, servicePort);
        }
        return String.format("%s:%s", serviceHost, servicePort);
    }

    public static String extractServiceKey(String serviceNodeKey) {
        if (serviceNodeKey == null || serviceNodeKey.isEmpty()) {
            return null;
        }
        // 按 '/' 分割，取第一部分
        String[] parts = serviceNodeKey.split("/", 2); // 2 表示最多分割成两部分
        return parts.length > 0 ? parts[0] : null;
    }

}
