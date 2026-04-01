package com.dapao.mvvmdemo.utils

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import com.dapao.mvvmdemo.R
import java.io.Serializable

/**
 * Fragment 启动器
 * 简化 Fragment 的启动和参数传递过程
 */
class IntentStarter private constructor(private val context: Any) {

    private val arguments = Bundle()
    private var flags = 0
    private var requestCode: Int? = null
    private var activityResultLauncher: ActivityResultLauncher<Intent>? = null
    private var containerId: Int = android.R.id.content // 默认容器ID
    private var enterAnim: Int = R.anim.slide_in_right
    private var exitAnim: Int = R.anim.slide_out_left
    private var popEnterAnim: Int = R.anim.slide_in_left
    private var popExitAnim: Int = R.anim.slide_out_right

    companion object {
        /**
         * 创建 IntentStarter 实例
         * @param context 上下文，可以是 Activity、Fragment 或任何 Context 对象
         */
        fun create(context: Any): IntentStarter {
            return IntentStarter(context)
        }
    }

    /**
     * 添加数据（通用方法）
     */
    fun withData(key: String, value: Any?): IntentStarter {
        when (value) {
            null -> arguments.remove(key)
            is String -> arguments.putString(key, value)
            is Int -> arguments.putInt(key, value)
            is Boolean -> arguments.putBoolean(key, value)
            is Long -> arguments.putLong(key, value)
            is Float -> arguments.putFloat(key, value)
            is Double -> arguments.putDouble(key, value)
            is Serializable -> arguments.putSerializable(key, value)
            is Parcelable -> arguments.putParcelable(key, value)
            is Bundle -> arguments.putBundle(key, value)
            is IntArray -> arguments.putIntArray(key, value)
            is BooleanArray -> arguments.putBooleanArray(key, value)
            is LongArray -> arguments.putLongArray(key, value)
            is FloatArray -> arguments.putFloatArray(key, value)
            is DoubleArray -> arguments.putDoubleArray(key, value)
            else -> throw IllegalArgumentException("Unsupported data type: ${value.javaClass}")
        }
        return this
    }

    /**
     * 添加多个数据
     */
    fun withData(data: Map<String, Any?>): IntentStarter {
        data.forEach { (key, value) ->
            withData(key, value)
        }
        return this
    }

    /**
     * 设置 Intent 标志位（单个或多个组合）
     */
    fun withFlag(flag: Int): IntentStarter {
        this.flags = this.flags or flag
        return this
    }

    /**
     * 设置多个 Intent 标志位
     */
    fun withFlags(flags: Int): IntentStarter {
        this.flags = flags
        return this
    }

    /**
     * 清除所有已设置的标志位
     */
    fun clearFlags(): IntentStarter {
        this.flags = 0
        return this
    }

    /**
     * 设置容器 ID
     */
    fun withContainer(containerId: Int): IntentStarter {
        this.containerId = containerId
        return this
    }

    /**
     * 设置请求码（用于 startActivityForResult）
     */
    fun withRequestCode(requestCode: Int): IntentStarter {
        this.requestCode = requestCode
        return this
    }

    /**
     * 设置 ActivityResultLauncher（用于新的 Activity Result API）
     */
    fun withActivityResultLauncher(launcher: ActivityResultLauncher<Intent>): IntentStarter {
        this.activityResultLauncher = launcher
        return this
    }

    /**
     * 设置自定义动画
     */
    fun withAnimation(enter: Int, exit: Int, popEnter: Int = 0, popExit: Int = 0): IntentStarter {
        this.enterAnim = enter
        this.exitAnim = exit
        this.popEnterAnim = popEnter
        this.popExitAnim = popExit
        return this
    }

    /**
     * 禁用动画
     */
    fun withoutAnimation(): IntentStarter {
        this.enterAnim = 0
        this.exitAnim = 0
        this.popEnterAnim = 0
        this.popExitAnim = 0
        return this
    }

