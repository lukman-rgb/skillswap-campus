package com.example.skillswapcampus

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class SkillAdapter(
    private val skillList: List<SkillModel>,
    private val onItemClick: ((SkillModel) -> Unit)? = null,
    private val onEditClick: ((SkillModel) -> Unit)? = null,
    private val onDeleteClick: ((SkillModel) -> Unit)? = null
) : RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    class SkillViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSkillOffer: TextView = itemView.findViewById(R.id.tvSkillOffer)
        val tvSkillWant: TextView = itemView.findViewById(R.id.tvSkillWant)
        val tvSchedule: TextView = itemView.findViewById(R.id.tvSchedule)
        val tvContact: TextView = itemView.findViewById(R.id.tvContact)
        val tvUserEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
        val layoutOwnerActions: LinearLayout = itemView.findViewById(R.id.layoutOwnerActions)
        val btnEditSkill: Button = itemView.findViewById(R.id.btnEditSkill)
        val btnDeleteSkill: Button = itemView.findViewById(R.id.btnDeleteSkill)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_skill, parent, false)
        return SkillViewHolder(view)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) {
        val skill = skillList[position]
        holder.tvSkillOffer.text = "🤝 Memberi: ${skill.skillOffer}"
        holder.tvSkillWant.text = "💡 Ingin belajar: ${skill.skillWant}"
        holder.tvSchedule.text = "📅 ${skill.schedule}"
        holder.tvContact.text = "📍 ${skill.contact}"

        if (skill.userEmail.isNotEmpty()) {
            holder.tvUserEmail.text = "👤 Pembuat: ${formatPrivacyName(skill.userEmail)}"
            holder.tvUserEmail.visibility = View.VISIBLE
        } else {
            holder.tvUserEmail.visibility = View.GONE
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentUid = currentUser?.uid ?: ""
        val currentEmail = currentUser?.email ?: ""

        val isOwner = (skill.userId.isNotEmpty() && skill.userId == currentUid) ||
                (skill.userEmail.isNotEmpty() && skill.userEmail.equals(currentEmail, ignoreCase = true))

        if (isOwner) {
            holder.layoutOwnerActions.visibility = View.VISIBLE
            holder.btnEditSkill.setOnClickListener {
                onEditClick?.invoke(skill)
            }
            holder.btnDeleteSkill.setOnClickListener {
                onDeleteClick?.invoke(skill)
            }
        } else {
            holder.layoutOwnerActions.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(skill)
        }
    }

    override fun getItemCount(): Int = skillList.size
}
