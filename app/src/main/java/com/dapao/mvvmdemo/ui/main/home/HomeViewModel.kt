package com.dapao.mvvmdemo.ui.main.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.dapao.mvvmdemo.base.BaseViewModel
import com.dapao.mvvmdemo.common.ResultState
import com.dapao.mvvmdemo.model.home.BannerItem
import com.dapao.mvvmdemo.model.home.HomeUiState
import com.dapao.mvvmdemo.repository.HomeRepository
import com.dapao.mvvmdemo.repository.HomeRepositoryImpl
import kotlinx.coroutines.launch

/**
 * 棣栭〉 ViewModel锛岃礋璐ｅ崗璋冧粨搴撴暟鎹拰椤甸潰灞曠ず鏂囨銆? */
class HomeViewModel(
    private val repository: HomeRepository = HomeRepositoryImpl()
) : BaseViewModel() {

    /**
     * 鎻愪緵缁欓〉闈㈡暣浣撴覆鏌撶殑 UI 鐘舵€佸揩鐓с€?     */
    private val _uiState = MutableLiveData(HomeUiState())
    val uiState: LiveData<HomeUiState> = _uiState

    /**
     * 鍗曠嫭鏆撮湶娆㈣繋鏂囨锛屼究浜庣洿鎺ョ粦瀹氥€?     */
    private val _welcomeText = MutableLiveData(_uiState.value?.welcomeText.orEmpty())
    val welcomeText: LiveData<String> = _welcomeText

    /**
     * 鍗曠嫭鏆撮湶 Banner 鍖哄煙鎻愮ず鏂囨锛屼究浜庣洿鎺ョ粦瀹氥€?     */
    private val _bannerText = MutableLiveData(_uiState.value?.bannerText.orEmpty())
    val bannerText: LiveData<String> = _bannerText

    /**
     * 褰撳墠楂樹寒灞曠ず鐨?Banner銆?     */
    private val _featuredBanner = MutableLiveData<BannerItem?>(null)
    val featuredBanner: LiveData<BannerItem?> = _featuredBanner

    /**
     * 鐗硅壊鍗＄墖鍖哄煙鐨勬爣棰樸€?     */
    private val _featuredTitle = MutableLiveData("仓库层已就绪")
    val featuredTitle: LiveData<String> = _featuredTitle

    /**
     * 鐗硅壊鍗＄墖鍖哄煙鐨勬弿杩般€?     */
    private val _featuredDescription = MutableLiveData("远程与本地数据源已经拆分，后续可以分别扩展。")
    val featuredDescription: LiveData<String> = _featuredDescription

    /**
     * 瑙﹀彂棣栭〉婕旂ず鏁版嵁鍔犺浇銆?     */
    fun loadDemoData() {
        viewModelScope.launch {
            showLoading()
            when (val result = repository.getBannerList()) {
                is ResultState.Success -> {
                    bindBannerState(result.data)
                }

                is ResultState.Error -> {
                    postError(result.message)
                    _bannerText.value = "服务端返回错误码：${result.code ?: -1}"
                }

                is ResultState.Exception -> {
                    _bannerText.value = result.fallbackMessage
                }
            }
            hideLoading()
        }
    }

    /**
     * 鎶婁粨搴撳眰鏁版嵁杞崲鎴愰〉闈㈤渶瑕佺殑鏂囨鍜屽睍绀虹姸鎬併€?     */
    private fun bindBannerState(banners: List<BannerItem>) {
        val firstBanner = banners.firstOrNull()
        _featuredBanner.value = firstBanner
        _featuredTitle.value = firstBanner?.title ?: "仓库层已就绪"
        _featuredDescription.value =
            firstBanner?.description ?: "远程与本地数据源已经拆分，后续可以分别扩展。"
        val message = when {
            banners.isEmpty() -> "当前暂无可展示的示例内容。"
            banners.any { it.source == "remote" } -> "已从仓库层加载 ${banners.size} 条数据。"
            else -> "当前展示的是本地数据源中的 ${banners.size} 条示例数据。"
        }
        val currentState = HomeUiState(
            welcomeText = "欢迎来到 MVVM 示例",
            bannerText = message,
            banners = banners
        )
        _uiState.value = currentState
        _welcomeText.value = currentState.welcomeText
        _bannerText.value = currentState.bannerText
    }
}
