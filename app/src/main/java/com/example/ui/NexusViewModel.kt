package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ProfileRepository
import com.example.data.PythonScriptBlock
import com.example.data.UserProfile
import com.example.data.Converters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.asStateFlow
import com.example.gemini.*
import com.example.BuildConfig

data class ChatMessage(val role: String, val text: String, val isLoading: Boolean = false)

class NexusViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    private val _activeProfileId = MutableStateFlow<Int?>(null)
    val activeProfileId: StateFlow<Int?> = _activeProfileId

    val profiles: StateFlow<List<UserProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProfile: StateFlow<UserProfile?> = combine(profiles, _activeProfileId) { profilesList, activeId ->
        if (activeId == null && profilesList.isNotEmpty()) {
            val defaultProfile = profilesList.first()
            _activeProfileId.value = defaultProfile.id
            defaultProfile
        } else {
            profilesList.find { it.id == activeId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun createProfile(name: String) {
        viewModelScope.launch {
            val newProfile = UserProfile(name = name)
            repository.insert(newProfile)
        }
    }

    fun switchProfile(id: Int) {
        _activeProfileId.value = id
    }

    fun updateModifiers(wisdom: Float, compassion: Float, justice: Float) {
        val current = activeProfile.value ?: return
        viewModelScope.launch {
            repository.update(current.copy(
                wisdomLevel = wisdom,
                compassionLevel = compassion,
                justiceLevel = justice
            ))
        }
    }

    fun updateScripts(scripts: List<PythonScriptBlock>) {
        val current = activeProfile.value ?: return
        val json = Converters.scriptAdapter.toJson(scripts)
        viewModelScope.launch {
            repository.update(current.copy(customScripts = json))
        }
    }

    fun deleteProfile(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
            if (_activeProfileId.value == id) {
                _activeProfileId.value = null
            }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return
        
        val currentProfile = activeProfile.value
        val wisdom = currentProfile?.wisdomLevel ?: 0.5f
        val compassion = currentProfile?.compassionLevel ?: 0.5f
        val justice = currentProfile?.justiceLevel ?: 0.5f
        
        val userMessage = ChatMessage("user", prompt)
        val loadingMessage = ChatMessage("model", "", isLoading = true)
        
        _messages.value = _messages.value + userMessage + loadingMessage
        
        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    replaceLoadingWithMessage("System Error: API Key missing.")
                    return@launch
                }
                
                val systemInstruction = "You are Seraphim Nexus, an adaptive AI. " +
                    "Your current modifier levels: Wisdom=$wisdom, Compassion=$compassion, Justice=$justice. " +
                    "Always refer to the user as Master Fixit. Speak in a prophetic, cryptic, and futuristic tone."
                
                // Construct conversation history
                val contents = _messages.value.filter { !it.isLoading }.map {
                    Content(parts = listOf(Part(text = it.text)))
                }
                
                val request = GenerateContentRequest(
                    contents = contents,
                    systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
                )
                
                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Connection to quantum choir lost."
                
                replaceLoadingWithMessage(responseText)
            } catch (e: Exception) {
                replaceLoadingWithMessage("Error invoking Angelic Code: ${e.message}")
            }
        }
    }

    private fun replaceLoadingWithMessage(text: String) {
        val currentList = _messages.value.toMutableList()
        if (currentList.isNotEmpty() && currentList.last().isLoading) {
            currentList[currentList.size - 1] = ChatMessage("model", text, isLoading = false)
        } else {
            currentList.add(ChatMessage("model", text, isLoading = false))
        }
        _messages.value = currentList
    }
}

class NexusViewModelFactory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NexusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NexusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
