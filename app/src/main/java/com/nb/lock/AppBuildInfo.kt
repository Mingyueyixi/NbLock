package com.nb.lock

import android.content.pm.ComponentInfo
import android.util.Base64
import com.lu.magic.util.TextUtil
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.collections.toString
import kotlin.text.substring

class AppBuildInfo(
    val buildTime: String,
    val branch: String,
    val commit: String,
) {
    companion object {
        fun of(): AppBuildInfo {
            val json = JSONObject(Base64.decode(BuildConfig.buildInfoJson64, Base64.DEFAULT).toString(Charsets.UTF_8))
            val commit = json.optString("commit")

            return AppBuildInfo(
                SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault()).format(json.optLong("time")),
                json.optString("branch"),
                if(commit.length < 11) commit else commit.substring(0, 11)
            )
        }
    }
}

