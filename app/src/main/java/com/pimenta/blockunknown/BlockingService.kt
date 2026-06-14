package com.pimenta.blockunknown

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService

class BlockingService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart

        // Busca a lista de números de teste salvos
        val prefs = getSharedPreferences("config", Context.MODE_PRIVATE)
        val testNumbers = prefs.getStringSet("test_numbers", emptySet()) ?: emptySet()

        val isTest = isTestNumber(number ?: "", testNumbers)
        val isContact = if (number != null) isInContacts(number) else false
        
        val shouldBlock = when {
            number.isNullOrBlank() -> true
            isTest -> true
            isContact -> false
            else -> true
        }

        val response = CallResponse.Builder()
            .setDisallowCall(shouldBlock)
            .setRejectCall(shouldBlock)
            .setSkipNotification(shouldBlock)
            .build()

        respondToCall(callDetails, response)
    }

    private fun isTestNumber(incomingNumber: String, testNumbers: Set<String>): Boolean {
        // Normaliza o número recebido: apenas dígitos
        val normalizedIncoming = incomingNumber.replace(Regex("\\D"), "")
        if (normalizedIncoming.length < 8) return false

        // Pega os últimos 8 dígitos (a parte que nunca muda no Brasil)
        val last8Incoming = normalizedIncoming.takeLast(8)

        return testNumbers.any { testNum ->
            val normalizedTest = testNum.replace(Regex("\\D"), "")
            if (normalizedTest.length < 8) return@any false
            
            val last8Test = normalizedTest.takeLast(8)
            
            // Compara os últimos 8 dígitos
            last8Incoming == last8Test
        }
    }

    private fun isInContacts(number: String): Boolean {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(number),
        )

        val cursor = contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup._ID),
            null, null, null
        )

        return cursor?.use { it.count > 0 } ?: false
    }
}
