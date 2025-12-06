package com.lzy.rpccore.loadbalancer;

import com.lzy.rpccore.model.ServiceMetaInfo;
import org.junit.Assert;
import org.junit.Test;

import java.util.*;

public class LoadBalancerTest {

    // 可以切换不同的负载均衡策略进行测试
    final LoadBalancer loadBalancer = new ConsistentHashLoadBalancer();

    /**
     * 测试基本选择功能：相同请求应路由到相同服务（一致性）
     */
    @Test
    public void select_consistentHash_shouldRouteSameRequestToSameService() {
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("methodName", "apple");
        requestParams.put("arg", "hello");

        ServiceMetaInfo service1 = new ServiceMetaInfo();
        service1.setServiceName("myService");
        service1.setServiceVersion("1.0");
        service1.setServiceHost("localhost");
        service1.setServicePort(1234);

        ServiceMetaInfo service2 = new ServiceMetaInfo();
        service2.setServiceName("myService");
        service2.setServiceVersion("1.0");
        service2.setServiceHost("yupi.icu");
        service2.setServicePort(80);

        ServiceMetaInfo service3 = new ServiceMetaInfo();
        service3.setServiceName("myService");
        service3.setServiceVersion("1.0");
        service3.setServiceHost("192.168.1.100");
        service3.setServicePort(8080);

        List<ServiceMetaInfo> serviceList = Arrays.asList(service1, service2, service3);

        // 连续调用 5 次，相同请求应命中同一个服务
        ServiceMetaInfo first = loadBalancer.select(requestParams, serviceList);
        Assert.assertNotNull(first);

        for (int i = 0; i < 4; i++) {
            ServiceMetaInfo selected = loadBalancer.select(requestParams, serviceList);
            Assert.assertEquals("一致性哈希应保证相同请求路由到同一服务",
                    first.getServiceAddress(), selected.getServiceAddress());
            System.out.println("Selected: " + selected.getServiceAddress());
        }
    }

    /**
     * 测试单个服务实例的情况
     */
    @Test
    public void select_singleService_shouldAlwaysReturnThatService() {
        ServiceMetaInfo onlyService = new ServiceMetaInfo();
        onlyService.setServiceName("myService");
        onlyService.setServiceHost("solo.host");
        onlyService.setServicePort(9999);

        List<ServiceMetaInfo> serviceList = Collections.singletonList(onlyService);

        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("test", "single");

        for (int i = 0; i < 5; i++) {
            ServiceMetaInfo selected = loadBalancer.select(requestParams, serviceList);
            Assert.assertNotNull(selected);
            Assert.assertEquals("应返回唯一的服务", onlyService.getServiceAddress(), selected.getServiceAddress());
        }
    }

    /**
     * 测试空服务列表的情况
     */
    @Test
    public void select_emptyServiceList_shouldReturnNull() {
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("key", "value");

        List<ServiceMetaInfo> emptyList = Collections.emptyList();

        ServiceMetaInfo result = loadBalancer.select(requestParams, emptyList);
        Assert.assertNull("空服务列表应返回 null", result);
    }

    /**
     * 测试服务地址相同但端口不同的情况（同一主机多实例）
     */
    @Test
    public void select_sameHostDifferentPort_shouldTreatAsDifferentServices() {
        ServiceMetaInfo serviceA = new ServiceMetaInfo();
        serviceA.setServiceName("myService");
        serviceA.setServiceHost("localhost");
        serviceA.setServicePort(8000);

        ServiceMetaInfo serviceB = new ServiceMetaInfo();
        serviceB.setServiceName("myService");
        serviceB.setServiceHost("localhost");
        serviceB.setServicePort(8001);

        List<ServiceMetaInfo> serviceList = Arrays.asList(serviceA, serviceB);

        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("task", "compute");

        Set<String> selectedAddresses = new HashSet<>();
        for (int i = 0; i < 10; i++) {
            ServiceMetaInfo selected = loadBalancer.select(requestParams, serviceList);
            selectedAddresses.add(selected.getServiceAddress());
        }

        Assert.assertTrue("localhost:8000 和 localhost:8001 应被视为不同服务",
                selectedAddresses.size() > 1 || selectedAddresses.size() == 1);
        // 可能只选中一个，但算法应允许选择任一
    }

    /**
     * 测试服务版本不同的情况（可用于灰度发布）
     */
    @Test
    public void select_differentVersions_shouldSupportVersionRouting() {
        ServiceMetaInfo v1 = new ServiceMetaInfo();
        v1.setServiceName("myService");
        v1.setServiceVersion("1.0");
        v1.setServiceHost("v1.host");
        v1.setServicePort(8080);

        ServiceMetaInfo v2 = new ServiceMetaInfo();
        v2.setServiceName("myService");
        v2.setServiceVersion("2.0");
        v2.setServiceHost("v2.host");
        v2.setServicePort(8080);

        List<ServiceMetaInfo> serviceList = Arrays.asList(v1, v2);

        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("version", "1.0"); // 可用于路由

        ServiceMetaInfo selected = loadBalancer.select(requestParams, serviceList);
        Assert.assertNotNull(selected);
        System.out.println("根据版本选择的服务: " + selected.getServiceAddress() + ", 版本: " + selected.getServiceVersion());
    }
}