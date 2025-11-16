package com.nb.lock.plugin;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import com.lu.lposed.api2.XC_MethodHook2;
import com.lu.lposed.api2.XposedHelpers2;
import com.lu.lposed.plugin.IPlugin;
import com.lu.magic.util.log.LogUtil;

import java.util.List;

import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * @author Lu
 * @date 2025/11/15 18:41
 * @description
 */
public class LauncherActivityPlugin implements IPlugin {
    // 定义要替换的代理Activity类名
    private static final String PROXY_ACTIVITY = LockActivity.class.getName();
    
    // 选择使用的策略: 3-直接跳转到模块应用
    private static final int STRATEGY = 3; // 使用直接跳转到模块应用策略
    
    // 用于避免重复拦截的标记
    private static final String EXTRA_INTERCEPTED = "nb_lock_intercepted";
    
    @Override
    public void handleHook(Context context, XC_LoadPackage.LoadPackageParam lpparam) {
        LogUtil.i("开始hook应用: ", lpparam.packageName);
        
        // Hook所有应用，而不仅仅是当前插件应用
        Class<?> instrumentationClass = XposedHelpers2.findClass("android.app.Instrumentation", lpparam.classLoader);
        LogUtil.i("Instrumentation:", instrumentationClass);
        
        // 添加newActivity方法的hook，作为主要拦截点
        XposedHelpers2.findAndHookMethod(instrumentationClass,
                "newActivity",
                ClassLoader.class,
                String.class,
                Intent.class,
                new XC_MethodHook2() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                        String className = (String) param.args[1];
                        Intent intent = (Intent) param.args[2];

                        LogUtil.i("拦截到Activity创建，类名: " + className);
                        LogUtil.i("原始Intent: " + intent);

                        // 检查是否已经拦截过，避免重复拦截
                        if (intent != null && intent.getBooleanExtra(EXTRA_INTERCEPTED, false)) {
                            LogUtil.i("该Activity已被拦截过，放行: ", className);
                            return;
                        }

                        // 判断是否是Launcher Activity
                        if (isLauncherActivity(context, lpparam.packageName, className)) {
                            LogUtil.i("拦截到Launcher Activity，准备处理: ", className);

                            if (STRATEGY == 3) {
                                // 策略3: 直接跳转到模块应用的ProxyActivity
                                // 直接创建ProxyActivity实例并返回
                                param.setResult(new LockActivity());
                            }
                        } else {
                            LogUtil.i("该Activity不是Launcher Activity，不处理: ", className);
                        }
                    }
                });
    }
    
    /**
     * 判断是否是启动器Activity
     * @param context 上下文
     * @param packageName 包名
     * @param activityClassName Activity类名
     * @return 是否是启动器Activity
     */
    private boolean isLauncherActivity(Context context, String packageName, String activityClassName) {
        // 如果包名或Activity类名为空，无法判断
        if (context == null || packageName == null || activityClassName == null) {
            LogUtil.i("缺少必要参数，无法判断是否为Launcher Activity");
            LogUtil.i("Context: " + context);
            LogUtil.i("PackageName: " + packageName);
            LogUtil.i("ActivityClassName: " + activityClassName);
            return false;
        }
        
        try {
            PackageManager pm = context.getPackageManager();
            Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
            launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            launcherIntent.setPackage(packageName);
            
            List<ResolveInfo> activities = pm.queryIntentActivities(launcherIntent, 0);
            LogUtil.i("查询到的Launcher Activities数量: " + activities.size());
            for (ResolveInfo info : activities) {
                String launcherActivity = info.activityInfo.name;
                LogUtil.i("Launcher Activity: " + launcherActivity);
                // 兼容两种情况：完整类名和简短类名
                if (launcherActivity.equals(activityClassName) || 
                    launcherActivity.equals(packageName + "." + activityClassName)) {
                    LogUtil.i("确认为Launcher Activity: " + activityClassName);
                    return true;
                }
            }
            LogUtil.i("不是Launcher Activity: " + activityClassName);
            return false;
        } catch (Exception e) {
            LogUtil.e("判断Launcher Activity时出错", e);
            return false;
        }
    }
}