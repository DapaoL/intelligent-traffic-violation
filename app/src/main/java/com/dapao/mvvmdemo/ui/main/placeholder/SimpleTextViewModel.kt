package com.dapao.mvvmdemo.ui.main.placeholder

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.dapao.mvvmdemo.base.BaseViewModel

/**
 * 简单占位页的基类 ViewModel，只提供标题和描述。
 */
open class SimpleTextViewModel(defaultTitle: String, defaultDesc: String) : BaseViewModel() {

    /**
     * 占位页标题。
     */
    private val _title = MutableLiveData(defaultTitle)
    val title: LiveData<String> = _title

    /**
     * 占位页描述内容。
     */
    private val _description = MutableLiveData(defaultDesc)
    val description: LiveData<String> = _description
}
