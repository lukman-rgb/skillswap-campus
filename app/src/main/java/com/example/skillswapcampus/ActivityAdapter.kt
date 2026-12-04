package com.example.skillswapcampus

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer
import com.google.firebase.auth.FirebaseAuth

class ActivityAdapter(
    private val offerList: List<SwapOffer>,
    private val onAcceptClick: (SwapOffer) -> Unit,
    private val onRejectClick: (SwapOffer) -> Unit,
    private val onCompleteClick: (SwapOffer) -> Unit,
    private val onCancelClick: (SwapOffer) -> Unit,
    private val onDirectionsClick: (SwapOffer) -> Unit,
    private val onChatClick: (SwapOffer) -> Unit
) : RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder>() {

    class ActivityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPartnerName: TextView = itemView.findViewById(R.id.tvPartnerName)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvSkillOffer: TextView = itemView.findViewById(R.id.tvSkillOffer)
        val tvSkillWant: TextView = itemView.findViewById(R.id.tvSkillWant)
        val layoutMeetingDetail: LinearLayout = itemView.findViewById(R.id.layoutMeetingDetail)
        val tvMeetingTime: TextView = itemView.findViewById(R.id.tvMeetingTime)
        val tvMeetingLocation: TextView = itemView.findViewById(R.id.tvMeetingLocation)
        val tvAcceptedBy: TextView = itemView.findViewById(R.id.tvAcceptedBy)

        val layoutPendingRecipientActions: LinearLayout = itemView.findViewById(R.id.layoutPendingRecipientActions)
        val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
        val btnReject: Button = itemView.findViewById(R.id.btnReject)

        val layoutPendingCreatorActions: LinearLayout = itemView.findViewById(R.id.layoutPendingCreatorActions)
        val btnCancelPending: Button = itemView.findViewById(R.id.btnCancelPending)

        val layoutAcceptedActions: LinearLayout = itemView.findViewById(R.id.layoutAcceptedActions)
        val btnComplete: Button = itemView.findViewById(R.id.btnComplete)
        val btnCancelAccepted: Button = itemView.findViewById(R.id.btnCancelAccepted)

        val layoutNavChatActions: LinearLayout = itemView.findViewById(R.id.layoutNavChatActions)
        val btnCardDirections: Button = itemView.findViewById(R.id.btnCardDirections)
        val btnCardChat: Button = itemView.findViewById(R.id.btnCardChat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val offer = offerList[position]
        val context = holder.itemView.context

        val displayName = if (offer.partnerName.isNotBlank()) offer.partnerName else offer.userEmail
        holder.tvPartnerName.text = "Mitra: ${formatPrivacyName(displayName)}"
        holder.tvSkillOffer.text = "🤝 Memberi: ${offer.skillOffer}"
        holder.tvSkillWant.text = "💡 Meminta: ${offer.skillWant}"
        holder.tvMeetingTime.text = "📅 Waktu: ${offer.schedule}"
        holder.tvMeetingLocation.text = "📍 Lokasi Kampus: ${offer.location}"
        if (offer.acceptedBy.isNotBlank()) {
            holder.tvAcceptedBy.visibility = View.VISIBLE
            holder.tvAcceptedBy.text = "👤 Diterima oleh: ${formatPrivacyName(offer.acceptedBy)}"
        } else {
            holder.tvAcceptedBy.visibility = View.GONE
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        val currentUid = currentUser?.uid ?: ""
        val currentEmail = currentUser?.email ?: ""

        val isCreator = (offer.userId.isNotEmpty() && offer.userId == currentUid) ||
                (offer.userEmail.isNotEmpty() && offer.userEmail.equals(currentEmail, ignoreCase = true))

        // Tampilkan tombol Navigasi & Chat hanya saat MENUNGGU atau DITERIMA
        if (offer.status == OfferStatus.MENUNGGU || offer.status == OfferStatus.DITERIMA) {
            holder.layoutNavChatActions.visibility = View.VISIBLE
            holder.btnCardDirections.setOnClickListener {
                onDirectionsClick(offer)
            }
            holder.btnCardChat.setOnClickListener {
                onChatClick(offer)
            }
        } else {
            holder.layoutNavChatActions.visibility = View.GONE
        }

        when (offer.status) {
            OfferStatus.MENUNGGU -> {
                holder.tvStatusBadge.text = "MENUNGGU"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_pending)
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_pending_text))

                holder.layoutMeetingDetail.visibility = View.GONE

                if (isCreator) {
                    holder.layoutPendingCreatorActions.visibility = View.VISIBLE
                    holder.layoutPendingRecipientActions.visibility = View.GONE
                    holder.layoutAcceptedActions.visibility = View.GONE

                    holder.btnCancelPending.setOnClickListener {
                        onCancelClick(offer)
                    }
                } else {
                    holder.layoutPendingCreatorActions.visibility = View.GONE
                    holder.layoutPendingRecipientActions.visibility = View.VISIBLE
                    holder.layoutAcceptedActions.visibility = View.GONE

                    holder.btnAccept.setOnClickListener {
                        onAcceptClick(offer)
                    }
                    holder.btnReject.setOnClickListener {
                        onRejectClick(offer)
                    }
                }
            }
            OfferStatus.DITERIMA -> {
                holder.tvStatusBadge.text = "DITERIMA"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_accepted)
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_accepted_text))

                holder.layoutMeetingDetail.visibility = View.VISIBLE
                holder.layoutPendingCreatorActions.visibility = View.GONE
                holder.layoutPendingRecipientActions.visibility = View.GONE
                holder.layoutAcceptedActions.visibility = View.VISIBLE

                holder.btnComplete.setOnClickListener {
                    onCompleteClick(offer)
                }
                holder.btnCancelAccepted.setOnClickListener {
                    onCancelClick(offer)
                }
            }
            OfferStatus.DITOLAK -> {
                holder.tvStatusBadge.text = "DITOLAK"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_rejected)
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_rejected_text))

                holder.layoutMeetingDetail.visibility = View.GONE
                holder.layoutPendingCreatorActions.visibility = View.GONE
                holder.layoutPendingRecipientActions.visibility = View.GONE
                holder.layoutAcceptedActions.visibility = View.GONE
            }
            OfferStatus.DIBATALKAN -> {
                holder.tvStatusBadge.text = "DIBATALKAN"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_canceled)
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_canceled_text))

                holder.layoutMeetingDetail.visibility = View.GONE
                holder.layoutPendingCreatorActions.visibility = View.GONE
                holder.layoutPendingRecipientActions.visibility = View.GONE
                holder.layoutAcceptedActions.visibility = View.GONE
            }
            OfferStatus.SELESAI -> {
                holder.tvStatusBadge.text = "SELESAI"
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_completed)
                holder.tvStatusBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_completed_text))

                holder.layoutMeetingDetail.visibility = View.VISIBLE
                holder.layoutPendingCreatorActions.visibility = View.GONE
                holder.layoutPendingRecipientActions.visibility = View.GONE
                holder.layoutAcceptedActions.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = offerList.size
}
