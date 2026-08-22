package com.mingzhiyuzi.awai.main.draft

import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ActivityPostDraftBinding
import com.mingzhiyuzi.awai.main.draft.provider.DraftContract
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.cancellation.CancellationException

class PostDraftActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostDraftBinding

    private var currentDraftUri: Uri? = null

    private val draftContentObserver = object : ContentObserver(
        Handler(Looper.getMainLooper())
    ) {

        override fun onChange(
            selfChange: Boolean,
            uri: Uri?
        ) {
            super.onChange(selfChange, uri)
            refreshDraftCount()
        }

    }

    companion object {
        private const val STATE_CURRENT_DRAFT_URI =
            "state_current_draft_uri"
    }

    override fun onStart() {
        super.onStart()
        contentResolver.registerContentObserver(
            DraftContract.POST_DRAFTS_URI,
            true,
            draftContentObserver
        )

        refreshDraftCount()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPostDraftBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(
            binding.main
        ) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        currentDraftUri = savedInstanceState?.let { state ->
            BundleCompat.getParcelable(
                state,
                STATE_CURRENT_DRAFT_URI,
                Uri::class.java
            )
        }

        updateDraftActionButtonsState()

        initListeners()

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        currentDraftUri?.let { uri ->
            outState.putParcelable(
                STATE_CURRENT_DRAFT_URI,
                uri
            )
        }

    }

    override fun onStop() {
        contentResolver.unregisterContentObserver(
            draftContentObserver
        )
        super.onStop()
    }

    private fun initListeners() {
        binding.saveDraftButton.setOnClickListener {
            saveDraft()
        }


        binding.deleteCurrentDraftButton.setOnClickListener {
            deleteCurrentDraft()
        }

        binding.shareCurrentDraftButton.setOnClickListener {
            shareCurrentDraft()
        }
    }

    private fun saveDraft() {

        val content = binding.draftContentEditText.text?.toString()?.trim().orEmpty()

        if (content.isEmpty()) {
            binding.postDraftContentInputLayout.error = getString(
                R.string.post_draft_content_required
            )
            return
        }

        binding.postDraftContentInputLayout.error = null
        binding.saveDraftButton.isEnabled = false
        binding.deleteCurrentDraftButton.isEnabled = false
        binding.shareCurrentDraftButton.isEnabled = false

        val values = ContentValues().apply {
            put(DraftContract.COLUMN_CONTENT, content)
            put(
                DraftContract.COLUMN_UPDATED_AT_MILLIS,
                System.currentTimeMillis()
            )
        }

        val existingDraftUri = currentDraftUri

        lifecycleScope.launch {

            try {
                val savedUri = withContext(Dispatchers.IO) {
                    if (existingDraftUri == null) {
                        requireNotNull(
                            contentResolver.insert(
                                DraftContract.POST_DRAFTS_URI,
                                values
                            )
                        ) {
                            "Provider 未返回新增草稿的 URI"
                        }
                    } else {
                        val updatedCount = contentResolver.update(
                            existingDraftUri,
                            values,
                            null,
                            null
                        )

                        check(updatedCount == 1) {
                            "草稿更新失败，受影响行数：$updatedCount"
                        }

                        existingDraftUri
                    }
                }

                currentDraftUri = savedUri


                val savedContent = withContext(Dispatchers.IO) {
                    queryDraftContent(savedUri)
                }

                binding.draftSaveStateText.text = getString(
                    R.string.post_draft_save_success,
                    savedUri.lastPathSegment,
                    savedContent ?: getString(R.string.post_draft_readback_empty)
                )

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                binding.draftSaveStateText.text = getString(
                    R.string.post_draft_save_failure
                )
            } finally {
                binding.saveDraftButton.isEnabled = true
                updateDraftActionButtonsState()
            }

        }

    }

    private fun deleteCurrentDraft() {
        val draftUri = currentDraftUri ?: return

        binding.saveDraftButton.isEnabled = false
        binding.deleteCurrentDraftButton.isEnabled = false
        binding.shareCurrentDraftButton.isEnabled = false

        lifecycleScope.launch {

            try {
                val deletedCount = withContext(Dispatchers.IO) {
                    contentResolver.delete(
                        draftUri,
                        null,
                        null
                    )
                }

                check(deletedCount == 1) {
                    "草稿删除失败，受影响行数：$deletedCount"
                }

                currentDraftUri = null
                binding.draftContentEditText.text?.clear()

                binding.draftSaveStateText.text = getString(
                    R.string.post_draft_delete_success
                )

            } catch (exception: Exception) {
                if (exception is CancellationException) {
                    throw exception
                }

                binding.draftSaveStateText.text = getString(
                    R.string.post_draft_delete_failure
                )
            } finally {
                binding.saveDraftButton.isEnabled = true
                updateDraftActionButtonsState()
            }


        }

    }

    private fun refreshDraftCount() {
        lifecycleScope.launch {
            val draftCount = withContext(Dispatchers.IO) {
                queryDraftCount()
            }

            binding.draftCountText.text = getString(
                R.string.post_draft_count,
                draftCount
            )
        }
    }

    private fun queryDraftCount(): Int {

        return contentResolver.query(
            DraftContract.POST_DRAFTS_URI,
            arrayOf(DraftContract.COLUMN_ID),
            null,
            null,
            null
        )?.use { cursor ->
            cursor.count
        } ?: 0

    }

    private fun queryDraftContent(uri: Uri): String? {

        return contentResolver.query(
            uri,
            arrayOf(DraftContract.COLUMN_CONTENT),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {
                val contentColumnIndex = cursor.getColumnIndexOrThrow(
                    DraftContract.COLUMN_CONTENT
                )
                cursor.getString(contentColumnIndex)
            } else {
                null
            }

        }

    }

    private fun updateDraftActionButtonsState() {
        val hasCurrentDraft = currentDraftUri != null

        binding.deleteCurrentDraftButton.isEnabled = hasCurrentDraft
        binding.shareCurrentDraftButton.isEnabled = hasCurrentDraft
    }

    // region 分享
    private fun shareCurrentDraft() {

        val draftUri = currentDraftUri ?: return

        binding.saveDraftButton.isEnabled = false
        binding.deleteCurrentDraftButton.isEnabled = false
        binding.shareCurrentDraftButton.isEnabled = false

        lifecycleScope.launch {

            try {
                val fileUri = withContext(Dispatchers.IO) {
                    exportDraftToCache(draftUri)
                }

                /**
                 * 通过系统分享面板，将导出的草稿文本文件交给其他应用。
                 */
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, fileUri)
                    clipData = ClipData.newRawUri(
                        "post_draft",
                        fileUri
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                startActivity(
                    Intent.createChooser(
                        shareIntent,
                        getString(R.string.post_draft_share_chooser_title)
                    )
                )

            }catch (exception: Exception) {
                if (exception is CancellationException) {
                    throw exception
                }

                binding.draftSaveStateText.text = getString(
                    R.string.post_draft_share_failure
                )
            } finally {
                binding.saveDraftButton.isEnabled = true
                updateDraftActionButtonsState()
            }

        }

    }


    private fun exportDraftToCache(
        draftUri: Uri
    ): Uri  {
        val draftContent = requireNotNull(
            queryDraftContent(draftUri)
        ) {
            "未找到要分享的草稿正文"
        }

        val exportDirectory = File(
            cacheDir,
            "post_draft_exports"
        )

        if (!exportDirectory.exists() && !exportDirectory.mkdirs()) {
            error("无法创建草稿导出目录")
        }

        val exportFile = File(
            exportDirectory,
            "post_draft_${draftUri.lastPathSegment}.txt"
        )

        exportFile.writeText(
            draftContent,
            Charsets.UTF_8
        )

        return FileProvider.getUriForFile(
            this,
            "$packageName.draftfiles",
            exportFile
        )

    }

    // endregion

}