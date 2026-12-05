package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAiRepository
import com.example.data.KrishiRepository
import com.example.data.local.ChatMessageEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "ChatViewModel"

sealed interface ChatUiState {
    data object Idle : ChatUiState
    data object Loading : ChatUiState
    data class Streaming(val partialText: String) : ChatUiState
    data class Error(val messageBn: String) : ChatUiState
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepo = GeminiAiRepository()
    private val krishiRepo = KrishiRepository(application)

    val messages: StateFlow<List<ChatMessageEntity>> = krishiRepo.allChatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _chatState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        if (_chatState.value is ChatUiState.Loading || _chatState.value is ChatUiState.Streaming) return

        viewModelScope.launch {
            val previousHistory = messages.value.map { it.role to it.text }
            krishiRepo.addChatMessage(role = "user", text = trimmed)
            _chatState.value = ChatUiState.Loading

            try {
                var finalReply = ""
                aiRepo.streamChatReply(
                    historyPairs = previousHistory,
                    userMessage = trimmed
                ).collect { partial ->
                    finalReply = partial
                    _chatState.value = ChatUiState.Streaming(partial)
                }

                if (finalReply.isNotBlank()) {
                    krishiRepo.addChatMessage(role = "model", text = finalReply)
                    _chatState.value = ChatUiState.Idle
                } else {
                    _chatState.value = ChatUiState.Error("এআই থেকে কোনো উত্তর পাওয়া যায়নি।")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _chatState.value = ChatUiState.Error(
                    "উত্তর আসতে বেশি সময় লাগছে। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                _chatState.value = ChatUiState.Error(
                    "উত্তর পাওয়া যায়নি: ${e.localizedMessage ?: "নেটওয়ার্ক বা সার্ভার ত্রুটি"}"
                )
            }
        }
    }

    fun dismissError() {
        if (_chatState.value is ChatUiState.Error) {
            _chatState.value = ChatUiState.Idle
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            krishiRepo.clearChatHistory()
            _chatState.value = ChatUiState.Idle
        }
    }
}
