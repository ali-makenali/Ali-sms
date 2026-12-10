kotlin
package com.example.smsforwarder
‌
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.util.Log
‌
class SmsReceiver : BroadcastReceiver() {
‌
// شماره مقصد (خودتان) را اینجا وارد کنید
private val TARGET_NUMBER = "+989217789365"
‌
// کلمه‌ای که اگر در پیام بود، فوروارد انجام شود
private val FILTER_KEYWORD = ":کد ورود "
‌
override fun onReceive(context: Context, intent: Intent) {
if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
val bundle = intent.extras
val pdus = bundle?.get("pdus") as? Array<*> ?: return
‌
for (pdu in pdus) {
val sms = SmsMessage.createFromPdu(pdu as ByteArray)
val sender = sms.displayOriginatingAddress
val messageBody = sms.displayMessageText
‌
Log.d("SmsForwarder", "Received from $sender: $messageBody")
‌
// بررسی شرط فیلتر
if (messageBody.contains(FILTER_KEYWORD, ignoreCase = true)) {
forwardSms(context, sender, messageBody)
}
}
}
}
‌
private fun forwardSms(context: Context, sender: String, body: String) {
try {
val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
val forwardContent = "[Forwarded]\nFrom: $sender\nMsg: $body"
‌
smsManager.sendTextMessage(TARGET_NUMBER, null, forwardContent, null, null)
Log.d("SmsForwarder", "Successfully forwarded to $TARGET_NUMBER")
} catch (e: Exception) {
Log.e("SmsForwarder", "Failed to forward: ${e.message}")
}
}
}
