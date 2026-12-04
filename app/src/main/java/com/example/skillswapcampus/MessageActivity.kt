package com.example.skillswapcampus

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.ChatMessage
import com.example.skillswapcampus.repository.SwapRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class MessageActivity : AppCompatActivity() {

    private lateinit var tvChatPartner: TextView
    private lateinit var tvChatSkill: TextView
    private lateinit var tvEmptyChat: TextView
    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etMessageInput: EditText
    private lateinit var btnSendMessage: Button
    private lateinit var btnQuick1: Button
    private lateinit var btnQuick2: Button

    private lateinit var chatAdapter: ChatAdapter
    private val messageList = mutableListOf<ChatMessage>()

    private var partnerEmail: String = "Partner Umum"
    private var skillTitle: String = "Pertukaran Skill"

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message)

        partnerEmail = intent.getStringExtra("EXTRA_PARTNER_EMAIL") ?: "Partner Umum"
        skillTitle = intent.getStringExtra("EXTRA_SKILL_TITLE") ?: "Pertukaran Skill"

        initViews()
        setupBottomNavigation()

        tvChatPartner.text = "Chat dengan: ${formatPrivacyName(partnerEmail)}"
        tvChatSkill.text = "Skill: $skillTitle"

        rvChatMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        chatAdapter = ChatAdapter(messageList)
        rvChatMessages.adapter = chatAdapter

        loadLocalMessages()
        startRealtimeChatListener()

        btnSendMessage.setOnClickListener {
            val text = etMessageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                sendMessage(text)
            }
        }

        btnQuick1.setOnClickListener {
            sendMessage("Halo, apakah kamu masih di lokasi?")
        }

        btnQuick2.setOnClickListener {
            sendMessage("Saya sudah sampai di titik temu")
        }
    }

    override fun onStop() {
        super.onStop()
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    override fun onDestroy() {
        super.onDestroy()
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    private fun initViews() {
        tvChatPartner = findViewById(R.id.tvChatPartner)
        tvChatSkill = findViewById(R.id.tvChatSkill)
        tvEmptyChat = findViewById(R.id.tvEmptyChat)
        rvChatMessages = findViewById(R.id.rvChatMessages)
        etMessageInput = findViewById(R.id.etMessageInput)
        btnSendMessage = findViewById(R.id.btnSendMessage)
        btnQuick1 = findViewById(R.id.btnQuick1)
        btnQuick2 = findViewById(R.id.btnQuick2)
    }

    private fun loadLocalMessages() {
        messageList.clear()
        val loaded = SwapRepository.getMessages(this, partnerEmail, skillTitle)
        messageList.addAll(loaded)
        chatAdapter.notifyDataSetChanged()
        updateEmptyAndScroll()
    }

    private fun startRealtimeChatListener() {
        listenerRegistration?.remove()
        listenerRegistration = firestore.collection("messages")
            .whereEqualTo("partnerEmail", partnerEmail)
            .whereEqualTo("skillTitle", skillTitle)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val newMessages = mutableListOf<ChatMessage>()
                    for (doc in snapshot.documents) {
                        val id = doc.getString("id") ?: doc.id
                        val senderEmail = doc.getString("senderEmail") ?: ""
                        val msgPartner = doc.getString("partnerEmail") ?: ""
                        val message = doc.getString("message") ?: ""
                        val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                        val skill = doc.getString("skillTitle") ?: ""

                        val chatMsg = ChatMessage(id, senderEmail, msgPartner, message, timestamp, skill)
                        newMessages.add(chatMsg)
                        SwapRepository.saveMessage(this, chatMsg)
                    }

                    val sorted = newMessages.sortedBy { it.timestamp }
                    messageList.clear()
                    messageList.addAll(sorted)
                    chatAdapter.notifyDataSetChanged()
                    updateEmptyAndScroll()
                }
            }
    }

    private fun updateEmptyAndScroll() {
        if (messageList.isEmpty()) {
            tvEmptyChat.visibility = View.VISIBLE
            rvChatMessages.visibility = View.GONE
        } else {
            tvEmptyChat.visibility = View.GONE
            rvChatMessages.visibility = View.VISIBLE
            rvChatMessages.scrollToPosition(messageList.size - 1)
        }
    }

    private fun sendMessage(text: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val sender = currentUser?.email ?: "Anda"

        val chatMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderEmail = formatPrivacyName(sender),
            partnerEmail = partnerEmail,
            message = text,
            timestamp = System.currentTimeMillis(),
            skillTitle = skillTitle
        )

        SwapRepository.saveMessage(this, chatMsg)
        etMessageInput.setText("")
    }

    private fun setupBottomNavigation() {
        findViewById<View>(R.id.navBeranda)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<View>(R.id.navAktivitas)?.setOnClickListener {
            startActivity(Intent(this, ActivityActivity::class.java))
            finish()
        }

        findViewById<View>(R.id.navPesan)?.setOnClickListener {
            // Sudah di halaman Pesan
        }

        findViewById<View>(R.id.navProfil)?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}
