package com.quran.arabic.bangla.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Manages a user-selected persistent folder on phone storage (via Android SAF,
 * zero broad storage permissions) so app backups survive Clear Cache, Clear Data,
 * and even full Uninstall + Reinstall.
 */
object DataSafetyManager {
    private const val PREFS_NAME = "quran_data_safety"
    private const val KEY_TREE_URI = "backup_tree_uri"
    private const val KEY_LAST_SYNC_MS = "last_backup_sync_ms"
    private const val BACKUP_FILE_NAME = "quran_auto_backup.json"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveBackupFolder(context: Context, treeUri: Uri): Result<String> = runCatching {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        context.contentResolver.takePersistableUriPermission(treeUri, flags)
        prefs(context).edit().putString(KEY_TREE_URI, treeUri.toString()).commit()
        getFolderDisplayName(treeUri)
    }

    fun getBackupFolderUri(context: Context): Uri? {
        val raw = prefs(context).getString(KEY_TREE_URI, null) ?: return null
        return runCatching { Uri.parse(raw) }.getOrNull()
    }

    fun getLastBackupTimestampMs(context: Context): Long =
        prefs(context).getLong(KEY_LAST_SYNC_MS, 0L)

    fun getLastBackupLabel(context: Context): String {
        val ts = getLastBackupTimestampMs(context)
        if (ts <= 0L) return "এখনো সিঙ্ক হয়নি"
        val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        return fmt.format(Date(ts))
    }

    fun getFolderDisplayName(uri: Uri?): String {
        if (uri == null) return "নির্বাচন করা হয়নি"
        val docId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull() ?: return "সংরক্ষিত ফোল্ডার"
        return docId.substringAfter(":").ifBlank { "Internal Storage" }
    }

    private fun findExistingBackupDocUri(context: Context, treeUri: Uri): Uri? {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        )
        return context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val name = cursor.getString(1)
                if (name == BACKUP_FILE_NAME) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                }
            }
            null
        }
    }

    /** Writes/updates `quran_auto_backup.json` inside the user's chosen phone folder. */
    fun syncBackupToFolder(context: Context, prefsStore: PreferencesStore): Result<String> = runCatching {
        val treeUri = getBackupFolderUri(context) ?: error("প্রথমে একটি ব্যাকআপ ফোল্ডার নির্বাচন করুন")
        val targetDocUri = findExistingBackupDocUri(context, treeUri) ?: run {
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            DocumentsContract.createDocument(
                context.contentResolver,
                parentDocUri,
                "application/json",
                BACKUP_FILE_NAME
            ) ?: error("ব্যাকআপ ফাইল তৈরি করা যায়নি")
        }
        val res = BackupManager.exportToUri(context, targetDocUri, prefsStore)
        if (res.isSuccess) {
            prefs(context).edit().putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis()).commit()
        }
        res.getOrThrow()
    }

    /** Auto-sync helper called silently whenever user changes important data. */
    fun syncSilentlyIfConfigured(context: Context, prefsStore: PreferencesStore) {
        if (getBackupFolderUri(context) == null) return
        runCatching { syncBackupToFolder(context, prefsStore) }
    }

    /** Restores `quran_auto_backup.json` from any user-selected backup folder (works after reinstall!). */
    fun restoreFromFolder(context: Context, treeUri: Uri, prefsStore: PreferencesStore): Result<String> = runCatching {
        val existing = findExistingBackupDocUri(context, treeUri)
            ?: error("এই ফোল্ডারে '$BACKUP_FILE_NAME' পাওয়া যায়নি")
        BackupManager.importFromUri(context, existing, prefsStore).getOrThrow()
    }
}
