package com.lzy.rpccore.fault.retry;


import com.github.rholder.retry.*;
import com.lzy.rpccore.model.RpcResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ExponentialBackoffRetryStrategy implements RetryStrategy {

    // 初始等待时间（基数）
    private final long baseSleepTimeMs;
    // 最大等待时间
    private final long maxWaitTimeMs;
    // 最大重试尝试次数（包含首次调用）
    private final int maxAttempts;

    // 默认值
    public ExponentialBackoffRetryStrategy() {
        this(1000, 30000, 5);
    }

    public ExponentialBackoffRetryStrategy(long baseSleepTimeMs, long maxWaitTimeMs, int maxAttempts) {
        this.baseSleepTimeMs = baseSleepTimeMs;
        this.maxWaitTimeMs = maxWaitTimeMs;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public RpcResponse doRetry(Callable<RpcResponse> callable) throws Exception {
        Retryer<RpcResponse> retryer = RetryerBuilder.<RpcResponse>newBuilder()
                // 只对可恢复的异常进行重试（建议：排除业务异常）
                .retryIfExceptionOfType(Exception.class)
                // 指数退避策略：baseSleepTime * (2 ^ n)，并限制最大等待时间
                .withWaitStrategy(WaitStrategies.exponentialWait(baseSleepTimeMs, maxWaitTimeMs, TimeUnit.MILLISECONDS))
                // 最多重试 maxAttempts 次（包含第一次调用）
                .withStopStrategy(StopStrategies.stopAfterAttempt(maxAttempts))
                // 添加重试监听器，记录日志
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        long delay = attempt.getDelaySinceFirstAttempt();
                        log.info("第 {} 次重试，距离首次尝试已过去 {} ms，本次等待将基于指数策略",
                                attempt.getAttemptNumber(), delay);
                    }
                })
                .build();

        return retryer.call(callable);
    }
}