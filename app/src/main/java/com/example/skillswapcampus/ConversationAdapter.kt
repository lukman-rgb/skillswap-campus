package com.example.skillswapcampus

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.ChatConversation

class ConversationAdapter(
    private val conversationList: List<ChatConversation>,
    private val onItemClick: (ChatConversation) -> Unit
) : RecyclerView.Adapter<ConversationAdapter.ConversationViewHolder>() {

    class ConversationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvConvPartner: TextView = itemView.findViewById(R.id.tvConvPartner)
        val tvConvSkill: TextView = itemView.findViewById(R.id.tvConvSkill)
        val tvConvLastMessage: TextView = itemView.findViewById(R.id.tvConvLastMessage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_conversation, parent, false)
        return ConversationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        val conv = conversationList[position]
        holder.tvConvPartner.text = formatPrivacyName(conv.partnerEmail)
        holder.tvConvSkill.text = "Skill: ${conv.skillTitle}"
        holder.tvConvLastMessage.text = conv.lastMessage

        holder.itemView.setOnClickListener {
            onItemClick(conv)
        }
    }

    override fun getItemCount(): Int = conversationList.size
}
