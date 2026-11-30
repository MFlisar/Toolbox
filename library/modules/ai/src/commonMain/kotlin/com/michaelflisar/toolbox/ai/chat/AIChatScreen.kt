package com.michaelflisar.toolbox.ai.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.classes.toIconComposable
import com.michaelflisar.composestyled.ui.components.StyledButton
import com.michaelflisar.composestyled.ui.components.StyledIcon
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledInput
import com.michaelflisar.composestyled.ui.components.StyledListItem
import com.michaelflisar.composestyled.ui.components.StyledLinearProgressIndicator
import com.michaelflisar.composestyled.ui.components.StyledOutlinedButton
import com.michaelflisar.composestyled.ui.components.StyledOutlinedPopupDropdown
import com.michaelflisar.composestyled.ui.components.StyledPopupIconButtonMenu
import com.michaelflisar.composestyled.ui.components.StyledSurface
import com.michaelflisar.composestyled.ui.components.StyledTextButton
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledLazyColumn
import com.michaelflisar.composestyled.ui.primitives.StyledInputAction
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.composestyled.ui.state.rememberDialogState
import com.michaelflisar.toolbox.ai.AIPlatform
import com.michaelflisar.toolbox.ai.actions.AIAction
import com.michaelflisar.toolbox.ai.actions.AIActionRegistry
import com.michaelflisar.toolbox.ai.history.AIChatHistoryStore
import com.michaelflisar.toolbox.ai.history.AIChatSession
import com.michaelflisar.toolbox.ai.resources.Res
import com.michaelflisar.toolbox.ai.resources.ai_chat_assistant
import com.michaelflisar.toolbox.ai.resources.ai_chat_archive
import com.michaelflisar.toolbox.ai.resources.ai_chat_all_chats
import com.michaelflisar.toolbox.ai.resources.ai_chat_archive_feedback
import com.michaelflisar.toolbox.ai.resources.ai_chat_active_chats
import com.michaelflisar.toolbox.ai.resources.ai_chat_backend_available
import com.michaelflisar.toolbox.ai.resources.ai_chat_backend_checking
import com.michaelflisar.toolbox.ai.resources.ai_chat_backend_status
import com.michaelflisar.toolbox.ai.resources.ai_chat_delete_confirmation
import com.michaelflisar.toolbox.ai.resources.ai_chat_delete
import com.michaelflisar.toolbox.ai.resources.ai_chat_downloaded_bytes
import com.michaelflisar.toolbox.ai.resources.ai_chat_download_model
import com.michaelflisar.toolbox.ai.resources.ai_chat_downloading
import com.michaelflisar.toolbox.ai.resources.ai_chat_error
import com.michaelflisar.toolbox.ai.resources.ai_chat_hide_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_hide_details
import com.michaelflisar.toolbox.ai.resources.ai_chat_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_history_filter
import com.michaelflisar.toolbox.ai.resources.ai_chat_model_not_ready
import com.michaelflisar.toolbox.ai.resources.ai_chat_new_chat
import com.michaelflisar.toolbox.ai.resources.ai_chat_no_active_chats
import com.michaelflisar.toolbox.ai.resources.ai_chat_no_archived_chats
import com.michaelflisar.toolbox.ai.resources.ai_chat_no_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_rename
import com.michaelflisar.toolbox.ai.resources.ai_chat_rename_prompt
import com.michaelflisar.toolbox.ai.resources.ai_chat_rename_save
import com.michaelflisar.toolbox.ai.resources.ai_chat_settings
import com.michaelflisar.toolbox.ai.resources.ai_chat_settings_open
import com.michaelflisar.toolbox.ai.resources.ai_chat_show_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_archived_chats
import com.michaelflisar.toolbox.ai.resources.ai_chat_restore_feedback
import com.michaelflisar.toolbox.ai.resources.ai_chat_undo
import com.michaelflisar.toolbox.ai.resources.ai_chat_more_options
import com.michaelflisar.toolbox.ai.resources.ai_chat_delete_permanently
import com.michaelflisar.toolbox.ai.resources.ai_chat_cancel
import com.michaelflisar.toolbox.ai.resources.ai_chat_prompt
import com.michaelflisar.toolbox.ai.resources.ai_chat_restore
import com.michaelflisar.toolbox.ai.resources.ai_chat_send
import com.michaelflisar.toolbox.ai.resources.ai_chat_sending
import com.michaelflisar.toolbox.ai.resources.ai_chat_show_details
import com.michaelflisar.toolbox.ai.resources.ai_chat_unsupported
import com.michaelflisar.toolbox.ai.resources.ai_chat_voice_input
import com.michaelflisar.toolbox.ai.resources.ai_chat_voice_prompt
import com.michaelflisar.toolbox.ai.resources.ai_chat_voice_unavailable
import com.michaelflisar.toolbox.ai.resources.ai_chat_you
import com.michaelflisar.lumberjack.core.L
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Clock
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Immutable
data class ChatScreenConfig(
    val allowChatHistory: Boolean = true,
    val allowNewChat: Boolean = true,
    val allowArchiveChats: Boolean = true,
    val allowDeleteChats: Boolean = true,
)

