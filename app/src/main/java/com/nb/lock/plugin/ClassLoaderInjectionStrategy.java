package com.nb.lock.plugin;

import android.content.Context;

import com.lu.magic.util.log.LogUtil;

import java.lang.reflect.Field;

import dalvik.system.BaseDexClassLoader;

/**
 * ClassLoader注入策略接口
 * 定义不同的类加载器注入方式
 */
public interface ClassLoaderInjectionStrategy {
    
    /**
     * 执行类加载器注入
     * @param hostClassLoader 宿主应用的ClassLoader
     * @param moduleClassLoader 模块的ClassLoader
     * @return 是否注入成功
     */
    boolean inject(ClassLoader hostClassLoader, ClassLoader moduleClassLoader);
    
    /**
     * 获取策略名称
     * @return 策略名称
     */
    String getName();
    
    /**
     * 通过修改parent链实现类注入
     */
    class ParentChainStrategy implements ClassLoaderInjectionStrategy {
        @Override
        public boolean inject(ClassLoader hostClassLoader, ClassLoader moduleClassLoader) {
            try {
                Field parentField = ClassLoader.class.getDeclaredField("parent");
                parentField.setAccessible(true);
                
                // 保存原始的parent
                ClassLoader originalParent = (ClassLoader) parentField.get(hostClassLoader);
                
                // 将模块ClassLoader设置为宿主ClassLoader的parent
                parentField.set(hostClassLoader, moduleClassLoader);
                
                // 将原始parent设置为模块ClassLoader的parent
                parentField.set(moduleClassLoader, originalParent);
                
                LogUtil.i("通过修改parent链方式注入成功");
                return true;
            } catch (Exception e) {
                LogUtil.e("通过修改parent链方式注入失败", e);
                return false;
            }
        }
        
        @Override
        public String getName() {
            return "ParentChainStrategy";
        }
    }
    
    /**
     * 通过合并DEX元素实现类注入
     */
    class DexElementsMergeStrategy implements ClassLoaderInjectionStrategy {
        @Override
        public boolean inject(ClassLoader hostClassLoader, ClassLoader moduleClassLoader) {
            try {
                // 确保两个ClassLoader都是BaseDexClassLoader的实例
                if (hostClassLoader instanceof BaseDexClassLoader && moduleClassLoader instanceof BaseDexClassLoader) {
                    // 获取宿主ClassLoader的pathList字段
                    Field pathListField = BaseDexClassLoader.class.getDeclaredField("pathList");
                    pathListField.setAccessible(true);
                    Object hostPathList = pathListField.get(hostClassLoader);
                    Object modulePathList = pathListField.get(moduleClassLoader);

                    // 获取pathList中的dexElements数组
                    Field dexElementsField = hostPathList.getClass().getDeclaredField("dexElements");
                    dexElementsField.setAccessible(true);
                    
                    // 获取宿主和模块的dexElements
                    Object[] hostDexElements = (Object[]) dexElementsField.get(hostPathList);
                    Object[] moduleDexElements = (Object[]) dexElementsField.get(modulePathList);

                    // 合并两个数组，将模块的DEX元素添加到宿主的DEX元素后面
                    Object[] newDexElements = new Object[hostDexElements.length + moduleDexElements.length];
                    System.arraycopy(hostDexElements, 0, newDexElements, 0, hostDexElements.length);
                    System.arraycopy(moduleDexElements, 0, newDexElements, hostDexElements.length, moduleDexElements.length);

                    // 设置新的dexElements数组
                    dexElementsField.set(hostPathList, newDexElements);
                    
                    LogUtil.i("通过DEX元素合并方式注入成功");
                    return true;
                }
            } catch (Exception e) {
                LogUtil.e("通过DEX元素合并方式注入失败", e);
            }
            
            return false;
        }
        
        @Override
        public String getName() {
            return "DexElementsMergeStrategy";
        }
    }
    
    /**
     * 通过模块应用代理验证方式实现
     * 这种方式不直接注入类，而是通过启动模块应用进行验证
     */
    class ModuleAppProxyStrategy implements ClassLoaderInjectionStrategy {
        private Context moduleContext;
        
        public ModuleAppProxyStrategy(Context moduleContext) {
            this.moduleContext = moduleContext;
        }
        
        @Override
        public boolean inject(ClassLoader hostClassLoader, ClassLoader moduleClassLoader) {
            // 这种策略不需要注入ClassLoader
            // 而是通过拦截启动并转发到模块应用来实现
            LogUtil.i("使用模块应用代理验证方式，无需注入ClassLoader");
            return true;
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
}