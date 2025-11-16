package com.nb.lock.plugin;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.lu.magic.util.log.LogUtil;

import java.util.Set;

/**
 * 密码验证Activity，用于拦截原始Activity启动并进行密码验证
 */
public class LockActivity extends Activity {
    private static final String TAG = "ProxyActivity";

    // 简单的固定密码，实际项目中应该使用更安全的方式存储和验证密码
    private static final String CORRECT_PASSWORD = "123456";

    // 用于避免重复拦截的标记
    private static final String EXTRA_INTERCEPTED = "nb_lock_intercepted";

    private EditText passwordEditText;
    private Button confirmButton;
    private TextView titleText;
    private TextView targetActivityText;

    private Intent originalIntent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LogUtil.d(TAG, "ProxyActivity onCreate");

        // 获取原始Activity信息
        originalIntent = getIntent();
        LogUtil.i("ProxyActivity onCreate中的Intent: ", originalIntent);
        logIntentDetails(originalIntent);

        // 创建密码验证界面
        createPasswordVerificationUI();

        // 更新界面显示目标信息
        updateTargetInfo();
    }

    /**
     * 打印Intent详细信息
     *
     * @param intent 要打印的Intent
     */
    private void logIntentDetails(Intent intent) {
        if (intent == null) {
            LogUtil.i("Intent为null");
            return;
        }

        LogUtil.i("Intent Action: " + intent.getAction());
        LogUtil.i("Intent Categories: " + intent.getCategories());
        LogUtil.i("Intent Data: " + intent.getData());
        LogUtil.i("Intent Type: " + intent.getType());
        LogUtil.i("Intent Flags: " + intent.getFlags());
        LogUtil.i("Intent Component: " + intent.getComponent());

        // 打印Intent中的所有extras
        Bundle extras = intent.getExtras();
        if (extras != null) {
            LogUtil.i("Intent中的所有extras:");
            Set<String> keys = extras.keySet();
            for (String key : keys) {
                Object value = extras.get(key);
                LogUtil.i("  " + key + ": " + value + " (" + (value != null ? value.getClass().getSimpleName() : "null") + ")");
            }
        } else {
            LogUtil.i("Intent中没有extras");
        }
    }

    /**
     * 更新目标信息显示
     */
    private void updateTargetInfo() {
        if (targetActivityText != null) {
            // 显示原始intent的信息
            if (originalIntent != null && originalIntent.getComponent() != null) {
                String packageName = originalIntent.getComponent().getPackageName();
                String activityName = originalIntent.getComponent().getClassName();
                targetActivityText.setText("目标应用: " + packageName + "\n目标Activity: " + activityName);
                LogUtil.i("界面显示 - 目标应用: " + packageName + ", 目标Activity: " + activityName);
            } else {
                targetActivityText.setText("目标应用信息未知");
                LogUtil.i("界面显示 - 目标应用信息未知");
            }
        }
    }

    /**
     * 创建密码验证界面
     */
    private void createPasswordVerificationUI() {
        FrameLayout container = new FrameLayout(this);
        container.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        container.setBackgroundColor(0xFFE0E0E0); // 浅灰色背景

        // 标题
        titleText = new TextView(this);
        titleText.setText("应用锁 - 需要验证密码");
        titleText.setTextSize(20);
        titleText.setGravity(Gravity.CENTER);

        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, 100, 0, 0);
        titleText.setLayoutParams(titleParams);

        // 目标Activity信息
        targetActivityText = new TextView(this);
        targetActivityText.setTextSize(16);
        targetActivityText.setGravity(Gravity.CENTER);

        FrameLayout.LayoutParams targetActivityParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        targetActivityParams.setMargins(0, 200, 0, 0);
        targetActivityText.setLayoutParams(targetActivityParams);

        // 密码输入框
        passwordEditText = new EditText(this);
        passwordEditText.setHint("请输入密码");
        passwordEditText.setGravity(Gravity.CENTER);

        FrameLayout.LayoutParams passwordParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        passwordParams.setMargins(100, 300, 100, 0);
        passwordEditText.setLayoutParams(passwordParams);

        // 确认按钮
        confirmButton = new Button(this);
        confirmButton.setText("确认");

        FrameLayout.LayoutParams buttonParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.setMargins(0, 400, 0, 0);
        buttonParams.gravity = Gravity.CENTER_HORIZONTAL;
        confirmButton.setLayoutParams(buttonParams);

        // 设置按钮点击事件
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyPassword();
            }
        });

        // 添加所有视图到容器
        container.addView(titleText);
        container.addView(targetActivityText);
        container.addView(passwordEditText);
        container.addView(confirmButton);

        setContentView(container);
    }

    /**
     * 验证密码
     */
    private void verifyPassword() {
        String inputPassword = passwordEditText.getText().toString();

        if (TextUtils.isEmpty(inputPassword)) {
            Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show();
            return;
        }

        if (CORRECT_PASSWORD.equals(inputPassword)) {
            // 密码正确，启动原始Activity
            startOriginalActivity();
        } else {
            // 密码错误，提示用户
            Toast.makeText(this, "密码错误，请重新输入", Toast.LENGTH_SHORT).show();
            passwordEditText.setText(""); // 清空密码输入框
        }
    }

    /**
     * 启动原始Activity
     */
    private void startOriginalActivity() {
        try {
            LogUtil.i("准备启动原始Activity");

            if (originalIntent != null && originalIntent.getComponent() != null) {
                originalIntent.putExtra(EXTRA_INTERCEPTED, true);
                // 创建一个新的Intent，显式指定目标组件
                Intent targetIntent = new Intent(originalIntent);
//                Set<String> categories = originalIntent.getCategories();
//                if (categories != null) {
//                    for (String category : originalIntent.getCategories()) {
//                        LogUtil.i("移除分类: " + category);
//                        targetIntent.removeCategory(category);
//                    }
//                }
                targetIntent.removeCategory(Intent.CATEGORY_LAUNCHER);
                LogUtil.i("originIntent启动: " + originalIntent);
                LogUtil.i("targetIntent启动: " + targetIntent);

                // 使用新的intent启动Activity
                originalIntent.setComponent(null);
                startActivity(originalIntent);

                // 结束当前ProxyActivity
                finish();

                LogUtil.i("成功启动原始Activity");
            } else {
                LogUtil.e("原始Intent或组件信息为空，无法启动");
                Toast.makeText(this, "无法启动目标应用: Intent或组件信息为空", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            LogUtil.e("启动原始Activity失败", e);
            Toast.makeText(this, "启动目标应用失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}