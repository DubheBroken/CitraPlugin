package github.dubhe.citraplugin

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Toast
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * Citra MMJ 功能扩展模块
 */
class XposedInit : IXposedHookLoadPackage {

    companion object {
        private const val TAG = "CitraSpeedHook"
        private const val TARGET_PACKAGE = "org.citra.emu"

        // 混淆后的目标类与方法定义
        private const val CLASS_HOLDER = "c3.s0\$d"
        private const val METHOD_INIT_VIEWS = "P" // 原 findViews
        private const val METHOD_SYNC_DATA = "R"  // 原更新 UI 与配置的方法
        private const val FIELD_SEEKBAR = "z"    // 混淆后的 SeekBar 成员变量
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != TARGET_PACKAGE) return

        logInfo("成功注入 Citra_MMJ")

        try {
            XposedHelpers.findAndHookMethod(
                CLASS_HOLDER,
                lpparam.classLoader,
                METHOD_INIT_VIEWS,
                View::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: XC_MethodHook.MethodHookParam) {
                        logInfo("成功注入 findViews")
                        val rootView = param.args[0] as? View ?: run {
                            logError("错误: 获取 root view 失败")
                            return
                        }

                        // 反射获取 SeekBar 实例
                        val seekBar = XposedHelpers.getObjectField(param.thisObject, FIELD_SEEKBAR) as? SeekBar ?: run {
                            logError("错误: 获取成员变量SeekBar失败 目标为: $FIELD_SEEKBAR")
                            return
                        }

                        // 挂载点击监听，接管 Item 点击事件
                        rootView.setOnClickListener {
                            val context = rootView.context
                            if (context != null) {
                                showSpeedInputDialog(context, seekBar, param.thisObject)
                            }
                        }
                        logInfo("成功挂载点击监听到 SeekBarSettingViewHolder")
                    }
                }
            )
        } catch (t: Throwable) {
            logError("hook 失败: $CLASS_HOLDER: ${t.stackTraceToString()}")
        }
    }

    private fun showSpeedInputDialog(context: Context, seekBar: SeekBar, viewHolder: Any) {
        try {
            val editText = EditText(context).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(seekBar.progress.toString())
                setSelection(text.length)
            }

            AlertDialog.Builder(context).apply {
                setTitle("速度限制")
                setMessage("请输入整数，范围: 0 - 2000")
                setView(editText)
                setPositiveButton("确定") { _, _ ->
                    val input = editText.text.toString().toIntOrNull()
                    if (input != null && input in 0..2000) {
                        applySpeedSetting(context, seekBar, viewHolder, input)
                    } else {
                        Toast.makeText(context, "无效输入", Toast.LENGTH_SHORT).show()
                    }
                }
                setNegativeButton("取消", null)
            }.show()
        } catch (e: Exception) {
            logError("调节速度Dialog显示异常: ${e.message}")
        }
    }

    private fun applySpeedSetting(context: Context, seekBar: SeekBar, viewHolder: Any, value: Int) {
        try {
            // 1. 修改 SeekBar 进度 (由于 Smali 已改 setMax，此处不会溢出)
            seekBar.progress = value

            // 2. 反射执行同步逻辑，确保配置落盘并更新 TextView 显示
            XposedHelpers.callMethod(viewHolder, METHOD_SYNC_DATA, value)

            logInfo("速度限制更新为: $value")
            Toast.makeText(context, "速度设定为: $value%", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            logError("设定速度失败: ${e.message}")
        }
    }

    private fun logInfo(msg: String) = XposedBridge.log("$TAG [INFO]: $msg")
    private fun logError(msg: String) = XposedBridge.log("$TAG [ERROR]: $msg")
}