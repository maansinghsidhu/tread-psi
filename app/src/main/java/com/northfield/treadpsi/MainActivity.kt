package com.northfield.treadpsi

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.treadpsi.ui.SyncProEvent
import com.northfield.treadpsi.ui.TreadPsiAppRoot
import com.northfield.treadpsi.ui.TreadPsiViewModel
import com.northfield.treadpsi.ui.UiEffect
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: TreadPsiViewModel by viewModels()

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.onSyncProEvent(SyncProEvent.AnalyzePhoto(uri))
        }
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.onSyncProEvent(SyncProEvent.ImportJsonBackup(uri))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShortcutIntent(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is UiEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
                        is UiEffect.ShareCsv -> shareTextFile(effect.csvContent, effect.fileName, "text/csv")
                        is UiEffect.ShareJsonBackup -> shareTextFile(
                            effect.jsonContent,
                            effect.fileName,
                            "application/json",
                        )
                        is UiEffect.SharePdfFile -> shareFile(effect.file, "application/pdf")
                    }
                }
            }

            TreadPsiAppRoot(
                state = state,
                snackbarHostState = snackbarHostState,
                viewModel = viewModel,
                onLaunchPhotoPicker = {
                    pickPhotoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onLaunchBackupImportPicker = {
                    importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        if (intent?.action == ACTION_QUICK_RIDE) {
            viewModel.openQuickRideShortcut()
        }
    }

    private fun shareTextFile(content: String, fileName: String, mimeType: String) {
        val outDir = File(cacheDir, "exports").apply { mkdirs() }
        val file = File(outDir, fileName)
        file.writeText(content)
        shareFile(file, mimeType)
    }

    private fun shareFile(file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, file.name))
    }

    companion object {
        const val ACTION_QUICK_RIDE = "com.northfield.treadpsi.ACTION_QUICK_RIDE"
    }
}
