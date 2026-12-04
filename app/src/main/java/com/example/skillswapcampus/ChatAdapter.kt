package com.example.skillswapcampus

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.ChatMessage

class ChatAdapter(private val messageList: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvChatSender: TextView = itemView.findViewById(R.id.tvChatSender)
        val tvChatText: TextView = itemView.findViewById(R.id.tvChatText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val msg = messageList[position]
        holder.tvChatSender.text = msg.senderEmail
        holder.tvChatText.text = msg.message
    }

    override fun getItemCount(): Int = messageList.size
}
