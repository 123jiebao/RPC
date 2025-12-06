package com.lzy.rpccore.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;


public class ConfigUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> T loadConfig(Class<T> tClass, String prefix) {
        return loadConfig(tClass, prefix, "");
    }

    public static <T> T loadConfig(Class<T> tClass, String prefix, String environment) {
        // 构建文件名：application[-env].yml
        StringBuilder fileNameBuilder = new StringBuilder("application");
        if (environment != null && !environment.trim().isEmpty()) {
            fileNameBuilder.append("-").append(environment.trim());
        }
        fileNameBuilder.append(".yml");

        String fileName = fileNameBuilder.toString();

        try (InputStream input = ConfigUtils.class.getClassLoader().getResourceAsStream(fileName)) {
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(input);

            if (data == null) {
                throw new RuntimeException("YAML 文件为空: " + fileName);
            }

            Object configPart = data.get(prefix);
            if (configPart == null) {
                throw new IllegalArgumentException("YAML 中未找到节点: " + prefix + " in " + fileName);
            }

            // 将子节点映射为 Java Bean
            if (configPart instanceof Map) {
                return objectMapper.convertValue(configPart, tClass);
            } else {
                throw new IllegalArgumentException("配置节点 '" + prefix + "' 必须是一个对象");
            }

        } catch (Exception e) {
            throw new RuntimeException("加载配置失败: " + fileName + ", prefix=" + prefix, e);
        }
    }
}
