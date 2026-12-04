package com.example.skillswapcampus.repository

import android.content.Context
import com.example.skillswapcampus.SkillModel
import com.example.skillswapcampus.model.ChatMessage
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer
import com.google.firebase.firestore.FirebaseFirestore

object SwapRepository {

    private var dbHelper: SkillDatabaseHelper? = null
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private fun getDb(context: Context): SkillDatabaseHelper {
        if (dbHelper == null) {
            dbHelper = SkillDatabaseHelper(context.applicationContext)
            syncFromFirestore(context.applicationContext)
        }
        return dbHelper!!
    }

    private fun syncFromFirestore(context: Context) {
        val helper = getDb(context)

        // Sync Skills
        firestore.collection("skills").get().addOnSuccessListener { snapshot ->
            for (doc in snapshot.documents) {
                val id = doc.getString("id") ?: doc.id
                val userId = doc.getString("userId") ?: ""
                val userEmail = doc.getString("userEmail") ?: ""
                val skillOffer = doc.getString("skillOffer") ?: ""
                val skillWant = doc.getString("skillWant") ?: ""
                val schedule = doc.getString("schedule") ?: ""
                val contact = doc.getString("contact") ?: ""
                val latitude = doc.getDouble("latitude") ?: 5.1802
                val longitude = doc.getDouble("longitude") ?: 97.1437

                val skill = SkillModel(id, userId, userEmail, skillOffer, skillWant, schedule, contact, latitude, longitude)
                helper.insertSkill(skill)
            }
        }.addOnFailureListener {
            // Ignore offline errors gracefully
        }

        // Sync Offers
        firestore.collection("offers").get().addOnSuccessListener { snapshot ->
            for (doc in snapshot.documents) {
                val id = doc.getString("id") ?: doc.id
                val userId = doc.getString("userId") ?: ""
                val userEmail = doc.getString("userEmail") ?: ""
                val skillOffer = doc.getString("skillOffer") ?: ""
                val skillWant = doc.getString("skillWant") ?: ""
                val partnerName = doc.getString("partnerName") ?: ""
                val schedule = doc.getString("schedule") ?: ""
                val location = doc.getString("location") ?: ""
                val statusStr = doc.getString("status") ?: "MENUNGGU"
                val status = try { OfferStatus.valueOf(statusStr) } catch (e: Exception) { OfferStatus.MENUNGGU }
                val latitude = doc.getDouble("latitude") ?: 5.1802
                val longitude = doc.getDouble("longitude") ?: 97.1437
                val acceptedBy = doc.getString("acceptedBy") ?: ""

                val offer = SwapOffer(id, userId, userEmail, skillOffer, skillWant, partnerName, schedule, location, status, latitude, longitude, acceptedBy)
                helper.insertOffer(offer)
            }
        }.addOnFailureListener {
            // Ignore offline errors gracefully
        }
    }

    // --- SKILLS CRUD ---

    fun getSkills(context: Context): List<SkillModel> {
        getDb(context)
        return dbHelper?.getAllSkills() ?: emptyList()
    }

    fun getSkillById(context: Context, id: String): SkillModel? {
        return getDb(context).getSkillById(id)
    }

    fun addSkill(context: Context, skill: SkillModel) {
        getDb(context).insertSkill(skill)
        firestore.collection("skills").document(skill.id).set(skill)
    }

    fun updateSkill(context: Context, skill: SkillModel): Boolean {
        val success = getDb(context).updateSkill(skill)
        firestore.collection("skills").document(skill.id).set(skill)
        return success
    }

    fun deleteSkill(context: Context, id: String): Boolean {
        val success = getDb(context).deleteSkill(id)
        firestore.collection("skills").document(id).delete()
        return success
    }

    // --- SWAP OFFERS CRUD & COMPATIBILITY ---

    fun getOffers(context: Context): List<SwapOffer> {
        getDb(context)
        return dbHelper?.getAllOffers() ?: emptyList()
    }

