package com.jnolly.AfyaLaini

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.jnolly.AfyaLaini.adapter.DoctorAdapter
import com.jnolly.AfyaLaini.model.Appointment
import com.jnolly.AfyaLaini.model.Doctor

class HomeActivity : AppCompatActivity() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: DoctorAdapter
    private var allDoctors: List<Doctor> = emptyList()
    private var selectedSpecialty: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        setupToolbar()
        setupUserRoleBadge()
        setupSearch()
        setupFilterChips()
        setupRecyclerView()
        loadDoctors()
        loadAppointmentBadgeCount()
        setupBottomNav()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }

    private fun setupUserRoleBadge() {
        val headerBar = findViewById<View>(R.id.llHeaderBar)
        val tvWelcome = findViewById<TextView>(R.id.tvWelcomeUser)
        val tvRole = findViewById<TextView>(R.id.tvRoleBadge)
        val currentUser = auth.currentUser

        headerBar?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        if (currentUser != null) {
            val name = currentUser.displayName?.ifEmpty { null } ?: currentUser.email?.substringBefore("@") ?: "Patient"
            tvWelcome.text = getString(R.string.welcome_user, name)

            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    val role = doc.getString("role")?.uppercase() ?: "PATIENT"
                    tvRole.text = role
                    if (role == "STAFF") {
                        tvRole.setBackgroundResource(R.drawable.bg_status_completed)
                        tvRole.setTextColor(getColor(R.color.brand_primary))
                    } else {
                        tvRole.setBackgroundResource(R.drawable.bg_status_upcoming)
                        tvRole.setTextColor(getColor(R.color.brand_primary))
                    }
                }
        }
    }

    private fun setupSearch() {
        val etSearch = findViewById<TextInputEditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterDoctors(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFilterChips() {
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupSpecialties)
        chipGroup.isSingleSelection = true
        chipGroup.isSelectionRequired = true
        chipGroup.removeAllViews()

        val specialties = listOf("All", "General Practice", "Dentistry", "Pediatrics", "Cardiology", "Dermatology")
        val chipList = mutableListOf<Chip>()

        for (specialty in specialties) {
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = specialty
                isCheckable = true
                isChecked = (specialty == "All")
                setTextColor(getColorStateList(R.color.chip_text_color))
                chipBackgroundColor = getColorStateList(R.color.chip_background_color)
                chipStrokeColor = getColorStateList(R.color.brand_primary)
                chipStrokeWidth = 2f
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD

                setOnClickListener {
                    for (c in chipList) {
                        c.isChecked = (c == this)
                    }
                    selectedSpecialty = if (specialty == "All") null else specialty
                    val searchEt = findViewById<TextInputEditText>(R.id.etSearch)
                    filterDoctors(searchEt?.text?.toString() ?: "")
                }
            }
            chipList.add(chip)
            chipGroup.addView(chip)
        }
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerDoctors)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = DoctorAdapter(mutableListOf()) { doctor ->
            val intent = Intent(this, DoctorDetailActivity::class.java)
            intent.putExtra("doctorId", doctor.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
    }

    private fun filterDoctors(query: String) {
        val filtered = allDoctors.filter { doctor ->
            val matchesQuery = query.isBlank() ||
                    doctor.name.contains(query, ignoreCase = true) ||
                    doctor.specialty.contains(query, ignoreCase = true)
            val matchesSpecialty = selectedSpecialty == null ||
                    doctor.specialty.equals(selectedSpecialty, ignoreCase = true) ||
                    doctor.specialty.contains(selectedSpecialty!!, ignoreCase = true)
            matchesQuery && matchesSpecialty
        }
        adapter.submitList(filtered)

        val emptyState = findViewById<LinearLayout>(R.id.emptyState)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerDoctors)
        if (filtered.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun seedDefaultDoctors() {
        val defaultDoctors = listOf(
            Doctor(name = "Dr. Dindi Patel", specialty = "Dentistry", availableSlots = listOf("09:00", "10:30", "14:00", "15:30")),
            Doctor(name = "Dr. Anold Smith", specialty = "Cardiology", availableSlots = listOf("08:30", "11:00", "14:30")),
            Doctor(name = "Dr. Japheth Wambua", specialty = "Pediatrics", availableSlots = listOf("09:00", "10:00", "11:30")),
            Doctor(name = "Dr. Sarah Otieno", specialty = "General Practice", availableSlots = listOf("08:00", "09:30", "14:00")),
            Doctor(name = "Dr. Grace Kimani", specialty = "Dermatology", availableSlots = listOf("10:00", "11:00", "15:00"))
        )

        for (doc in defaultDoctors) {
            db.collection("doctors").add(doc)
        }
    }

    private fun loadDoctors() {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        progressBar.visibility = View.VISIBLE

        db.collection("doctors")
            .orderBy("name")
            .get()
            .addOnSuccessListener { snapshot ->
                progressBar.visibility = View.GONE
                if (snapshot.isEmpty) {
                    seedDefaultDoctors()
                    loadDoctors()
                    return@addOnSuccessListener
                }
                allDoctors = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Doctor::class.java)?.apply { id = doc.id }
                }
                filterDoctors(findViewById<TextInputEditText>(R.id.etSearch).text.toString())
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Could not load doctors: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun loadAppointmentBadgeCount() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("appointments")
            .whereEqualTo("patientId", uid)
            .addSnapshotListener { snapshot, _ ->
                val count = snapshot?.documents?.mapNotNull { it.toObject(Appointment::class.java) }
                    ?.count { it.status == "upcoming" } ?: 0
                val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
                if (count > 0) {
                    val badge = nav.getOrCreateBadge(R.id.nav_appointments)
                    badge.number = count
                    badge.isVisible = true
                } else {
                    nav.removeBadge(R.id.nav_appointments)
                }
            }
    }

    private fun handleQueueTabClick() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("appointments")
            .whereEqualTo("patientId", uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val appointment = snapshot.documents.mapNotNull { it.toObject(Appointment::class.java) }
                    .filter { it.status == "upcoming" }
                    .maxByOrNull { it.createdAt }

                if (appointment != null) {
                    val intent = Intent(this, QueueStatusActivity::class.java)
                    intent.putExtra("doctorId", appointment.doctorId)
                    intent.putExtra("date", appointment.date)
                    intent.putExtra("queueNumber", appointment.queueNumber)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "No active queue. Book an appointment first!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MyAppointmentsActivity::class.java))
                }
            }
            .addOnFailureListener {
                startActivity(Intent(this, MyAppointmentsActivity::class.java))
            }
    }

    private fun setupBottomNav() {
        val nav = findViewById<BottomNavigationView>(R.id.bottomNav)
        nav.selectedItemId = R.id.nav_home
        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_appointments -> {
                    startActivity(Intent(this, MyAppointmentsActivity::class.java))
                    true
                }
                R.id.nav_queue -> {
                    handleQueueTabClick()
                    false
                }
                else -> false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_status -> {
                Toast.makeText(this, "AfyaLaini Live System Active", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}