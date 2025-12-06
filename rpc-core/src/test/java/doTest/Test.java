package doTest;


import com.lzy.rpccore.config.RpcConfig;
import com.lzy.rpccore.constant.RpcConstant;
import com.lzy.rpccore.utils.ConfigUtils;

public class Test {


    public static void main(String[] args) {
        System.out.println(new RpcConfig());
        RpcConfig rpcConfig = ConfigUtils.loadConfig(RpcConfig.class, RpcConstant.DEFAULT_CONFIG_PREFIX);
        System.out.println(rpcConfig);

    }
}

