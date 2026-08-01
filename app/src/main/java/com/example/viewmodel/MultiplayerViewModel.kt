package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CharacterCustomization
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class MultiplayerPlayer(
    val id: String,
    val name: String,
    val role: String,
    val isHost: Boolean = false,
    val isReady: Boolean = true,
    val pingMs: Int = 24,
    var worldX: Float = 50f,
    var worldY: Float = 12f,
    val customization: CharacterCustomization = CharacterCustomization(name = name)
)

data class ChatMessage(
    val senderName: String,
    val message: String,
    val isSystem: Boolean = false,
    val timestamp: String
)

data class LobbyState(
    val roomCode: String = "",
    val roomName: String = "Gölge Tapınağı Lobi",
    val isHost: Boolean = false,
    val isConnected: Boolean = false,
    val maxPlayers: Int = 4,
    val worldSeed: Long = 1337L,
    val players: List<MultiplayerPlayer> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val statusMessage: String = "Çevrimiçi Lobiler Bekleniyor..."
)

class MultiplayerViewModel : ViewModel() {

    private val _lobbyState = MutableStateFlow(LobbyState())
    val lobbyState: StateFlow<LobbyState> = _lobbyState.asStateFlow()

    fun createRoom(hostName: String, customization: CharacterCustomization) {
        val code = "REALM-" + Random.nextInt(1000, 9999)
        val hostPlayer = MultiplayerPlayer(
            id = "host_1",
            name = hostName.ifBlank { "Lider Gezgin" },
            role = customization.characterClass.title,
            isHost = true,
            customization = customization
        )

        // Add simulated bot friends who join after lobby creation to make it feel alive!
        _lobbyState.value = LobbyState(
            roomCode = code,
            roomName = "$hostName Realm'i",
            isHost = true,
            isConnected = true,
            players = listOf(hostPlayer),
            statusMessage = "Oda Oluşturuldu! Kod: $code"
        )

        addSystemChatMessage("Oda oluşturuldu. Arkadaşların $code kodu ile katılabilir!")

        // Simulate friend joining after 3 seconds
        viewModelScope.launch {
            delay(2500)
            val friend1 = MultiplayerPlayer(
                id = "friend_1",
                name = "Aether_Mage",
                role = "Rün Büyücüsü",
                pingMs = 38,
                worldX = 52f,
                worldY = 12f
            )
            val updated = _lobbyState.value.players + friend1
            _lobbyState.value = _lobbyState.value.copy(players = updated)
            addSystemChatMessage("Aether_Mage odaya katıldı!")

            delay(3500)
            val friend2 = MultiplayerPlayer(
                id = "friend_2",
                name = "Crypt_Hunter",
                role = "Gölge Avcısı",
                pingMs = 45,
                worldX = 48f,
                worldY = 12f
            )
            _lobbyState.value = _lobbyState.value.copy(players = _lobbyState.value.players + friend2)
            addSystemChatMessage("Crypt_Hunter odaya katıldı!")
        }
    }

    fun joinRoom(code: String, userName: String, customization: CharacterCustomization) {
        val formattedCode = code.trim().uppercase()
        if (formattedCode.isBlank()) return

        val userPlayer = MultiplayerPlayer(
            id = "user_me",
            name = userName.ifBlank { "Gölge Oyuncusu" },
            role = customization.characterClass.title,
            isHost = false,
            customization = customization
        )

        val hostSim = MultiplayerPlayer(
            id = "sim_host",
            name = "Karanlık_Lider",
            role = "Mahzen Muhafızı",
            isHost = true,
            pingMs = 18,
            worldX = 49f,
            worldY = 12f
        )

        _lobbyState.value = LobbyState(
            roomCode = formattedCode,
            roomName = "$formattedCode Realm Tapınağı",
            isHost = false,
            isConnected = true,
            players = listOf(hostSim, userPlayer),
            statusMessage = "$formattedCode Odasına Başarıyla Bağlanıldı!"
        )

        addSystemChatMessage("$formattedCode sunucusuna bağlandınız.")
        addSystemChatMessage("Karanlık_Lider: Selam! Karanlık madenlere inmeye hazır mısın?")
    }

    fun sendChatMessage(sender: String, text: String) {
        if (text.isBlank()) return
        val timeStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        val msg = ChatMessage(senderName = sender, message = text, timestamp = timeStr)
        val list = _lobbyState.value.chatMessages + msg
        _lobbyState.value = _lobbyState.value.copy(chatMessages = list)

        // Simulated quick response from online co-op friend
        if (Random.nextBoolean()) {
            viewModelScope.launch {
                delay(1500)
                val simResponses = listOf(
                    "Harika! Ben meşaleleri topluyorum.",
                    "Derinliklerde dev bir yaratık gördüm!",
                    "Sağ tarafa maden kuruyorum.",
                    "Sığınağı güçlendirelim."
                )
                val resp = simResponses.random()
                val respMsg = ChatMessage("Aether_Mage", resp, timestamp = timeStr)
                _lobbyState.value = _lobbyState.value.copy(chatMessages = _lobbyState.value.chatMessages + respMsg)
            }
        }
    }

    private fun addSystemChatMessage(text: String) {
        val timeStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        val msg = ChatMessage(senderName = "SİSTEM", message = text, isSystem = true, timestamp = timeStr)
        _lobbyState.value = _lobbyState.value.copy(chatMessages = _lobbyState.value.chatMessages + msg)
    }

    fun leaveLobby() {
        _lobbyState.value = LobbyState()
    }
}
