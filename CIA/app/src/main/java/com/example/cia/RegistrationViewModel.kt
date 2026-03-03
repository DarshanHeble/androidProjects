package com.example.cia

import androidx.lifecycle.ViewModel

data class UserData(
    var name: String = "",
    var mobile: String = "",
    var email: String = "",
    var college: String = "",
    var group: String = "",
    var eventCount: Int = 1
)

class RegistrationViewModel : ViewModel() {
    val userData = UserData()
}