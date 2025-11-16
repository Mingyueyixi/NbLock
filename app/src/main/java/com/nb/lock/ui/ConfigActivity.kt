package com.nb.lock.ui

import android.os.Bundle
import android.widget.Toast
import com.nb.lock.base.BaseActivity
import com.nb.lock.base.LifecycleAutoViewBinding
import com.nb.lock.config.AppConfigUtil
import com.nb.lock.databinding.FragmentConfigBinding

class ConfigActivity : BaseActivity() {
    private var mBinding: FragmentConfigBinding by LifecycleAutoViewBinding<ConfigActivity, FragmentConfigBinding>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = FragmentConfigBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        mBinding.toolbar.setNavigationOnClickListener { finish() }

        // 设置当前密码（如果已设置）
        AppConfigUtil.appLockPw?.let {
            if (it.isNotEmpty()) {
                mBinding.passwordEditText.setText(it)
                mBinding.confirmPasswordEditText.setText(it)
            }
        }

        mBinding.okButton.setOnClickListener {
            val password = mBinding.passwordEditText.text.toString()
            val confirmPassword = mBinding.confirmPasswordEditText.text.toString()

            when {
                password.isEmpty() -> {
                    Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show()
                }

                password != confirmPassword -> {
                    Toast.makeText(this, "两次输入的密码不一致", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    AppConfigUtil.appLockPw = password
                    Toast.makeText(this, "密码设置成功", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }


}