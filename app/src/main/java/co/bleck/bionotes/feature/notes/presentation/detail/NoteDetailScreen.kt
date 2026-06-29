package co.bleck.bionotes.feature.notes.presentation.detail

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.bleck.bionotes.R
import co.bleck.bionotes.core.testing.BionotesTestTags
import co.bleck.bionotes.feature.security.data.BiometricPromptLauncher
import co.bleck.bionotes.feature.security.domain.model.BiometricAuthResult
import coil.compose.AsyncImage
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: NoteDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val selectedImageUri = uiState.selectedImageUri?.let(Uri::parse)
    var drawingBytes by remember { mutableStateOf<ByteArray?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            val imageBytes = uri?.let { selected ->
                context.contentResolver.openInputStream(selected)?.use { it.readBytes() }
            }
            viewModel.onImagePicked(uri?.toString(), imageBytes)
        }
    )

    LaunchedEffect(Unit) {
        viewModel.events.collect { onNavigateBack() }
    }

    LaunchedEffect(Unit) {
        viewModel.biometricEffects.collect { effect ->
            when (effect) {
                is BiometricAuthEffect.ShowPrompt -> {
                    if (activity == null) {
                        viewModel.onBiometricResult(
                            purpose = effect.purpose,
                            result = BiometricAuthResult.Unavailable,
                            navigateBackOnCancel = effect.navigateBackOnCancel
                        )
                        return@collect
                    }
                    BiometricPromptLauncher.show(
                        activity = activity,
                        title = context.getString(effect.titleRes),
                        subtitle = context.getString(effect.subtitleRes),
                        negativeButtonText = context.getString(R.string.cancel)
                    ) { result ->
                        viewModel.onBiometricResult(
                            purpose = effect.purpose,
                            result = result,
                            navigateBackOnCancel = effect.navigateBackOnCancel
                        )
                    }
                }
                BiometricAuthEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.isNew) {
                            stringResource(R.string.new_note)
                        } else {
                            stringResource(R.string.edit_note)
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = viewModel::onFavoriteToggle,
                        modifier = Modifier.testTag(BionotesTestTags.NoteFavoriteButton)
                    ) {
                        Icon(
                            imageVector = if (uiState.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = stringResource(
                                if (uiState.isFavorite) R.string.unfavorite_note else R.string.favorite_note
                            )
                        )
                    }
                    IconButton(onClick = viewModel::onProtectionToggleRequested) {
                        Icon(
                            imageVector = if (uiState.isProtected) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = stringResource(
                                if (uiState.isProtected) R.string.disable_protection else R.string.protect_note
                            )
                        )
                    }
                    if (!uiState.isNew) {
                        IconButton(onClick = viewModel::onDelete) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.delete_note)
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.onSave(drawingBytes) },
                        enabled = uiState.canSave,
                        modifier = Modifier.testTag(BionotesTestTags.NoteSaveButton)
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = stringResource(R.string.save_note))
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text(stringResource(R.string.title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(BionotesTestTags.NoteTitleField)
                )
                OutlinedTextField(
                    value = uiState.content,
                    onValueChange = viewModel::onContentChange,
                    label = { Text(stringResource(R.string.content)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                        .testTag(BionotesTestTags.NoteContentField),
                    minLines = 8
                )

                SwitchRow(
                    modifier = Modifier.padding(top = 16.dp),
                    title = stringResource(R.string.add_drawing),
                    checked = uiState.includeDrawing,
                    onCheckedChange = viewModel::onIncludeDrawingChange
                )

                if (uiState.includeDrawing) {
                    if (uiState.drawingPath != null && drawingBytes == null) {
                        val drawingModel = uiState.drawingPath?.let { File(context.filesDir, it) }
                        AsyncImage(
                            model = drawingModel,
                            contentDescription = stringResource(R.string.current_drawing),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .fillMaxWidth()
                                .size(200.dp)
                        )
                        Text(
                            text = stringResource(R.string.draw_to_replace),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    DrawingCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        onDrawingBytesChanged = { drawingBytes = it }
                    )
                }

                SwitchRow(
                    modifier = Modifier.padding(top = 16.dp),
                    title = stringResource(R.string.attach_image),
                    checked = uiState.includeImage,
                    onCheckedChange = viewModel::onIncludeImageChange
                )

                if (uiState.includeImage) {
                    Button(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                        Text(stringResource(R.string.choose_image), modifier = Modifier.padding(start = 8.dp))
                    }

                    val imageModel = selectedImageUri
                        ?: uiState.imagePath?.let { File(context.filesDir, it) }
                    if (imageModel != null) {
                        AsyncImage(
                            model = imageModel,
                            contentDescription = stringResource(R.string.attached_image),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .fillMaxWidth()
                                .size(220.dp)
                        )
                    }
                }
            }

            if (!uiState.isNew && uiState.isProtected && !uiState.isBiometricUnlocked) {
                BiometricLockOverlay(
                    messageRes = uiState.biometricMessageRes,
                    onRetry = viewModel::onUnlockRequested
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    modifier: Modifier = Modifier,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(text = title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private tailrec fun Context.findActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
