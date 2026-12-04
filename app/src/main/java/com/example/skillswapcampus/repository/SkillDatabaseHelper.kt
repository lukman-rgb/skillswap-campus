package com.example.skillswapcampus.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.skillswapcampus.SkillModel
import com.example.skillswapcampus.model.ChatMessage
import com.example.skillswapcampus.model.OfferStatus
import com.example.skillswapcampus.model.SwapOffer

class SkillDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "skillswap_campus.db"
        private const val DATABASE_VERSION = 6

        private const val TABLE_SKILLS = "skills"
        private const val COL_SKILL_ID = "id"
        private const val COL_SKILL_USER_ID = "user_id"
        private const val COL_SKILL_USER_EMAIL = "user_email"
        private const val COL_SKILL_OFFER = "skill_offer"
        private const val COL_SKILL_WANT = "skill_want"
        private const val COL_SKILL_SCHEDULE = "schedule"
        private const val COL_SKILL_CONTACT = "contact"
        private const val COL_SKILL_LAT = "latitude"
        private const val COL_SKILL_LNG = "longitude"

        private const val TABLE_OFFERS = "swap_offers"
        private const val COL_OFFER_ID = "id"
        private const val COL_OFFER_USER_ID = "user_id"
        private const val COL_OFFER_USER_EMAIL = "user_email"
        private const val COL_OFFER_SKILL_OFFER = "skill_offer"
        private const val COL_OFFER_SKILL_WANT = "skill_want"
        private const val COL_OFFER_PARTNER_NAME = "partner_name"
        private const val COL_OFFER_SCHEDULE = "schedule"
        private const val COL_OFFER_LOCATION = "location"
        private const val COL_OFFER_STATUS = "status"
        private const val COL_OFFER_LAT = "latitude"
        private const val COL_OFFER_LNG = "longitude"
        private const val COL_OFFER_ACCEPTED_BY = "accepted_by"

        private const val TABLE_MESSAGES = "messages"
        private const val COL_MSG_ID = "id"
        private const val COL_MSG_SENDER = "sender_email"
        private const val COL_MSG_PARTNER = "partner_email"
        private const val COL_MSG_TEXT = "message"
        private const val COL_MSG_TIME = "timestamp"
        private const val COL_MSG_SKILL = "skill_title"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createSkillsTable = """
            CREATE TABLE $TABLE_SKILLS (
                $COL_SKILL_ID TEXT PRIMARY KEY,
                $COL_SKILL_USER_ID TEXT,
                $COL_SKILL_USER_EMAIL TEXT,
                $COL_SKILL_OFFER TEXT,
                $COL_SKILL_WANT TEXT,
                $COL_SKILL_SCHEDULE TEXT,
                $COL_SKILL_CONTACT TEXT,
                $COL_SKILL_LAT REAL,
                $COL_SKILL_LNG REAL
            )
        """.trimIndent()

        val createOffersTable = """
            CREATE TABLE $TABLE_OFFERS (
                $COL_OFFER_ID TEXT PRIMARY KEY,
                $COL_OFFER_USER_ID TEXT,
                $COL_OFFER_USER_EMAIL TEXT,
                $COL_OFFER_SKILL_OFFER TEXT,
                $COL_OFFER_SKILL_WANT TEXT,
                $COL_OFFER_PARTNER_NAME TEXT,
                $COL_OFFER_SCHEDULE TEXT,
                $COL_OFFER_LOCATION TEXT,
                $COL_OFFER_STATUS TEXT,
                $COL_OFFER_LAT REAL,
                $COL_OFFER_LNG REAL,
                $COL_OFFER_ACCEPTED_BY TEXT
            )
        """.trimIndent()

        val createMessagesTable = """
            CREATE TABLE $TABLE_MESSAGES (
                $COL_MSG_ID TEXT PRIMARY KEY,
                $COL_MSG_SENDER TEXT,
                $COL_MSG_PARTNER TEXT,
                $COL_MSG_TEXT TEXT,
                $COL_MSG_TIME INTEGER,
                $COL_MSG_SKILL TEXT
            )
        """.trimIndent()

        db.execSQL(createSkillsTable)
        db.execSQL(createOffersTable)
        db.execSQL(createMessagesTable)

        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SKILLS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_OFFERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SKILLS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_OFFERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MESSAGES")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Data contoh/dummy dihapus total agar bersih dari data fiktif
    }

    fun insertSkill(skill: SkillModel): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_SKILL_ID, skill.id)
            put(COL_SKILL_USER_ID, skill.userId)
            put(COL_SKILL_USER_EMAIL, skill.userEmail)
            put(COL_SKILL_OFFER, skill.skillOffer)
            put(COL_SKILL_WANT, skill.skillWant)
            put(COL_SKILL_SCHEDULE, skill.schedule)
            put(COL_SKILL_CONTACT, skill.contact)
            put(COL_SKILL_LAT, skill.latitude)
            put(COL_SKILL_LNG, skill.longitude)
        }
        return db.insertWithOnConflict(TABLE_SKILLS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllSkills(): List<SkillModel> {
        val list = mutableListOf<SkillModel>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SKILLS ORDER BY rowid DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_ID))
                val userId = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_USER_ID)) ?: ""
                val userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_USER_EMAIL)) ?: ""
                val offer = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_OFFER))
                val want = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_WANT))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_SCHEDULE))
                val contact = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_CONTACT))
                val lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SKILL_LAT))
                val lng = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SKILL_LNG))

                list.add(SkillModel(id, userId, userEmail, offer, want, schedule, contact, lat, lng))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getSkillById(id: String): SkillModel? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SKILLS WHERE $COL_SKILL_ID = ?", arrayOf(id))
        var skill: SkillModel? = null
        if (cursor.moveToFirst()) {
            val userId = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_USER_ID)) ?: ""
            val userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_USER_EMAIL)) ?: ""
            val offer = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_OFFER))
            val want = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_WANT))
            val schedule = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_SCHEDULE))
            val contact = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_CONTACT))
            val lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SKILL_LAT))
            val lng = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SKILL_LNG))
            skill = SkillModel(id, userId, userEmail, offer, want, schedule, contact, lat, lng)
        }
        cursor.close()
        return skill
    }

    fun updateSkill(skill: SkillModel): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_SKILL_USER_ID, skill.userId)
            put(COL_SKILL_USER_EMAIL, skill.userEmail)
            put(COL_SKILL_OFFER, skill.skillOffer)
            put(COL_SKILL_WANT, skill.skillWant)
            put(COL_SKILL_SCHEDULE, skill.schedule)
            put(COL_SKILL_CONTACT, skill.contact)
            put(COL_SKILL_LAT, skill.latitude)
            put(COL_SKILL_LNG, skill.longitude)
        }
        val rows = db.update(TABLE_SKILLS, cv, "$COL_SKILL_ID = ?", arrayOf(skill.id))
        return rows > 0
    }

    fun deleteSkill(id: String): Boolean {
        val db = writableDatabase
        val rows = db.delete(TABLE_SKILLS, "$COL_SKILL_ID = ?", arrayOf(id))
        return rows > 0
    }

    fun insertOffer(offer: SwapOffer): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_OFFER_ID, offer.id)
            put(COL_OFFER_USER_ID, offer.userId)
            put(COL_OFFER_USER_EMAIL, offer.userEmail)
            put(COL_OFFER_SKILL_OFFER, offer.skillOffer)
            put(COL_OFFER_SKILL_WANT, offer.skillWant)
            put(COL_OFFER_PARTNER_NAME, offer.partnerName)
            put(COL_OFFER_SCHEDULE, offer.schedule)
            put(COL_OFFER_LOCATION, offer.location)
            put(COL_OFFER_STATUS, offer.status.name)
            put(COL_OFFER_LAT, offer.latitude)
            put(COL_OFFER_LNG, offer.longitude)
            put(COL_OFFER_ACCEPTED_BY, offer.acceptedBy)
        }
        return db.insertWithOnConflict(TABLE_OFFERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllOffers(): List<SwapOffer> {
        val list = mutableListOf<SwapOffer>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_OFFERS ORDER BY rowid DESC", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_ID))
                val userId = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_USER_ID)) ?: ""
                val userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_USER_EMAIL)) ?: ""
                val offer = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_SKILL_OFFER))
                val want = cursor.getString(cursor.getColumnIndexOrThrow(COL_SKILL_WANT))
                val partnerName = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_PARTNER_NAME))
                val schedule = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_SCHEDULE))
                val location = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_LOCATION))
                val statusStr = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_STATUS))
                val status = try { OfferStatus.valueOf(statusStr) } catch (e: Exception) { OfferStatus.MENUNGGU }
                val lat = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_OFFER_LAT))
                val lng = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_OFFER_LNG))
                val acceptedBy = cursor.getString(cursor.getColumnIndexOrThrow(COL_OFFER_ACCEPTED_BY)) ?: ""

                list.add(SwapOffer(id, userId, userEmail, offer, want, partnerName, schedule, location, status, lat, lng, acceptedBy))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateOfferStatus(id: String, newStatus: OfferStatus): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_OFFER_STATUS, newStatus.name)
        }
        val rows = db.update(TABLE_OFFERS, cv, "$COL_OFFER_ID = ?", arrayOf(id))
        return rows > 0
    }

    fun updateOfferAcceptor(id: String, newStatus: OfferStatus, acceptedBy: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_OFFER_STATUS, newStatus.name)
            put(COL_OFFER_ACCEPTED_BY, acceptedBy)
        }
        val rows = db.update(TABLE_OFFERS, cv, "$COL_OFFER_ID = ?", arrayOf(id))
        return rows > 0
    }

    // --- Chat Messages CRUD ---
    fun insertMessage(message: ChatMessage): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_MSG_ID, message.id)
            put(COL_MSG_SENDER, message.senderEmail)
            put(COL_MSG_PARTNER, message.partnerEmail)
            put(COL_MSG_TEXT, message.message)
            put(COL_MSG_TIME, message.timestamp)
            put(COL_MSG_SKILL, message.skillTitle)
        }
        return db.insertWithOnConflict(TABLE_MESSAGES, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getMessages(partnerEmail: String, skillTitle: String): List<ChatMessage> {
        val list = mutableListOf<ChatMessage>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_MESSAGES WHERE $COL_MSG_PARTNER = ? AND $COL_MSG_SKILL = ? ORDER BY $COL_MSG_TIME ASC",
            arrayOf(partnerEmail, skillTitle)
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_ID))
                val sender = cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_SENDER))
                val partner = cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_PARTNER))
                val text = cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_TEXT))
                val time = cursor.getLong(cursor.getColumnIndexOrThrow(COL_MSG_TIME))
                val skill = cursor.getString(cursor.getColumnIndexOrThrow(COL_MSG_SKILL))

                list.add(ChatMessage(id, sender, partner, text, time, skill))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}