    fun getOffers(): List<SwapOffer> {
        return dbHelper?.getAllOffers() ?: emptyList()
    }

    fun getOfferById(context: Context, id: String): SwapOffer? {
        return getOffers(context).find { it.id == id }
    }

    fun getOfferById(id: String): SwapOffer? {
        return getOffers().find { it.id == id }
    }

    fun updateStatus(context: Context, id: String, newStatus: OfferStatus): Boolean {
        val success = getDb(context).updateOfferStatus(id, newStatus)
        firestore.collection("offers").document(id).update("status", newStatus.name)
            .addOnFailureListener {
                val offer = getOfferById(context, id)
                if (offer != null) {
                    offer.status = newStatus
                    firestore.collection("offers").document(id).set(offer)
                }
            }
        return success
    }

    fun acceptOffer(context: Context, id: String, acceptedByEmail: String): Boolean {
        val success = getDb(context).updateOfferAcceptor(id, OfferStatus.DITERIMA, acceptedByEmail)
        firestore.collection("offers").document(id).update(
            mapOf(
                "status" to OfferStatus.DITERIMA.name,
                "acceptedBy" to acceptedByEmail
            )
        ).addOnFailureListener {
            val offer = getOfferById(context, id)
            if (offer != null) {
                offer.status = OfferStatus.DITERIMA
                firestore.collection("offers").document(id).set(offer)
            }
        }
        return success
    }

    fun updateStatus(id: String, newStatus: OfferStatus): Boolean {
        val success = dbHelper?.updateOfferStatus(id, newStatus) ?: false
        firestore.collection("offers").document(id).update("status", newStatus.name)
            .addOnFailureListener {
                val offer = getOfferById(id)
                if (offer != null) {
                    offer.status = newStatus
                    firestore.collection("offers").document(id).set(offer)
                }
            }
        return success
    }

    fun addOffer(context: Context, offer: SwapOffer) {
        getDb(context).insertOffer(offer)
        firestore.collection("offers").document(offer.id).set(offer)
    }

    fun addOffer(offer: SwapOffer) {
        dbHelper?.insertOffer(offer)
        firestore.collection("offers").document(offer.id).set(offer)
    }

    fun getCompletedCount(context: Context): Int {
        return getOffers(context).count { it.status == OfferStatus.SELESAI }
    }

    fun getCompletedCount(): Int {
        return getOffers().count { it.status == OfferStatus.SELESAI }
    }

    fun getActiveCount(context: Context): Int {
        return getOffers(context).count { it.status == OfferStatus.MENUNGGU || it.status == OfferStatus.DITERIMA }
    }

    fun getActiveCount(): Int {
        return getOffers().count { it.status == OfferStatus.MENUNGGU || it.status == OfferStatus.DITERIMA }
    }

    // --- CHAT MESSAGES CRUD ---

    fun getMessages(context: Context, partnerEmail: String, skillTitle: String): List<ChatMessage> {
        getDb(context)
        firestore.collection("messages")
            .whereEqualTo("partnerEmail", partnerEmail)
            .whereEqualTo("skillTitle", skillTitle)
            .get()
            .addOnSuccessListener { snapshot ->
                for (doc in snapshot.documents) {
                    val id = doc.getString("id") ?: doc.id
                    val senderEmail = doc.getString("senderEmail") ?: ""
                    val msgPartner = doc.getString("partnerEmail") ?: ""
                    val message = doc.getString("message") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val skill = doc.getString("skillTitle") ?: ""

                    val chatMsg = ChatMessage(id, senderEmail, msgPartner, message, timestamp, skill)
                    dbHelper?.insertMessage(chatMsg)
                }
            }
            .addOnFailureListener {
                // Ignore offline errors gracefully
            }

        return dbHelper?.getMessages(partnerEmail, skillTitle) ?: emptyList()
    }

    fun saveMessage(context: Context, message: ChatMessage) {
        getDb(context).insertMessage(message)
        firestore.collection("messages").document(message.id).set(message)
    }
}
