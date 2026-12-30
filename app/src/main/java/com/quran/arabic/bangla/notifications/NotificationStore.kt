package com.quran.arabic.bangla.notifications

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * Persistent local inbox store for FCM custom announcements, app update notices,
 * and daily ayah reminders. Supports individual delete and clear-all.
 */
object NotificationStoreHolder {
    @Volatile
    private var instance: NotificationStore? = null

    fun get(context: Context): NotificationStore =
        instance ?: synchronized(this) {
            instance ?: NotificationStore(context.applicationContext).also { instance = it }
        }
}

class NotificationStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("quran_notifications_inbox", Context.MODE_PRIVATE)

    private val _items = MutableStateFlow(loadAll())
    val items: StateFlow<List<InboxNotification>> = _items.asStateFlow()

    private val _unreadCount = MutableStateFlow(_items.value.count { !it.isRead })
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private fun loadAll(): List<InboxNotification> {
        val raw = prefs.getString("items", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            var removedLegacy = false
            val loaded = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val rawType = obj.optString("type", "")
                    val rawId = obj.optString("id", "")
                    if (rawType == "thursday_humanity" || rawId.startsWith("thursday_")) {
                        removedLegacy = true
                        continue
                    }
                    add(InboxNotification.fromJson(obj))
                }
            }.sortedByDescending { it.timestampMs }
            if (removedLegacy) {
                val cleanArr = JSONArray()
                loaded.forEach { cleanArr.put(it.toJson()) }
                prefs.edit()
                    .putString("items", cleanArr.toString())
                    .remove("last_thursday_week_key")
                    .apply()
            }
            loaded
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    private fun persist(list: List<InboxNotification>) {
        val trimmed = list.sortedByDescending { it.timestampMs }.take(100)
        val arr = JSONArray()
        trimmed.forEach { arr.put(it.toJson()) }
        // commit() guarantees write reaches disk before background FCM service returns
        prefs.edit().putString("items", arr.toString()).commit()
        _items.value = trimmed
        _unreadCount.value = trimmed.count { !it.isRead }
    }

    @Synchronized
    fun add(notification: InboxNotification) {
        val current = _items.value.toMutableList()
        // Avoid duplicates by ID
        if (current.any { it.id == notification.id }) return
        current.add(0, notification)
        persist(current)
    }

    @Synchronized
    fun markAllRead() {
        val updated = _items.value.map { if (it.isRead) it else it.copy(isRead = true) }
        persist(updated)
    }

    @Synchronized
    fun markRead(id: String) {
        val updated = _items.value.map { if (it.id == id) it.copy(isRead = true) else it }
        persist(updated)
    }

    @Synchronized
    fun deleteById(id: String) {
        persist(_items.value.filterNot { it.id == id })
    }

    @Synchronized
    fun clearAll() {
        persist(emptyList())
    }

    fun getLastNotifiedUpdateVersion(): String =
        prefs.getString("last_notified_update_ver", "") ?: ""

    fun setLastNotifiedUpdateVersion(version: String) {
        prefs.edit().putString("last_notified_update_ver", version).apply()
    }
}
