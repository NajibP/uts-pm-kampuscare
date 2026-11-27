package com.example.kampuscare.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.commit
import com.example.kampuscare.R
import com.example.kampuscare.databinding.ActivityMainBinding

class MainActivity : LifecycleLogActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyScreenInsets(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                setReorderingAllowed(true)
                replace(R.id.fragmentContainer, HomeFragment())
            }
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            showTab(item.itemId)
        }
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        supportFragmentManager.addOnBackStackChangedListener { updateChrome() }
        updateChrome()
    }

    /** Susunan back stack: Beranda -> (tab lain) -> (Rincian). */
    private fun showTab(itemId: Int): Boolean {
        val manager = supportFragmentManager
        if (manager.isStateSaved) return false
        manager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        val fragment: Fragment? = when (itemId) {
            R.id.nav_list -> ListFragment()
            R.id.nav_settings -> SettingsFragment()
            else -> null
        }
        if (fragment != null) {
            manager.commit {
                setReorderingAllowed(true)
                replace(R.id.fragmentContainer, fragment)
                addToBackStack(null)
            }
        }
        return true
    }

    fun openList() {
        binding.bottomNav.selectedItemId = R.id.nav_list
    }

    fun openDetail(noteId: Long) {
        if (supportFragmentManager.isStateSaved) return
        // Mencegah dua Rincian bertumpuk karena ketukan cepat
        if (supportFragmentManager.findFragmentById(R.id.fragmentContainer) is DetailFragment) return
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragmentContainer, DetailFragment.newInstance(noteId))
            addToBackStack(null)
        }
        supportFragmentManager.executePendingTransactions()
    }

    /** Menyamakan judul, tombol kembali, dan menu bawah dengan Fragment yang tampil. */
    private fun updateChrome() {
        val current = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
        val (title, navItem) = when (current) {
            is ListFragment -> R.string.title_list to R.id.nav_list
            is SettingsFragment -> R.string.title_settings to R.id.nav_settings
            is DetailFragment -> R.string.title_detail to null
            else -> R.string.title_home to R.id.nav_home
        }
        binding.toolbar.setTitle(title)
        if (current is DetailFragment) {
            binding.toolbar.setNavigationIcon(R.drawable.ic_back)
            binding.toolbar.setNavigationContentDescription(R.string.action_back)
        } else {
            binding.toolbar.navigationIcon = null
        }
        if (navItem != null) binding.bottomNav.menu.findItem(navItem).isChecked = true
    }
}
