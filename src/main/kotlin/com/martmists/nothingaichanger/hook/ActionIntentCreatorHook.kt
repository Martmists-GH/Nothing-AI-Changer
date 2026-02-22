package com.martmists.nothingaichanger.hook

import android.app.AndroidAppHelper
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import com.martmists.nothingaichanger.CHANGE_ICON
import com.martmists.nothingaichanger.PROVIDER_CLASSNAME
import com.martmists.nothingaichanger.PROVIDER_PACKAGE
import com.martmists.nothingaichanger.SCREENSHOT_ONLY
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import kotlin.jvm.java

class ActionIntentCreatorHook : IXposedHookLoadPackage {
    private val prefs = XSharedPreferences("com.martmists.nothingaichanger", "ai_settings")

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam?) {
        if (lpparam == null || lpparam.packageName != "com.android.systemui") return

        XposedHelpers.findAndHookMethod(
            "com.android.systemui.screenshot.LegacyScreenshotController",
            lpparam.classLoader,
            "isChatGPTInstalled",
            Int::class.javaPrimitiveType,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val pkg = prefs.getString("provider_package", "com.openai.chatgpt")!!
                    val context = AndroidAppHelper.currentApplication()

                    param.result = try {
                        context.packageManager.getPackageInfo(pkg, 1)
                        true
                    } catch (e: PackageManager.NameNotFoundException) {
                        false
                    }
                }
            }
        )

        XposedHelpers.findAndHookMethod(
            "com.nothing.systemui.clipboardoverlay.NTClipboardOverlayView",
            lpparam.classLoader,
            "isChatGPTInstalled",
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val pkg = prefs.getString(PROVIDER_PACKAGE, "com.openai.chatgpt")!!
                    val context = AndroidAppHelper.currentApplication()

                    param.result = try {
                        context.packageManager.getPackageInfo(pkg, 1)
                        true
                    } catch (e: PackageManager.NameNotFoundException) {
                        false
                    }
                }
            }
        )

        // Image content
        XposedHelpers.findAndHookMethod(
            "com.android.systemui.screenshot.ActionIntentCreator",
            lpparam.classLoader,
            "createShareAI",
            Uri::class.java,
            String::class.java,
            String::class.java,
            object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val originalIntent = param.result as Intent
                    prefs.reload()

                    val targetPkg = prefs.getString(PROVIDER_PACKAGE, "com.openai.chatgpt")!!
                    val targetClass = prefs.getString(PROVIDER_CLASSNAME, "com.openai.chatgpt.MainActivity")!!

                    originalIntent.apply {
                        component = ComponentName(targetPkg, targetClass)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                    param.result = originalIntent
                }
            }
        )

        // Text content
        for (klass in arrayOf(
            "ActionIntentCreator",
            "DefaultIntentCreator",
        )) {
            XposedHelpers.findAndHookMethod(
                "com.android.systemui.clipboardoverlay.$klass",
                lpparam.classLoader,
                "getGPTIntent",
                ClipData::class.java,
                Context::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        prefs.reload()
                        if (prefs.getBoolean(SCREENSHOT_ONLY, false)) return

                        val originalIntent = param.result as Intent

                        val targetPkg = prefs.getString(PROVIDER_PACKAGE, "com.openai.chatgpt")!!
                        val targetClass = prefs.getString(PROVIDER_CLASSNAME, "com.openai.chatgpt.MainActivity")!!

                        originalIntent.apply {
                            component = ComponentName(targetPkg, targetClass)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        param.result = originalIntent
                    }
                }
            )
        }

        // Alter buttons
        XposedHelpers.findAndHookConstructor(
            "com.android.systemui.screenshot.ui.viewmodel.ActionButtonAppearance",
            lpparam.classLoader,
            Drawable::class.java,
            CharSequence::class.java,
            CharSequence::class.java,
            Boolean::class.javaPrimitiveType,
            Drawable::class.java,
            Int::class.javaPrimitiveType,
            "kotlin.jvm.internal.DefaultConstructorMarker",
            object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val content = param.args[2] as CharSequence
                    val isValid = content.contentEquals("Share screenshot to ChatGPT") || content.isBlank()
                    if (!isValid) return
                    prefs.reload()
                    if (!prefs.getBoolean(CHANGE_ICON, false)) return
                    if (prefs.getBoolean(SCREENSHOT_ONLY, false) && content.isBlank()) return

                    val context = AndroidAppHelper.currentApplication()
                    val pkgName = prefs.getString(PROVIDER_PACKAGE, null)

                    if (pkgName != null) {
                        try {
                            val icon = context.packageManager.getApplicationIcon(pkgName)
                            param.args[0] = icon
                        } catch (e: Exception) {

                        }
                    }
                }
            }
        )
    }
}
