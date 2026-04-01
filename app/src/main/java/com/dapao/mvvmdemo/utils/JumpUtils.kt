import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity

object JumpUtils {

    /**
     * 跳转 Fragment（自动判断来自 Activity / Fragment）
     * @param from 任意来源：Activity 或 Fragment（直接传 this）
     * @param containerId 容器 ID
     * @param targetFragment 目标 Fragment
     * @param bundle 携带参数
     */
    fun navigateFragment(
        from: Any,
        containerId: Int,
        targetFragment: Fragment,
        bundle: Bundle? = null,
        addToBackStack: Boolean = true
    ) {
        // 设置参数
        targetFragment.arguments = bundle

        val transaction = when (from) {
            is Fragment -> {
                from.parentFragmentManager.beginTransaction()
            }

            is FragmentActivity -> {
                from.supportFragmentManager.beginTransaction()
            }

            else -> {
                throw IllegalArgumentException("from 必须是 Fragment 或 FragmentActivity")
            }
        }

        transaction.replace(containerId, targetFragment)
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }

    /**
     * 跳转 Activity
     */
    fun navigateActivity(
        context: Context,
        targetActivity: Class<*>,
        bundle: Bundle? = null
    ) {
        val intent = Intent(context, targetActivity)
        bundle?.let { intent.putExtras(it) }
        context.startActivity(intent)
    }
}