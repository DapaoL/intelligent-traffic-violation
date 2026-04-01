package com.dapao.mvvmdemo.ui.main.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.dapao.mvvmdemo.base.BaseViewModel

/**
 * 璇︽儏椤靛搴旂殑 ViewModel銆? */
class DetailViewModel : BaseViewModel() {

    /**
     * 椤甸潰椤堕儴鏄剧ず鐨勬爣棰樸€?     */
    private val _title = MutableLiveData("")
    val title: LiveData<String> = _title

    /**
     * 椤甸潰涓樉绀虹殑鎻忚堪鍐呭銆?     */
    private val _description = MutableLiveData("")
    val description: LiveData<String> = _description

    /**
     * 灏嗛〉闈㈠弬鏁板悓姝ュ埌鍙瀵熺姸鎬佷腑銆?     */
    fun bindArgs(title: String, description: String?) {
        _title.value = title
        _description.value = description ?: "未传入描述内容，当前显示的是默认提示文案。"
    }
}
