package com.nb.lock.plugin.activity;

import android.content.Context;

import com.lu.magic.util.log.LogUtil;

/**
 * Activity拦截策略接口
 * 定义不同的Activity拦截和处理方式
 */
public interface ActivityInterceptionStrategy {
    
    /**
     * 拦截Activity启动请求
     * @param targetPackageName 目标应用包名
     * @param targetActivityName 目标Activity名称
     * @return 是否成功处理拦截
     */
    boolean intercept(String targetPackageName, String targetActivityName);
    
    /**
     * 获取策略名称
     * @return 策略名称
     */
    String getName();
    
    /**
     * 通过模块应用代理验证方式实现Activity拦截
     * 当用户输入正确密码后，重新启动之前拦截的Activity
     */
    class ModuleAppProxyStrategy implements ActivityInterceptionStrategy {
        private Context moduleContext;
        
        public ModuleAppProxyStrategy(Context moduleContext) {
            this.moduleContext = moduleContext;
        }
        
        @Override
        public boolean intercept(String targetPackageName, String targetActivityName) {
            // 启动模块应用的密码验证界面
            LogUtil.i("通过模块应用代理方式拦截Activity启动，目标应用: " + targetPackageName + 
                     ", 目标Activity: " + targetActivityName);
            return launchModuleAppForVerification(targetPackageName, targetActivityName);
        }
        
        @Override
        public String getName() {
            return "ModuleAppProxyStrategy";
        }
        
        /**
         * 启动模块应用进行验证
         * @param targetPackageName 目标应用包名
         * @param targetActivityName 目标Activity名称
         * @return 是否成功启动模块应用
         */
        public boolean launchModuleAppForVerification(String targetPackageName, String targetActivityName) {
            try {
                // 这里应该启动模块应用的验证Activity
                // 并将目标应用信息传递过去
                LogUtil.i("启动模块应用进行验证，目标应用: " + targetPackageName + ", 目标Activity: " + targetActivityName);
                return true;
            } catch (Exception e) {
                LogUtil.e("启动模块应用进行验证失败", e);
                return false;
            }
        }
    }
    
    /**
     * 通过替换为目标Activity方式实现拦截
     * 替换为模块中的ProxyActivity，由ProxyActivity处理密码验证
     */
    class DirectProxyStrategy implements ActivityInterceptionStrategy {
        private Context moduleContext;
        
        public DirectProxyStrategy(Context moduleContext) {
            this.moduleContext = moduleContext;
        }
        
        @Override
        public boolean intercept(String targetPackageName, String targetActivityName) {
            // 直接替换为ProxyActivity，在ProxyActivity中处理密码验证
            LogUtil.i("通过直接代理方式拦截Activity启动，目标应用: " + targetPackageName + 
                     ", 目标Activity: " + targetActivityName);
            return true;
        }
        
        @Override
        public String getName() {
            return "DirectProxyStrategy";
        }
    }
}