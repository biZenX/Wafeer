package com.wafeer.app.data.csv

import android.content.Context
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.wafeer.app.presentation.util.ErrorLogRecorder
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import java.security.DigestInputStream
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException

@HiltWorker
class CsvImportWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val csvService: WafeerCsvService,
    private val errorLogRecorder: ErrorLogRecorder,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val uriString = inputData.getString(KEY_INPUT_URI) ?: return Result.failure(
            Data.Builder().putString(KEY_ERROR, "Missing input URI").build()
        )

        // Existing queued jobs may predate preview verification; new jobs always include a hash.
        val expectedHash = inputData.getString(KEY_EXPECTED_SHA256)
        return runCatching {
            val snapshot = File.createTempFile("csv-import-", ".tmp", applicationContext.cacheDir)
            try {
                val digest = MessageDigest.getInstance("SHA-256")
                val input = applicationContext.contentResolver.openInputStream(uriString.toUri())
                    ?: error("Unable to open CSV stream")
                DigestInputStream(input, digest).use { source ->
                    snapshot.outputStream().use { output -> source.copyTo(output) }
                }
                check(expectedHash == null || expectedHash == digest.hexDigest()) {
                    "CSV file changed after preview; select and review it again"
                }
                val result = snapshot.inputStream().use { csvService.importTransactions(it) }
                Result.success(
                    Data.Builder()
                        .putInt(KEY_IMPORTED, result.imported)
                        .putInt(KEY_DISCARDED, result.discarded)
                        .putString(KEY_ERROR, result.errors.joinToString("\n"))
                        .build()
                )
            } finally {
                snapshot.delete()
            }
        }.getOrElse {
            if (it is CancellationException) throw it
            errorLogRecorder.record("CsvImportWorker.doWork", it)
            Result.failure(
                Data.Builder().putString(KEY_ERROR, it.message ?: "Import failed").build()
            )
        }
    }

    companion object {
        const val KEY_INPUT_URI = "input_uri"
        const val KEY_EXPECTED_SHA256 = "expected_sha256"
        const val KEY_IMPORTED = "imported_count"
        const val KEY_DISCARDED = "discarded_count"
        const val KEY_ERROR = "import_error"
    }
}
