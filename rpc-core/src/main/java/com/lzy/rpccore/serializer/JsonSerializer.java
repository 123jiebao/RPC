package com.lzy.rpccore.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lzy.rpccore.model.RpcRequest;
import com.lzy.rpccore.model.RpcResponse;

import java.io.IOException;


public class JsonSerializer implements Serializer {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public <T> byte[] serialize(T obj) throws IOException {
        return OBJECT_MAPPER.writeValueAsBytes(obj);
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> classType) throws IOException {
        T obj = OBJECT_MAPPER.readValue(bytes, classType);
        if (obj instanceof RpcRequest) {
            return handleRequest((RpcRequest) obj, classType);
        }
        if (obj instanceof RpcResponse) {
            return handleResponse((RpcResponse) obj, classType);
        }
        return obj;
    }

    private <T> T handleRequest(RpcRequest rpccoreRequest, Class<T> type) throws IOException {
        Class<?>[] parameterTypes = rpccoreRequest.getParameterTypes();
        Object[] args = rpccoreRequest.getArgs();

        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> clazz = parameterTypes[i];
            if (!clazz.isAssignableFrom(args[i].getClass())) {
                byte[] argBytes = OBJECT_MAPPER.writeValueAsBytes(args[i]);
                args[i] = OBJECT_MAPPER.readValue(argBytes, clazz);
            }
        }
        return type.cast(rpccoreRequest);
    }

    private <T> T handleResponse(RpcResponse rpccoreResponse, Class<T> type) throws IOException {
        byte[] dataBytes = OBJECT_MAPPER.writeValueAsBytes(rpccoreResponse.getData());
        rpccoreResponse.setData(OBJECT_MAPPER.readValue(dataBytes, rpccoreResponse.getDataType()));
        return type.cast(rpccoreResponse);
    }
}
