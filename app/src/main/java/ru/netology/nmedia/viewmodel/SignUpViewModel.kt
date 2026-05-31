package ru.netology.nmedia.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import ru.netology.nmedia.auth.AppAuth
import ru.netology.nmedia.api.UserApiService
import javax.inject.Inject
import okhttp3.MultipartBody
import java.io.File
import okhttp3.RequestBody.Companion.asRequestBody

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val userApiService: UserApiService,
    private val appAuth: AppAuth,
) : ViewModel() {

    private val _state = MutableLiveData(SignInState())
    val state: LiveData<SignInState> = _state

    private val _success = MutableLiveData<Unit>()
    val success: LiveData<Unit> = _success

    fun signUp(login: String, name: String, pass: String, file: File?) = viewModelScope.launch {
        try {
            _state.value = SignInState(loading = true)

            val media = file?.let {
                MultipartBody.Part.createFormData(
                    "file",
                    it.name,
                    it.asRequestBody()
                )
            }

            val token = userApiService.register(
                login = login,
                name = name,
                pass = pass,
                file = media
            )

            appAuth.setAuth(token.id, token.token)

            _state.value = SignInState()
            _success.value = Unit

        } catch (e: Exception) {
            Log.e("SIGN_UP", "registration error", e)

            _state.value = SignInState(error = true)
        }
    }
}