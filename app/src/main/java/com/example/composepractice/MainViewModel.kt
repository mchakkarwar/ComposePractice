package com.example.composepractice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(val userRepository: IUserRepository) : ViewModel() {

    private val _userData1: MutableStateFlow<String> = MutableStateFlow("")
    val userData = _userData1.asStateFlow()

//    val userData = userRepository.fetchUserData("12345")
//        .stateIn(
//            scope = viewModelScope,
//            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
//            initialValue = "Loading..."
//        )

    fun fetchUserData(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.fetchUserData(userId).collect { data ->
                // Handle the fetched user data
                println("Fetched user data: $data")
               _userData1.value = data
            }
        }
    }

}