@Composable
fun AIChatScreen(
    paddingValues: PaddingValues,
    backend: AIChatBackend,
    state: AIChatState,
    actions: List<AIAction<*, *>> = emptyList(),
    historyStore: AIChatHistoryStore? = null,
    config: ChatScreenConfig = ChatScreenConfig(),
    aiConfig: AIChatConfig = AIChatConfig(),
) {
    val effectiveHistoryStore = historyStore.takeIf { config.allowChatHistory }
    val service = remember(backend, actions, aiConfig) {
        AIService(
            backend = backend,
            actions = AIActionRegistry(actions),
            config = aiConfig,
        )
    }
    val messages = remember { mutableStateListOf<AIChatMessage>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val settingsDialogState = state.settingsDialogState
    val renameDialogState = rememberDialogState()
    val deleteDialogState = rememberDialogState()
    var backendStatus by state::backendStatus
    var downloadProgress by remember { mutableStateOf<AIModelDownloadProgress?>(null) }
    var input by remember { mutableStateOf(TextFieldValue()) }
    var isSending by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    var isStartingNewChat by remember { mutableStateOf(false) }
    var isHistoryVisible by remember { mutableStateOf(false) }
    var historyFilter by remember { mutableStateOf(AIChatHistoryFilter.Active) }
    var historySessions by remember { mutableStateOf(emptyList<AIChatSession>()) }
    var currentSessionId by remember { mutableStateOf<String?>(null) }
    var currentSessionTitle by remember { mutableStateOf<String?>(null) }
    var currentSessionCreatedAtMillis by remember { mutableStateOf<Long?>(null) }
    var currentSessionArchived by remember { mutableStateOf(false) }
    var sessionToRename by remember { mutableStateOf<AIChatSession?>(null) }
    var sessionToDelete by remember { mutableStateOf<AIChatSession?>(null) }
    var renameValue by remember { mutableStateOf(TextFieldValue()) }
    var archiveFeedback by remember { mutableStateOf<AIChatArchiveFeedback?>(null) }
    var focusRequestCount by remember { mutableStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorDetails by remember { mutableStateOf<String?>(null) }
    var isErrorDetailsVisible by remember { mutableStateOf(false) }
    var voiceInputError by remember { mutableStateOf(false) }

    fun clearError() {
        errorMessage = null
        errorDetails = null
        isErrorDetailsVisible = false
    }

    fun showError(exception: Exception) {
        L.e(exception)
        errorMessage = exception.message ?: exception::class.simpleName.orEmpty()
        errorDetails = exception.stackTraceToString()
        isErrorDetailsVisible = false
    }

    fun resetConversation() {
        messages.clear()
        currentSessionId = null
        currentSessionTitle = null
        currentSessionCreatedAtMillis = null
        currentSessionArchived = false
        input = TextFieldValue()
        voiceInputError = false
        clearError()
        focusRequestCount++
    }

    suspend fun persistCurrentSession() {
        val store = effectiveHistoryStore ?: return
        if (messages.isEmpty()) return

        val now = Clock.System.now().toEpochMilliseconds()
        val sessionId = currentSessionId ?: createAIChatSessionId().also {
            currentSessionId = it
        }
        val createdAt = currentSessionCreatedAtMillis ?: now.also {
            currentSessionCreatedAtMillis = it
        }
        val generatedTitle = messages.firstOrNull { it.role == AIMessageRole.User }
            ?.content
            ?.lineSequence()
            ?.firstOrNull()
            ?.trim()
            ?.take(MAX_SESSION_TITLE_LENGTH)
            .orEmpty()
            .ifBlank { "AI chat" }
        val title = currentSessionTitle ?: generatedTitle
        currentSessionTitle = title

        store.save(
            AIChatSession(
                id = sessionId,
                title = title,
                messages = messages.toList(),
                createdAtMillis = createdAt,
                updatedAtMillis = now,
                archived = currentSessionArchived,
            )
        )
    }

    suspend fun persistCurrentSessionSafely() {
        try {
            persistCurrentSession()
            clearError()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            showError(error)
        }
    }

    fun startNewChat() {
        if (isSending || isStartingNewChat) return
        if (effectiveHistoryStore == null || messages.isEmpty()) {
            resetConversation()
            return
        }

        isStartingNewChat = true
        scope.launch {
            try {
                persistCurrentSession()
                resetConversation()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                showError(error)
            } finally {
                isStartingNewChat = false
            }
        }
    }

    fun runHistoryAction(action: suspend (AIChatHistoryStore) -> Unit) {
        val store = effectiveHistoryStore ?: return
        scope.launch {
            try {
                action(store)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                showError(error)
            }
        }
    }

    fun openSession(session: AIChatSession) {
        messages.clear()
        messages.addAll(session.messages)
        currentSessionId = session.id
        currentSessionTitle = session.title
        currentSessionCreatedAtMillis = session.createdAtMillis
        currentSessionArchived = session.archived
        input = TextFieldValue()
        voiceInputError = false
        clearError()
    }

    LaunchedEffect(backend) {
        try {
            backendStatus = backend.availability()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            showError(error)
        }
    }

    LaunchedEffect(effectiveHistoryStore, historyFilter) {
        val store = effectiveHistoryStore
        if (store == null) {
            historySessions = emptyList()
            return@LaunchedEffect
        }
        try {
            val includeArchived = historyFilter != AIChatHistoryFilter.Active
            store.observeSessions(includeArchived).collect { sessions ->
                historySessions = when (historyFilter) {
                    AIChatHistoryFilter.All -> sessions
                    AIChatHistoryFilter.Active -> sessions.filterNot { it.archived }
                    AIChatHistoryFilter.Archived -> sessions.filter { it.archived }
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            showError(error)
        }
    }

    LaunchedEffect(messages.size, isSending) {
        val lastIndex = messages.lastIndex
        if (lastIndex >= 0) listState.animateScrollToItem(lastIndex)
    }

    LaunchedEffect(archiveFeedback) {
        if (archiveFeedback != null) {
            delay(5_000.milliseconds)
            archiveFeedback = null
        }
    }

    val sendMessage: (String) -> Unit = { rawMessage ->
        val text = rawMessage.trim()
        if (text.isNotEmpty() && !isSending &&
            !isStartingNewChat && backendStatus?.isAvailable == true
        ) {
            input = TextFieldValue()
            voiceInputError = false
            clearError()
            currentSessionArchived = false
            messages += AIChatMessage(AIMessageRole.User, text)
            isSending = true
            val conversation = messages.toList()
            scope.launch {
                try {
                    persistCurrentSessionSafely()
                    val response = service.reply(conversation)
                    messages += AIChatMessage(AIMessageRole.Assistant, response)
                    persistCurrentSessionSafely()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (error: Exception) {
                    showError(error)
                } finally {
                    isSending = false
                }
            }
        }
    }

    val downloadModel: () -> Unit = {
        if (backendStatus?.isDownloadable == true && !isDownloading) {
            isDownloading = true
            downloadProgress = null
            clearError()
            scope.launch {
                try {
                    backend.downloadModel().collect { progress ->
                        downloadProgress = progress
                    }
                    backendStatus = backend.availability()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (error: Exception) {
                    showError(error)
                } finally {
                    isDownloading = false
                }
            }
        }
    }

    val isAvailable =
        backendStatus?.isAvailable == true && !isSending && !isDownloading && !isStartingNewChat
    val isBackendAvailable = backendStatus?.isAvailable == true
    val showChatManagement =
        isBackendAvailable && (config.allowNewChat || effectiveHistoryStore != null)
    LaunchedEffect(focusRequestCount, isAvailable) {
        if (focusRequestCount > 0 && isAvailable) {
            focusRequester.requestFocus()
        }
    }
    val speechInput = AIPlatform.rememberSpeechInputController(
        prompt = stringResource(Res.string.ai_chat_voice_prompt),
        onResult = { recognizedText ->
            val current = input
            val start = current.selection.min.coerceIn(0, current.text.length)
            val end = current.selection.max.coerceIn(start, current.text.length)
            val before = current.text.substring(0, start)
            val after = current.text.substring(end)
            val insertion = buildString {
                if (before.isNotEmpty() && !before.last().isWhitespace()) append(' ')
                append(recognizedText)
                if (after.isEmpty() || !after.first().isWhitespace()) append(' ')
            }
            val cursor = start + insertion.length
            input = TextFieldValue(
                text = before + insertion + after,
                selection = TextRange(cursor),
            )
            voiceInputError = false
        },
        onUnavailable = { voiceInputError = true },
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
    ) {
        if (showChatManagement) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
            ) {
                if (config.allowNewChat) {
                    StyledTextButton(
                        onClick = ::startNewChat,
                        modifier = Modifier.weight(1f),
                        enabled = !isSending && !isStartingNewChat,
                        leadingIcon = Icons.Default.Add.toIconComposable(),
                    ) {
                        StyledText(stringResource(Res.string.ai_chat_new_chat))
                    }
                }
                if (effectiveHistoryStore != null) {
                    StyledIconButton(
                        onClick = { isHistoryVisible = !isHistoryVisible },
                        enabled = !isSending && !isStartingNewChat,
                        icon = Icons.Default.History.toIconComposable(),
                        contentDescription = stringResource(
                            if (isHistoryVisible) {
                                Res.string.ai_chat_hide_history
                            } else {
                                Res.string.ai_chat_show_history
                            }
                        ),
                    )
                    StyledOutlinedPopupDropdown(
                        items = AIChatHistoryFilter.entries,
                        selected = historyFilter,
                        onSelectionChange = { _, selected -> historyFilter = selected },
                        title = stringResource(Res.string.ai_chat_history_filter),
                        content = {
                            selection { selected ->
                                StyledText(
                                    text = selected?.label().orEmpty(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            item { filter, selected ->
                                StyledText(
                                    text = filter.label(),
                                    fontWeight = if (selected) FontWeight.SemiBold else null,
                                )
                            }
                        },
                    )
                }
            }
        }

        if (backendStatus?.isSupported == false) {
            StatusMessage(stringResource(Res.string.ai_chat_unsupported))
        }
        if (backendStatus == null && errorMessage == null) {
            StatusMessage(stringResource(Res.string.ai_chat_backend_checking))
        }
        if (backendStatus?.isDownloadable == true) {
            StatusMessage(stringResource(Res.string.ai_chat_model_not_ready))
        }
        if (isDownloading || backendStatus?.isDownloading == true) {
            StatusMessage(stringResource(Res.string.ai_chat_downloading))
        }
        errorMessage?.let { error ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
            ) {
                StatusMessage(stringResource(Res.string.ai_chat_error, error))
                errorDetails?.let { details ->
                    StyledOutlinedButton(
                        onClick = { isErrorDetailsVisible = !isErrorDetailsVisible },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StyledText(
                            stringResource(
                                if (isErrorDetailsVisible) {
                                    Res.string.ai_chat_hide_details
                                } else {
                                    Res.string.ai_chat_show_details
                                }
                            )
                        )
                    }
                    if (isErrorDetailsVisible) {
                        StyledSurface(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp),
                            color = StyledTheme.colorScheme.surfaceVariant,
                        ) {
                            SelectionContainer {
                                StyledText(
                                    text = details,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(StyledTheme.padding.medium),
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (voiceInputError) {
            StatusMessage(stringResource(Res.string.ai_chat_voice_unavailable))
        }

        if (showChatManagement) archiveFeedback?.let { feedback ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
            ) {
                StyledText(
                    text = stringResource(
                        if (feedback.isArchived) {
                            Res.string.ai_chat_archive_feedback
                        } else {
                            Res.string.ai_chat_restore_feedback
                        }
                    ),
                    modifier = Modifier.weight(1f),
                )
                if (config.allowArchiveChats) {
                    StyledTextButton(
                        onClick = {
                            archiveFeedback?.let { currentFeedback ->
                                runHistoryAction { store ->
                                    store.setArchived(
                                        currentFeedback.sessionId,
                                        currentFeedback.wasArchived,
                                    )
                                    if (currentSessionId == currentFeedback.sessionId) {
                                        currentSessionArchived = currentFeedback.wasArchived
                                    }
                                    archiveFeedback = null
                                }
                            }
                        },
                    ) {
                        StyledText(stringResource(Res.string.ai_chat_undo))
                    }
                }
            }
        }

        if (showChatManagement && effectiveHistoryStore != null && isHistoryVisible) {
            AIChatHistoryPanel(
                modifier = Modifier.weight(0.4f).fillMaxWidth(),
                sessions = historySessions,
                filter = historyFilter,
                selectedSessionId = currentSessionId,
                enabled = !isSending && !isStartingNewChat,
                onNewChat = ::startNewChat,
                allowNewChat = config.allowNewChat,
                onSelect = ::openSession,
                onRename = { session ->
                    sessionToRename = session
                    renameValue = TextFieldValue(session.title)
                    renameDialogState.show()
                },
                allowArchiveChats = config.allowArchiveChats,
                onArchive = { session ->
                    val wasArchived = session.archived
                    runHistoryAction { store ->
                        store.setArchived(session.id, !wasArchived)
                        if (session.id == currentSessionId) {
                            currentSessionArchived = !wasArchived
                        }
                        archiveFeedback = AIChatArchiveFeedback(
                            sessionId = session.id,
                            wasArchived = wasArchived,
                            isArchived = !wasArchived,
                        )
                    }
                },
                allowDeleteChats = config.allowDeleteChats,
                onDelete = { session ->
                    sessionToDelete = session
                    deleteDialogState.show()
                },
            )
        }

        ChatMessages(
            modifier = Modifier
                .weight(
                    if (showChatManagement && effectiveHistoryStore != null && isHistoryVisible) {
                        0.6f
                    } else {
                        1f
                    }
                )
                .fillMaxWidth(),
            listState = listState,
            messages = messages,
            isSending = isSending,
        )

        StyledInput(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            enabled = isAvailable,
            singleLine = true,
            placeholder = { StyledText(stringResource(Res.string.ai_chat_prompt)) },
            trailingIcon = {
                Row(horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small)) {
                    if (speechInput.isAvailable) {
                        StyledInputAction(
                            icon = Icons.Default.Mic.toIconComposable(),
                            onClick = {
                                voiceInputError = false
                                speechInput.start()
                            },
                            enabled = isAvailable,
                            contentDescription = stringResource(Res.string.ai_chat_voice_input),
                        )
                    }
                    StyledInputAction(
                        icon = Icons.AutoMirrored.Filled.Send.toIconComposable(),
                        onClick = { sendMessage(input.text) },
                        enabled = isAvailable && input.text.isNotBlank(),
                        contentDescription = stringResource(Res.string.ai_chat_send),
                    )
                }
            }
        )
    }

    StyledDialog(
        state = settingsDialogState,
        title = { StyledText(stringResource(Res.string.ai_chat_settings)) },
    ) { dialogPadding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(dialogPadding),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
        ) {
            StyledText(
                text = stringResource(Res.string.ai_chat_backend_status),
                fontWeight = FontWeight.SemiBold,
            )
            val statusText = when {
                backendStatus == null && errorMessage != null ->
                    stringResource(Res.string.ai_chat_error, errorMessage.orEmpty())
                backendStatus == null -> stringResource(Res.string.ai_chat_backend_checking)
                backendStatus?.isSupported == false -> stringResource(Res.string.ai_chat_unsupported)
                backendStatus?.isAvailable == true -> stringResource(Res.string.ai_chat_backend_available)
                backendStatus?.isDownloading == true -> stringResource(Res.string.ai_chat_downloading)
                else -> stringResource(Res.string.ai_chat_model_not_ready)
            }
            StatusMessage(statusText)
            if (backendStatus?.isDownloadable == true) {
                StyledOutlinedButton(
                    onClick = downloadModel,
                    enabled = !isDownloading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StyledText(stringResource(Res.string.ai_chat_download_model))
                }
            }
            if (isDownloading || backendStatus?.isDownloading == true) {
                StyledLinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    progress = downloadProgress?.fraction,
                )
                downloadProgress?.let { progress ->
                    val progressText = progress.fraction
                        ?.let { "${(it * 100).toInt()}%" }
                        ?: progress.downloadedBytes?.let(::formatByteCount)
                    progressText?.let {
                        StyledText(stringResource(Res.string.ai_chat_downloaded_bytes, it))
                    }
                }
            }
        }
    }

    StyledDialog(
        state = renameDialogState,
        title = { StyledText(stringResource(Res.string.ai_chat_rename)) },
    ) { dialogPadding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(dialogPadding),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
        ) {
            StyledInput(
                value = renameValue,
                onValueChange = { renameValue = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { StyledText(stringResource(Res.string.ai_chat_rename_prompt)) },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StyledTextButton(onClick = renameDialogState::dismiss) {
                    StyledText(stringResource(Res.string.ai_chat_cancel))
                }
                StyledButton(
                    onClick = {
                        val session = sessionToRename
                        val newTitle = renameValue.text.trim()
                        if (session != null && newTitle.isNotEmpty()) {
                            runHistoryAction { store ->
                                store.save(session.copy(title = newTitle))
                                if (session.id == currentSessionId) {
                                    currentSessionTitle = newTitle
                                }
                                renameDialogState.dismiss()
                                sessionToRename = null
                            }
                        }
                    },
                    enabled = renameValue.text.isNotBlank(),
                ) {
                    StyledText(stringResource(Res.string.ai_chat_rename_save))
                }
            }
        }
    }

    StyledDialog(
        state = deleteDialogState,
        title = { StyledText(stringResource(Res.string.ai_chat_delete)) },
    ) { dialogPadding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(dialogPadding),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.medium),
        ) {
            sessionToDelete?.let { session ->
                StyledText(
                    stringResource(Res.string.ai_chat_delete_confirmation, session.title)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StyledTextButton(onClick = deleteDialogState::dismiss) {
                    StyledText(stringResource(Res.string.ai_chat_cancel))
                }
                StyledOutlinedButton(
                    onClick = {
                        if (config.allowDeleteChats) sessionToDelete?.let { session ->
                            runHistoryAction { store ->
                                store.delete(session.id)
                                if (currentSessionId == session.id) {
                                    resetConversation()
                                }
                                sessionToDelete = null
                                deleteDialogState.dismiss()
                            }
                        }
                    },
                    enabled = config.allowDeleteChats && sessionToDelete != null,
                ) {
                    StyledText(stringResource(Res.string.ai_chat_delete_permanently))
                }
            }
        }
    }
}

@Composable
private fun ChatMessages(
    modifier: Modifier,
    listState: androidx.compose.foundation.lazy.LazyListState,
    messages: List<AIChatMessage>,
    isSending: Boolean,
) {
    if (messages.isEmpty() && !isSending) {
        Column(modifier = modifier) {}
    } else {
        StyledLazyColumn(
            modifier = modifier,
            state = listState,
            contentPadding = PaddingValues(vertical = StyledTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
        ) {
            items(messages.size) { index ->
                ChatMessageBubble(messages[index])
            }
            if (isSending) {
                item {
                    ChatMessageBubble(
                        AIChatMessage(
                            role = AIMessageRole.Assistant,
                            content = stringResource(Res.string.ai_chat_sending),
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AIChatHistoryPanel(
    modifier: Modifier,
    sessions: List<AIChatSession>,
    filter: AIChatHistoryFilter,
    selectedSessionId: String?,
    enabled: Boolean,
    onNewChat: () -> Unit,
    allowNewChat: Boolean,
    onSelect: (AIChatSession) -> Unit,
    onRename: (AIChatSession) -> Unit,
    allowArchiveChats: Boolean,
    onArchive: (AIChatSession) -> Unit,
    allowDeleteChats: Boolean,
    onDelete: (AIChatSession) -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
        ) {
            StyledText(
                stringResource(Res.string.ai_chat_history),
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
            )
        }
        if (sessions.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StyledText(
                    stringResource(
                        when (filter) {
                            AIChatHistoryFilter.All -> Res.string.ai_chat_no_history
                            AIChatHistoryFilter.Active -> Res.string.ai_chat_no_active_chats
                            AIChatHistoryFilter.Archived -> Res.string.ai_chat_no_archived_chats
                        }
                    )
                )
                if (allowNewChat && filter != AIChatHistoryFilter.Archived) {
                    StyledOutlinedButton(
                        onClick = onNewChat,
                        enabled = enabled,
                        leadingIcon = Icons.Default.Add.toIconComposable(),
                    ) {
                        StyledText(stringResource(Res.string.ai_chat_new_chat))
                    }
                }
            }
        } else {
            StyledLazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
            ) {
                items(sessions.size) { index ->
                    val session = sessions[index]
                    val isSelected = session.id == selectedSessionId
                    StyledListItem(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (isSelected) {
                            StyledTheme.colorScheme.primarySurface
                        } else {
                            Color.Unspecified
                        },
                        headline = {
                            StyledText(
                                text = session.title,
                                fontWeight = if (isSelected) FontWeight.SemiBold else null,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        onClick = { onSelect(session) },
                        enabled = enabled,
                        supporting = {
                            StyledText(
                                text = session.messages.lastOrNull()?.content.orEmpty()
                                    .lineSequence()
                                    .firstOrNull()
                                    .orEmpty(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leading = {
                            StyledIcon(
                                icon = (
                                    if (session.archived) {
                                        Icons.Default.Archive
                                    } else {
                                        Icons.Default.ChatBubbleOutline
                                    }
                                ).toIconComposable(),
                                contentDescription = null,
                            )
                        },
                        actions = {
                            StyledPopupIconButtonMenu(
                                icon = Icons.Default.MoreVert.toIconComposable(),
                                contentDescription = stringResource(
                                    Res.string.ai_chat_more_options
                                ),
                                enabled = enabled,
                                menu = {
                                    item(
                                        text = stringResource(Res.string.ai_chat_rename),
                                        onClick = { onRename(session) },
                                    )
                                    if (allowArchiveChats) {
                                        item(
                                            text = stringResource(
                                                if (session.archived) {
                                                    Res.string.ai_chat_restore
                                                } else {
                                                    Res.string.ai_chat_archive
                                                }
                                            ),
                                            leadingIcon = {
                                                StyledIcon(
                                                    icon = (
                                                        if (session.archived) {
                                                            Icons.Default.Unarchive
                                                        } else {
                                                            Icons.Default.Archive
                                                        }
                                                    ).toIconComposable(),
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = { onArchive(session) },
                                        )
                                    }
                                    if (allowDeleteChats) {
                                        if (allowArchiveChats) divider()
                                        item(
                                            text = stringResource(Res.string.ai_chat_delete),
                                            leadingIcon = {
                                                StyledIcon(
                                                    icon = Icons.Default.Delete.toIconComposable(),
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = { onDelete(session) },
                                        )
                                    }
                                },
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AIChatHistoryFilter.label(): String = stringResource(
    when (this) {
        AIChatHistoryFilter.All -> Res.string.ai_chat_all_chats
        AIChatHistoryFilter.Active -> Res.string.ai_chat_active_chats
        AIChatHistoryFilter.Archived -> Res.string.ai_chat_archived_chats
    }
)

@Composable
private fun ChatMessageBubble(message: AIChatMessage) {
    val isUser = message.role == AIMessageRole.User
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        StyledSurface(
            modifier = Modifier.fillMaxWidth(0.9f),
            color = if (isUser) {
                StyledTheme.colorScheme.primarySurface
            } else {
                StyledTheme.colorScheme.surfaceVariant
            },
        ) {
            Column(
                modifier = Modifier.padding(StyledTheme.padding.medium),
                verticalArrangement = Arrangement.spacedBy(StyledTheme.spacing.small),
            ) {
                val label = when (message.role) {
                    AIMessageRole.User -> stringResource(Res.string.ai_chat_you)
                    AIMessageRole.Assistant, AIMessageRole.ActionResult ->
                        stringResource(Res.string.ai_chat_assistant)
                }
                StyledText(label)
                StyledText(message.content)
            }
        }
    }
}

@Composable
private fun StatusMessage(message: String) {
    StyledSurface(
        modifier = Modifier.fillMaxWidth(),
        color = StyledTheme.colorScheme.surfaceVariant,
    ) {
        StyledText(
            text = message,
            modifier = Modifier.padding(StyledTheme.padding.medium),
        )
    }
}

private fun createAIChatSessionId(): String =
    Random.nextBytes(16).joinToString(separator = "") { byte ->
        byte.toUByte().toString(radix = 16).padStart(2, '0')
    }

private fun formatByteCount(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "${bytes / (1024L * 1024L)} MB"
    bytes >= 1024L -> "${bytes / 1024L} KB"
    else -> "$bytes B"
}

private enum class AIChatHistoryFilter {
    All,
    Active,
    Archived,
}

private data class AIChatArchiveFeedback(
    val sessionId: String,
    val wasArchived: Boolean,
    val isArchived: Boolean,
)

private const val MAX_SESSION_TITLE_LENGTH = 72
