package com.hardener
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import rikka.shizuku.Shizuku
import android.content.pm.PackageManager

class MainActivity : AppCompatActivity() {
    // 1. YOUR STRIPE LINK GOES HERE
    private val stripeLink = "https://buy.stripe.com/your_unique_link"
    
    // 2. Risk Heuristics: Common safe-to-remove bloatware packages [1, 2]
    private val safeBloat = listOf(
        "com.samsung.android.bixby.agent", 
        "com.miui.analytics", 
        "com.facebook.services",
        "com.google.android.apps.tachyon" // Google Duo
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Button to trigger the debloat [3]
        findViewById<Button>(R.id.btn_debloat).setOnClickListener {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                executeDebloat()
            } else {
                Shizuku.requestPermission(101)
            }
        }
        
        // Button to trigger payment via Stripe 
        findViewById<Button>(R.id.btn_unlock).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(stripeLink))
            startActivity(intent)
        }
    }

    private fun executeDebloat() {
        safeBloat.forEach { pkg ->
            try {
                // System command to uninstall for current user without root
                Shizuku.newProcess(arrayOf("pm", "uninstall", "--user", "0", pkg), null, null).waitFor()
            } catch (e: Exception) {}
        }
        Toast.makeText(this, "Safe Cleanup Complete!", Toast.LENGTH_SHORT).show()
    }
}