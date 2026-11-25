package com.jnolly.AfyaLaini

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        setupToolbar()
        loadUserProfile()
        setupButtons()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun loadUserProfile() {
        val user = auth.currentUser ?: return finish()
        
        val tvName = findViewById<TextView>(R.id.tvProfileName)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvRole = findViewById<TextView>(R.id.tvProfileRole)
        val tvPhone = findViewById<TextView>(R.id.tvProfilePhone)
        val tvJoined = findViewById<TextView>(R.id.tvProfileJoined)

        tvName.text = user.displayName?.ifEmpty { null } ?: user.email?.substringBefore("@") ?: "User"
        tvEmail.text = user.email ?: ""

        val joinedDate = user.metadata?.creationTimestamp ?: System.currentTimeMillis()
        val fmt = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        tvJoined.text = "Member since ${fmt.format(Date(joinedDate))}"

        db.collection("users").document(user.uid).get()
            .addOnSuccessListener { doc ->
                val role = doc.getString("role")?.uppercase() ?: "PATIENT"
                val phone = doc.getString("phone") ?: ""
                
                tvRole.text = role
                if (phone.isNotEmpty()) {
                    tvPhone.text = "Phone: $phone"
                } else {
                    tvPhone.text = "Phone: Not provided"
                }

                if (role == "STAFF") {
                    tvRole.setBackgroundResource(R.drawable.bg_status_completed)
                    tvRole.setTextColor(getColor(R.color.brand_primary))
                } else {
                    tvRole.setBackgroundResource(R.drawable.bg_status_upcoming)
                    tvRole.setTextColor(getColor(R.color.brand_primary))
                }
            }
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnProfileAppointments).setOnClickListener {
            startActivity(Intent(this, MyAppointmentsActivity::class.java))
        }

        findViewById<Button>(R.id.btnProfileLogout).setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}