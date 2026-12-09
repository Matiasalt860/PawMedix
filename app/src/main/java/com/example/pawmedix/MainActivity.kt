package com.example.pawmedix.ui

import android.app.Activity
import android.content.Intent
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat // IMPORTANTE
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.pawmedix.R
import com.example.pawmedix.data.User
import com.example.pawmedix.data.UserManager
import com.example.pawmedix.databinding.ActivityMainBinding
import com.example.pawmedix.viewmodel.PetsViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val petsViewModel: PetsViewModel by viewModels()
    private lateinit var drawerToggle: ActionBarDrawerToggle

    private val petListLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            petsViewModel.fetchPets()
        }
    }

    private val profileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            setupDrawerHeader()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser == null) {
            navigateToLogin()
            return
        }

        lifecycleScope.launch {
            UserManager.loadCurrentUser()
            setupUI()
        }
    }

    private fun setupUI() {
        setSupportActionBar(binding.topAppBar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        setupDrawer()
        setupDrawerHeader()
        setupViewPager()
        setupBottomNavigation()
        setupFab()
    }

    private fun setupDrawer() {
        drawerToggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.topAppBar,
            R.string.drawer_open, R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            onOptionsItemSelected(menuItem)
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        // ===== LÓGICA DE COLOR 100% SEGURA =====
        val menu = binding.navigationView.menu
        val reserveItem = menu.findItem(R.id.action_reserve_appointment)
        if (reserveItem != null) {
            val spannableString = SpannableString(reserveItem.title)

            // Obtenemos el color que NOSOTROS MISMOS hemos creado. NO PUEDE FALLAR.
            val color = ContextCompat.getColor(this, R.color.custom_purple)

            // Aplicamos el color al texto
            spannableString.setSpan(ForegroundColorSpan(color), 0, spannableString.length, 0)
            reserveItem.title = spannableString

            // Aplicamos el color al icono
            reserveItem.icon?.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN)
        }
        // ==========================================

        val logoutButton = binding.navigationView.findViewById<TextView>(R.id.action_logout_button)
        logoutButton.setOnClickListener {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            UserManager.clear()
            petsViewModel.logout()
            navigateToLogin()
        }
    }

    private fun setupDrawerHeader() {
        val headerView = binding.navigationView.getHeaderView(0)
        val userNameTextView = headerView.findViewById<TextView>(R.id.headerUserName)
        val userEmailTextView = headerView.findViewById<TextView>(R.id.headerUserEmail)
        val profileImageView = headerView.findViewById<ImageView>(R.id.headerProfileImage)

        val currentUser: User? = UserManager.getCurrentUser()
        if (currentUser != null) {
            val fullName = "${currentUser.firstName} ${currentUser.lastName}".trim()
            if (fullName.isNotBlank()) {
                userNameTextView.text = fullName
                userEmailTextView.text = currentUser.email
                userEmailTextView.visibility = View.VISIBLE
            } else {
                userNameTextView.text = currentUser.email
                userEmailTextView.visibility = View.GONE
            }

            if (currentUser.photoUrl.isNotBlank()) {
                Glide.with(this)
                    .load(currentUser.photoUrl)
                    .circleCrop()
                    .into(profileImageView)
            } else {
                profileImageView.setImageResource(R.drawable.outline_account_circle_24)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true
        }

        return when (item.itemId) {
            R.id.action_reserve_appointment -> {
                val intent = Intent(this, ReserveAppointmentActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.action_profile -> {
                val intent = Intent(this, ProfileActivity::class.java)
                profileLauncher.launch(intent)
                true
            }
            R.id.action_documents -> {
                startActivity(Intent(this, DocumentsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupViewPager() {
        val pagerAdapter = MainPagerAdapter(this)
        binding.mainViewPager.adapter = pagerAdapter
        binding.mainViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.bottomNavigation.menu.getItem(position).isChecked = true
            }
        })
        binding.mainViewPager.setCurrentItem(1, false)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_info -> binding.mainViewPager.currentItem = 0
                R.id.nav_home -> binding.mainViewPager.currentItem = 1
                R.id.nav_contact -> binding.mainViewPager.currentItem = 2
            }
            true
        }
    }

    private fun setupFab() {
        binding.fabAddPet.setOnClickListener {
            val intent = Intent(this, AddPetActivity::class.java)
            petListLauncher.launch(intent)
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
