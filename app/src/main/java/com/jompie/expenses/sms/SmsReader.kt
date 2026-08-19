package com.jompie.expenses.sms

import android.content.ContentResolver
import android.provider.Telephony

data class SmsMessage(
    val sender: String,
    val body: String,
    val timestamp: Long
)

class SmsReader(private val contentResolver: ContentResolver) {

    fun readLatestInbox(limit: Int = 50): List<SmsMessage> {
        val cursor = contentResolver.query(
            Telephony.Sms.Inbox.CONTENT_URI,
            arrayOf(
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
            ),
            null,
            null,
            "${Telephony.Sms.DATE} DESC"
        ) ?: return emptyList()

        cursor.use {
            val senderIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val timestampIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)

            val messages = mutableListOf<SmsMessage>()
            while (it.moveToNext() && messages.size < limit) {
                messages.add(
                    SmsMessage(
                        sender = it.getString(senderIndex).orEmpty(),
                        body = it.getString(bodyIndex).orEmpty(),
                        timestamp = it.getLong(timestampIndex)
                    )
                )
            }
            return messages
        }
    }
}
