package com.pimenta.blockunknown

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var llTestNumbers: LinearLayout
    private lateinit var etTestNumber: EditText

    // Launcher para pedir a role de Call Screening
    private val roleRequest = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { updateStatus() }

    // Launcher para pedir permissão de contatos
    private val permissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { updateStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        llTestNumbers = findViewById(R.id.llTestNumbers)
        etTestNumber = findViewById(R.id.etTestNumber)

        findViewById<Button>(R.id.btnActivate).setOnClickListener {
            activateScreeningRole()
        }

        findViewById<Button>(R.id.btnPermission).setOnClickListener {
            permissionRequest.launch(Manifest.permission.READ_CONTACTS)
        }

        findViewById<Button>(R.id.btnSaveTest).setOnClickListener {
            saveTestNumber()
        }

        updateStatus()
        renderTestNumbers()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
        renderTestNumbers()
    }

    private fun saveTestNumber() {
        val number = etTestNumber.text.toString().trim()
        if (number.isEmpty()) return

        val prefs = getSharedPreferences("config", Context.MODE_PRIVATE)
        val currentSet = prefs.getStringSet("test_numbers", emptySet()) ?: emptySet()
        val newSet = currentSet.toMutableSet()
        
        if (newSet.add(number)) {
            prefs.edit().putStringSet("test_numbers", newSet).apply()
            Toast.makeText(this, R.string.test_number_saved, Toast.LENGTH_SHORT).show()
            etTestNumber.text.clear()
            renderTestNumbers()
        }
    }

    private fun renderTestNumbers() {
        llTestNumbers.removeAllViews()
        val prefs = getSharedPreferences("config", Context.MODE_PRIVATE)
        val numbers = prefs.getStringSet("test_numbers", emptySet()) ?: emptySet()

        for (num in numbers) {
            val itemView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, llTestNumbers, false)
            val text1 = itemView.findViewById<TextView>(android.R.id.text1)
            val text2 = itemView.findViewById<TextView>(android.R.id.text2)
            
            text1.text = num
            text2.text = getString(R.string.btn_remove)
            text2.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            
            itemView.setOnClickListener {
                removeNumber(num)
            }
            
            llTestNumbers.addView(itemView)
        }
    }

    private fun removeNumber(number: String) {
        val prefs = getSharedPreferences("config", Context.MODE_PRIVATE)
        val currentSet = prefs.getStringSet("test_numbers", emptySet()) ?: emptySet()
        val newSet = currentSet.toMutableSet()
        
        if (newSet.remove(number)) {
            prefs.edit().putStringSet("test_numbers", newSet).apply()
            Toast.makeText(this, R.string.test_number_cleared, Toast.LENGTH_SHORT).show()
            renderTestNumbers()
        }
    }

    private fun activateScreeningRole() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager != null && !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            roleRequest.launch(intent)
        }
    }

    private fun updateStatus() {
        val roleManager = getSystemService(RoleManager::class.java)
        val hasRole = roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) ?: false

        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        val roleStatus    = if (hasRole)       getString(R.string.status_active) else getString(R.string.status_inactive)
        val contactStatus = if (hasPermission) getString(R.string.permission_granted) else getString(R.string.permission_denied)
        val tudo          = if (hasRole && hasPermission) getString(R.string.blocking_active) else getString(R.string.blocking_inactive)

        tvStatus.text = getString(R.string.status_template, roleStatus, contactStatus, tudo)
    }
}
