package com.example.estatepass.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.estatepass.database.EstatePassDatabase
import com.example.estatepass.database.VisitorLog
import com.example.estatepass.repository.VisitorRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VisitorViewModel(application: Application) : AndroidViewModel(application) {

    // The ViewModel talks only to the Repository, never directly to the DAO or Room
    private val repository: VisitorRepository =
        VisitorRepository(EstatePassDatabase.getDatabase(application).visitorDao())

    val allVisitors: LiveData<List<VisitorLog>> = repository.allVisitors

    private val _statusMessage = MutableLiveData<String>()
    val statusMessage: LiveData<String> get() = _statusMessage

    private val _selectedVisitor = MutableLiveData<VisitorLog?>()
    val selectedVisitor: LiveData<VisitorLog?> get() = _selectedVisitor

    private val _hostPhone = MutableLiveData<String>()
    val hostPhone: LiveData<String> get() = _hostPhone

    // Login state (kept separate from statusMessage so other screens are not affected)
    private val _loginSuccess = MutableLiveData<Boolean>(false)
    val loginSuccess: LiveData<Boolean> get() = _loginSuccess

    private val _loginError = MutableLiveData<String?>()
    val loginError: LiveData<String?> get() = _loginError

    init {
        viewModelScope.launch {
            repository.seedResidents()
            repository.seedGuards()
        }
    }

    fun login(usernameInput: String?, passwordInput: String?) {
        val username = usernameInput?.trim() ?: ""
        val password = passwordInput ?: ""

        if (username.isEmpty() || password.isEmpty()) {
            _loginError.value = "Enter username and password"
            return
        }

        viewModelScope.launch {
            if (repository.login(username, password)) {
                _loginSuccess.value = true
            } else {
                _loginError.value = "Invalid username or password"
            }
        }
    }

    // Called after the login screen has reacted, so the result is not replayed later
    fun clearLoginState() {
        _loginSuccess.value = false
        _loginError.value = null
    }

    fun checkInVisitor(nameInput: String?, plateInput: String?, houseInput: String?, typeInput: String) {
        val cleanName = nameInput?.trim() ?: ""
        val cleanPlate = plateInput?.trim() ?: ""
        val cleanHouse = houseInput?.trim()?.uppercase() ?: ""

        when {
            cleanName.isEmpty() -> {
                _statusMessage.value = "Enter visitor name"
                return
            }
            cleanHouse.isEmpty() -> {
                _statusMessage.value = "Enter house number (e.g., A1, B12, C4)"
                return
            }
        }

        val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            val resident = repository.getResidentByHouse(cleanHouse)
            if (resident == null) {
                _statusMessage.value = "House $cleanHouse not registered! Try A1, B12, or C4"
            } else {
                val newLog = VisitorLog(
                    hostHouseNumber = cleanHouse,
                    visitorName = cleanName,
                    idOrPlate = if (cleanPlate.isEmpty()) "Walk-in" else cleanPlate,
                    visitorType = typeInput,
                    timeIn = currentTime
                )
                repository.checkInVisitor(newLog)
                _statusMessage.value = "Checked in $cleanName to House $cleanHouse"
            }
        }
    }

    fun selectVisitor(visitor: VisitorLog) {
        _selectedVisitor.value = visitor
        viewModelScope.launch {
            val resident = repository.getResidentByHouse(visitor.hostHouseNumber)
            _hostPhone.value = resident?.phoneNumber ?: ""
        }
    }

    fun markVisitorCheckedOut() {
        val current = _selectedVisitor.value ?: return
        val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val updated = current.copy(timeOut = currentTime)

        viewModelScope.launch {
            repository.updateVisitor(updated)
            _selectedVisitor.value = updated
            _statusMessage.value = "${current.visitorName} checked out at $currentTime"
        }
    }

    fun deleteSelectedVisitor() {
        val current = _selectedVisitor.value ?: return

        viewModelScope.launch {
            repository.deleteVisitor(current)
            _selectedVisitor.value = null
            _statusMessage.value = "${current.visitorName} removed from the log"
        }
    }

    fun filterByHouse(list: List<VisitorLog>?, query: String): List<VisitorLog> {
        val safeList = list ?: emptyList()
        if (query.isBlank()) return safeList
        return safeList.filter { it.hostHouseNumber.contains(query.trim(), ignoreCase = true) }
    }
}