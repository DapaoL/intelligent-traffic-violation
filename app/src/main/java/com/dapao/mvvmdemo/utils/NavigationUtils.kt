package com.dapao.mvvmdemo.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

/**
 * ???????????? Activity ? Fragment ????????
 */
object NavigationUtils {

    /**
     * ??? Context ????? Activity?
     */
    inline fun <reified T : Activity> startActivity(
        context: Context,
        bundle: Bundle? = null,
        noinline intentConfig: (Intent.() -> Unit)? = null
    ) {
        val intent = Intent(context, T::class.java).apply {
            bundle?.let(::putExtras)
            intentConfig?.invoke(this)
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        context.startActivity(intent)
    }

    /**
     * ? Activity ????? Activity????????????
     */
    inline fun <reified T : Activity> Activity.navigateTo(
        bundle: Bundle? = null,
        finishCurrent: Boolean = false,
        noinline intentConfig: (Intent.() -> Unit)? = null
    ) {
        startActivity<T>(this, bundle, intentConfig)
        if (finishCurrent) {
            finish()
        }
    }

    /**
     * ? Fragment ????? Activity?
     */
    inline fun <reified T : Activity> Fragment.navigateToActivity(
        bundle: Bundle? = null,
        noinline intentConfig: (Intent.() -> Unit)? = null
    ) {
        requireContext().let { context ->
            startActivity<T>(context, bundle, intentConfig)
        }
    }

    /**
     * ? Bundle ?????????
     */
    fun bundleOfPairs(vararg pairs: Pair<String, Any?>): Bundle = bundleOf(*pairs)

    /**
     * ? Activity ????????? Fragment?
     */
    fun FragmentActivity.openFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String? = fragment::class.java.simpleName,
        addToBackStack: Boolean = true,
        args: Bundle? = null
    ) {
        fragment.arguments = (fragment.arguments ?: Bundle()).apply {
            args?.let { putAll(it) }
        }
        supportFragmentManager.beginTransaction().apply {
            replace(containerId, fragment, tag)
            if (addToBackStack) {
                addToBackStack(tag)
            }
        }.commit()
    }

    /**
     * ? Activity ??? Fragment????????????????
     */
    fun FragmentActivity.addFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String? = fragment::class.java.simpleName,
        addToBackStack: Boolean = true,
        args: Bundle? = null
    ) {
        fragment.arguments = (fragment.arguments ?: Bundle()).apply {
            args?.let { putAll(it) }
        }
        supportFragmentManager.beginTransaction().apply {
            add(containerId, fragment, tag)
            if (addToBackStack) {
                addToBackStack(tag)
            }
        }.commit()
    }

    /**
     * ????? Fragment??????????? Activity?
     */
    fun FragmentActivity.backOrFinish() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            finish()
        }
    }
}
