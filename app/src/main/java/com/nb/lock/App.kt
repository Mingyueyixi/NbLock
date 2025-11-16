package com.nb.lock

import android.app.Application
import com.nb.lock.base.CustomLifecycle
import com.nb.lock.base.CustomLifecycleOwner
import com.nb.lock.config.AppConfigUtil

/**
 * @author Lu
 * @date 2025/11/15 19:23
 * @description
 */
class App : Application(), CustomLifecycleOwner {
    companion object {
        lateinit var instance: App
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        AppConfigUtil.Companion.init();
    }

    override fun getCurrentState(): CustomLifecycle.State {
        return CustomLifecycle.State.CREATED;
    }

    override fun addObserver(life: CustomLifecycle) {

    }

    override fun removeObserver(life: CustomLifecycle) {

    }
}
