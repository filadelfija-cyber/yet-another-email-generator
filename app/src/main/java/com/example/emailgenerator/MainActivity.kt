package com.example.emailgenerator

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.text.method.ScrollingMovementMethod
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileWriter

class MainActivity : AppCompatActivity() {
    private lateinit var etSubject: EditText
    private lateinit var etBody: EditText
    private lateinit var tvResult: TextView
    private lateinit var btnGenerate: Button
    private lateinit var btnSave: Button
    private lateinit var btnSend: Button
    private lateinit var btnPaste: Button
    private lateinit var btnClearSent: Button
    private lateinit var tvSentCount: TextView
    
    private var generatedEmails: List<String> = emptyList()
    private val generator = EmailGenerator()
    private lateinit var sentDb: SentEmailsDatabase
    private val REQUEST_CODE_STORAGE = 1001
    private val REQUEST_CODE_SEND_EMAIL = 2001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        sentDb = SentEmailsDatabase(this)
        initViews()
        setupButtons()
        updateSentCount()
    }

    private fun initViews() {
        etSubject = findViewById(R.id.etSubject)
        etBody = findViewById(R.id.etBody)
        tvResult = findViewById(R.id.tvResult)
        btnGenerate = findViewById(R.id.btnGenerate)
        btnSave = findViewById(R.id.btnSave)
        btnSend = findViewById(R.id.btnSend)
        btnPaste = findViewById(R.id.btnPaste)
        btnClearSent = findViewById(R.id.btnClearSent)
        tvSentCount = findViewById(R.id.tvSentCount)
        
        tvResult.movementMethod = ScrollingMovementMethod()
    }

    private fun setupButtons() {
        btnGenerate.setOnClickListener {
            // Получаем список уже отправленных email и исключаем их из генерации
            val sentEmails = sentDb.getSentEmails()
            generatedEmails = generator.generate(500, sentEmails)
            tvResult.text = generatedEmails.joinToString("\n")
            Toast.makeText(
                this, 
                "Сгенерировано ${generatedEmails.size} адресов (исключено ${sentEmails.size} отправленных)", 
                Toast.LENGTH_SHORT
            ).show()
        }

        btnSave.setOnClickListener {
            if (generatedEmails.isEmpty()) {
                Toast.makeText(this, "Сначала сгенерируйте адреса", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkPermissionAndSave()
        }

        btnSend.setOnClickListener {
            if (generatedEmails.isEmpty()) {
                Toast.makeText(this, "Сначала сгенерируйте адреса", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendEmail()
        }

        btnPaste.setOnClickListener {
            pasteFromClipboard()
        }

        btnClearSent.setOnClickListener {
            sentDb.clear()
            updateSentCount()
            Toast.makeText(this, "База отправленных очищена", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pasteFromClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData: ClipData? = clipboard.primaryClip
        
        if (clipData != null && clipData.itemCount > 0) {
            val text = clipData.getItemAt(0).text?.toString() ?: ""
            
            if (text.isNotEmpty()) {
                // Извлекаем email из текста (разделители: запятая, точка с запятой, пробел, новая строка)
                val emails = text.split(Regex("[,;\\s\\n\\r]+"))
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && it.contains("@") }
                    .distinct()
                
                if (emails.isNotEmpty()) {
                    generatedEmails = emails
                    tvResult.text = generatedEmails.joinToString("\n")
                    Toast.makeText(this, "Вставлено ${emails.size} адресов из буфера", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "В буфере не найдено email адресов", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Буфер обмена пуст", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Буфер обмена пуст", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateSentCount() {
        val count = sentDb.getSentEmails().size
        tvSentCount.text = "Отправлено писем: $count"
    }

    private fun checkPermissionAndSave() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ используем scoped storage, разрешение не нужно
            saveToFile()
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    REQUEST_CODE_STORAGE)
            } else {
                saveToFile()
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_STORAGE && grantResults.isNotEmpty() && 
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            saveToFile()
        } else {
            Toast.makeText(this, "Разрешение на запись не предоставлено", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToFile() {
        try {
            val filename = "emails_${System.currentTimeMillis()}.txt"
            val content = generatedEmails.joinToString("\n")
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Сохранение в Downloads через MediaStore (Android 10+)
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Downloads.DISPLAY_NAME, filename)
                    put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(android.provider.MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = contentResolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let {
                    contentResolver.openOutputStream(it)?.use { stream ->
                        stream.write(content.toByteArray())
                    }
                    Toast.makeText(this, "Файл сохранен в Downloads/$filename", Toast.LENGTH_LONG).show()
                }
            } else {
                // Старое API для Android 9 и ниже
                val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), filename)
                FileWriter(file).use { it.write(content) }
                Toast.makeText(this, "Файл сохранен: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun sendEmail() {
        val subject = etSubject.text.toString()
        val body = etBody.text.toString()
        
        // Формируем mailto: URI со всеми получателями
        // Gmail ограничивает длину URI, поэтому берем первые 100 адресов для предотвращения ошибок
        val emailsToSend = generatedEmails.take(100)
        val mailto = "mailto:" + emailsToSend.joinToString(",") + 
                "?subject=" + Uri.encode(subject) + 
                "&body=" + Uri.encode(body)
        
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse(mailto)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putExtra(Intent.EXTRA_EMAIL, emailsToSend.toTypedArray())
        }
        
        try {
            startActivityForResult(Intent.createChooser(intent, "Отправить через:"), REQUEST_CODE_SEND_EMAIL)
        } catch (e: Exception) {
            Toast.makeText(this, "Не найдено почтовых приложений", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == REQUEST_CODE_SEND_EMAIL) {
            // Пользователь вернулся из почтового приложения
            // Считаем отправку успешной и сохраняем адреса в базу
            if (generatedEmails.isNotEmpty()) {
                val emailsToSave = generatedEmails.take(100)
                sentDb.addSentEmails(emailsToSave)
                updateSentCount()
                Toast.makeText(
                    this, 
                    "Сохранено ${emailsToSave.size} адресов в базу отправленных", 
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
