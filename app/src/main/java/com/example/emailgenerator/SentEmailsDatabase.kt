package com.example.emailgenerator

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

class SentEmailsDatabase(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "sent_emails_db", 
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_SENT_EMAILS = "sent_emails"
    }
    
    // Получить все отправленные email
    fun getSentEmails(): Set<String> {
        val json = prefs.getString(KEY_SENT_EMAILS, "[]") ?: "[]"
        return try {
            val jsonArray = JSONArray(json)
            val emails = mutableSetOf<String>()
            for (i in 0 until jsonArray.length()) {
                emails.add(jsonArray.getString(i))
            }
            emails
        } catch (e: Exception) {
            emptySet()
        }
    }
    
    // Добавить email в базу отправленных
    fun addSentEmail(email: String) {
        val sent = getSentEmails().toMutableSet()
        sent.add(email)
        saveEmails(sent)
    }
    
    // Добавить список email в базу отправленных
    fun addSentEmails(emails: List<String>) {
        val sent = getSentEmails().toMutableSet()
        sent.addAll(emails)
        saveEmails(sent)
    }
    
    // Проверить, был ли отправлен email
    fun isEmailSent(email: String): Boolean {
        return email in getSentEmails()
    }
    
    // Очистить базу
    fun clear() {
        prefs.edit().remove(KEY_SENT_EMAILS).apply()
    }
    
    private fun saveEmails(emails: Set<String>) {
        val jsonArray = JSONArray()
        emails.forEach { jsonArray.put(it) }
        prefs.edit().putString(KEY_SENT_EMAILS, jsonArray.toString()).apply()
    }
}