    /**
     * 启动 Fragment
     * @param fragmentClass 目标 Fragment 的 Class 对象
     */
    fun <T : Fragment> startFragment(fragmentClass: Class<T>) {
        when (context) {
            is FragmentActivity -> {
                startFragmentFromActivity(context, fragmentClass)
            }

            is Fragment -> {
                startFragmentFromFragment(context, fragmentClass)
            }

            else -> {
                throw IllegalArgumentException("Context must be FragmentActivity or Fragment")
            }
        }
    }

    /**
     * 从 Activity 启动 Fragment
     */
    private fun <T : Fragment> startFragmentFromActivity(
        activity: FragmentActivity,
        fragmentClass: Class<T>
    ) {
        try {
            val fragment = fragmentClass.newInstance().apply {
                arguments = this@IntentStarter.arguments
            }

            activity.supportFragmentManager.beginTransaction()
                .setCustomAnimations(enterAnim, exitAnim, popEnterAnim, popExitAnim)
                .replace(containerId, fragment, fragmentClass.simpleName)
                .addToBackStack(fragmentClass.simpleName)
                .commitAllowingStateLoss()

        } catch (e: Exception) {
            throw RuntimeException("Failed to start fragment: ${e.message}", e)
        }
    }

    /**
     * 从 Fragment 启动 Fragment
     */
    private fun <T : Fragment> startFragmentFromFragment(
        parentFragment: Fragment,
        fragmentClass: Class<T>
    ) {
        try {
            val fragment = fragmentClass.newInstance().apply {
                arguments = this@IntentStarter.arguments
            }

            parentFragment.parentFragmentManager.beginTransaction()
                .setCustomAnimations(enterAnim, exitAnim, popEnterAnim, popExitAnim)
                .replace(containerId, fragment, fragmentClass.simpleName)
                .addToBackStack(fragmentClass.simpleName)
                .commitAllowingStateLoss()

        } catch (e: Exception) {
            throw RuntimeException("Failed to start fragment: ${e.message}", e)
        }
    }

    /**
     * 启动 Activity
     * @param activityClass 目标 Activity 的 Class 对象
     */
    fun <T : FragmentActivity> startActivity(activityClass: Class<T>) {
        val intent = Intent(getContext(), activityClass).apply {
            putExtras(arguments)
            if (flags != 0) {
                addFlags(flags)
            }
        }

        when {
            activityResultLauncher != null -> {
                activityResultLauncher!!.launch(intent)
            }

            requestCode != null -> {
                when (context) {
                    is FragmentActivity -> {
                        context.startActivityForResult(intent, requestCode!!)
                    }

                    is Fragment -> {
                        context.startActivityForResult(intent, requestCode!!)
                    }
                }
            }

            else -> {
                getContext().startActivity(intent)
            }
        }
    }

    /**
     * 获取 Context 对象
     */
    private fun getContext(): Context {
        return when (context) {
            is Context -> context
            is Fragment -> context.requireContext()
            else -> throw IllegalArgumentException("Unsupported context type")
        }
    }
}

// 扩展函数，提供更简洁的使用方式
/**
 * Fragment 的扩展函数
 */
fun Fragment.startFragment(
    fragmentClass: Class<out Fragment>,
    block: (IntentStarter.() -> Unit)? = null
) {
    val starter = IntentStarter.create(this)
    block?.invoke(starter)
    starter.startFragment(fragmentClass)
}

/**
 * FragmentActivity 的扩展函数
 */
fun FragmentActivity.startFragment(
    fragmentClass: Class<out Fragment>,
    block: (IntentStarter.() -> Unit)? = null
) {
    val starter = IntentStarter.create(this)
    block?.invoke(starter)
    starter.startFragment(fragmentClass)
}

/**
 * 启动 Activity 的扩展函数
 */
fun Fragment.startActivity(
    activityClass: Class<out FragmentActivity>,
    block: (IntentStarter.() -> Unit)? = null
) {
    val starter = IntentStarter.create(this)
    block?.invoke(starter)
    starter.startActivity(activityClass)
}

fun FragmentActivity.startActivity(
    activityClass: Class<out FragmentActivity>,
    block: (IntentStarter.() -> Unit)? = null
) {
    val starter = IntentStarter.create(this)
    block?.invoke(starter)
    starter.startActivity(activityClass)
}