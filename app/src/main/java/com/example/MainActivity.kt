package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.character.CharacterCustomizationScreen
import com.example.ui.game.CraftingAndQuestDrawer
import com.example.ui.game.GameCanvas
import com.example.ui.game.GameControlsOverlay
import com.example.ui.game.InventoryModal
import com.example.ui.game.StoryDialogueOverlay
import com.example.ui.game.StoryIntroCutscene
import com.example.ui.multiplayer.MultiplayerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.MultiplayerViewModel

enum class AppScreen {
    GAME, CHARACTER, MULTIPLAYER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShadowRealmApp()
                }
            }
        }
    }
}

@Composable
fun ShadowRealmApp(
    gameViewModel: GameViewModel = viewModel(),
    multiplayerViewModel: MultiplayerViewModel = viewModel()
) {
    var currentScreen by remember { mutableStateOf(AppScreen.GAME) }
    var isCraftingOpen by remember { mutableStateOf(false) }
    var isInventoryOpen by remember { mutableStateOf(false) }
    var isDialogueActive by remember { mutableStateOf(false) }
    var isStoryCutsceneActive by remember { mutableStateOf(true) } // Play story intro on first launch

    val gameUiState by gameViewModel.uiState.collectAsState()
    val lobbyState by multiplayerViewModel.lobbyState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentScreen) {
            AppScreen.GAME -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    // 2D Pixel Game Canvas
                    GameCanvas(
                        uiState = gameUiState,
                        worldEngine = gameViewModel.worldEngine,
                        multiplayerFriends = lobbyState.players,
                        onTileTap = { x, y ->
                            // If tapped near Elder Miner Eldrin (48, 11), open dialogue!
                            if (kotlin.math.abs(x - 48) <= 2 && kotlin.math.abs(y - 11) <= 2) {
                                isDialogueActive = true
                            } else {
                                gameViewModel.performTileAction(x, y)
                            }
                        }
                    )

                    // Touch Controls & Action Overlay
                    GameControlsOverlay(
                        uiState = gameUiState,
                        onStartMoveLeft = { gameViewModel.startMoveLeft() },
                        onStopMoveLeft = { gameViewModel.stopMoveLeft() },
                        onStartMoveRight = { gameViewModel.startMoveRight() },
                        onStopMoveRight = { gameViewModel.stopMoveRight() },
                        onAnalogMove = { gameViewModel.setAnalogX(it) },
                        onJump = { gameViewModel.jump() },
                        onReleaseJump = { gameViewModel.releaseJump() },
                        onStartSprint = { gameViewModel.startSprint() },
                        onStopSprint = { gameViewModel.stopSprint() },
                        onToggleSprint = { gameViewModel.toggleSprint() },
                        onAttack = { gameViewModel.attackEnemies() },
                        onZoomIn = { gameViewModel.zoomIn() },
                        onZoomOut = { gameViewModel.zoomOut() },
                        onSelectHotbarSlot = { idx -> gameViewModel.selectHotbarSlot(idx) },
                        onOpenMultiplayer = { currentScreen = AppScreen.MULTIPLAYER },
                        onOpenCustomization = { currentScreen = AppScreen.CHARACTER },
                        onOpenCraftingDrawer = { isCraftingOpen = true },
                        onOpenInventoryModal = { isInventoryOpen = true },
                        onOpenDialogue = { isDialogueActive = true },
                        onReplayStory = { isStoryCutsceneActive = true },
                        onToggleAmbience = { gameViewModel.toggleAmbience(it) },
                        onToggleStoryCodex = { gameViewModel.toggleStoryCodex() },
                        onDismissStoryBanner = { gameViewModel.dismissStoryBanner() }
                    )

                    // Minecraft-Style Full Inventory Modal
                    if (isInventoryOpen) {
                        InventoryModal(
                            uiState = gameUiState,
                            onSwapSlots = { fromIdx, fromHotbar, toIdx, toHotbar ->
                                gameViewModel.swapSlots(fromIdx, fromHotbar, toIdx, toHotbar)
                            },
                            onUsePotion = { gameViewModel.usePotion() },
                            onClose = { isInventoryOpen = false }
                        )
                    }

                    // Crafting / Quest Modal Drawer
                    if (isCraftingOpen) {
                        CraftingAndQuestDrawer(
                            uiState = gameUiState,
                            onCraft = { recipe ->
                                gameViewModel.craftRecipe(recipe)
                            },
                            onClose = { isCraftingOpen = false }
                        )
                    }

                    // Interactive NPC Story Dialogue Overlay
                    if (isDialogueActive) {
                        StoryDialogueOverlay(
                            onClose = { isDialogueActive = false }
                        )
                    }

                    // 30-Second Story Intro Cutscene Overlay
                    if (isStoryCutsceneActive) {
                        StoryIntroCutscene(
                            onFinishStory = { isStoryCutsceneActive = false }
                        )
                    }
                }
            }

            AppScreen.CHARACTER -> {
                CharacterCustomizationScreen(
                    currentCustomization = gameUiState.characterCustomization,
                    onSaveAndContinue = { cust ->
                        gameViewModel.applyCharacterCustomization(cust)
                        currentScreen = AppScreen.GAME
                    },
                    onBack = { currentScreen = AppScreen.GAME }
                )
            }

            AppScreen.MULTIPLAYER -> {
                MultiplayerScreen(
                    lobbyState = lobbyState,
                    customization = gameUiState.characterCustomization,
                    onCreateRoom = {
                        multiplayerViewModel.createRoom(
                            hostName = gameUiState.characterCustomization.name,
                            customization = gameUiState.characterCustomization
                        )
                    },
                    onJoinRoom = { code ->
                        multiplayerViewModel.joinRoom(
                            code = code,
                            userName = gameUiState.characterCustomization.name,
                            customization = gameUiState.characterCustomization
                        )
                    },
                    onSendMessage = { text ->
                        multiplayerViewModel.sendChatMessage(
                            sender = gameUiState.characterCustomization.name,
                            text = text
                        )
                    },
                    onStartCoopGame = { currentScreen = AppScreen.GAME },
                    onLeaveRoom = { multiplayerViewModel.leaveLobby() },
                    onBack = { currentScreen = AppScreen.GAME }
                )
            }
        }
    }
}
