package com.qjh.eyehelp.ui.screen.personal

import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.AppRepositories
import com.qjh.eyehelp.data.remote.AuthRepository
import com.qjh.eyehelp.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 编辑个人信息：只保留原始字段，性别等文案由界面层映射。
 */
class ProfileEditViewModel(
    private val repository: AuthRepository = AppRepositories.auth,
) : BaseViewModel() {

    data class UiState(
        val name: String = "",
        val age: Int? = null,
        val sex: String? = null,
        val phone: String = "",
        val loaded: Boolean = false,
        val saved: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun refresh() {
        launchRequest(showLoading = false) {
            val profile = repository.me()
            _state.update {
                it.copy(
                    name = profile.name.orEmpty(),
                    age = profile.age,
                    sex = profile.sex,
                    phone = profile.phone,
                    loaded = true,
                )
            }
        }
    }

    fun updateName(name: String) {
        if (name.isBlank()) {
            setErrorRes(R.string.txt_changeFailed)
            return
        }
        update(name = name)
    }

    fun updateAge(ageText: String) {
        val age = ageText.trim().toIntOrNull()
        // 年龄范围与服务端校验保持一致
        if (age == null || age !in MIN_AGE..MAX_AGE) {
            setErrorRes(R.string.txt_changeFailed)
            return
        }
        update(age = age)
    }

    fun updateSex(sexText: String) {
        val sex = parseSex(sexText)
        if (sex == null) {
            setErrorRes(R.string.txt_changeFailed)
            return
        }
        update(sex = sex)
    }

    fun consumeSaved() {
        _state.update { it.copy(saved = false) }
    }

    private fun update(name: String? = null, age: Int? = null, sex: String? = null) {
        launchRequest(showLoading = false) {
            val profile = repository.updateProfile(name = name, age = age, sex = sex)
            _state.update {
                it.copy(
                    name = profile.name.orEmpty(),
                    age = profile.age,
                    sex = profile.sex,
                    phone = profile.phone,
                    loaded = true,
                    saved = true,
                )
            }
        }
    }

    companion object {
        const val SEX_MALE = "MALE"
        const val SEX_FEMALE = "FEMALE"

        private const val MIN_AGE = 1
        private const val MAX_AGE = 120

        /** 兼容界面上的中文选项与接口返回的枚举值。 */
        private fun parseSex(text: String): String? = when (text.trim().lowercase()) {
            "male", "男" -> SEX_MALE
            "female", "女" -> SEX_FEMALE
            else -> null
        }
    }
}
