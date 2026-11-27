package com.example.kampuscare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.kampuscare.BuildConfig
import com.example.kampuscare.R
import com.example.kampuscare.data.SortOrder
import com.example.kampuscare.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels { AppViewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.textName.text = getString(R.string.label_name_value, getString(R.string.dev_name))
        binding.textNim.text = getString(R.string.label_nim_value, getString(R.string.dev_nim))
        binding.textClass.text = getString(R.string.label_class_value, getString(R.string.dev_class))

        // Klik (bukan checked-change) agar pemulihan state View tidak menimpa preferensi
        binding.radioNewest.setOnClickListener { viewModel.setSortOrder(SortOrder.NEWEST) }
        binding.radioOldest.setOnClickListener { viewModel.setSortOrder(SortOrder.OLDEST) }

        // Alat uji U15, hanya muncul pada build debug
        binding.buttonTestMissing.isVisible = BuildConfig.DEBUG
        binding.buttonTestMissing.setOnClickListener { showMissingIdTest() }

        collectOnStarted {
            launch {
                viewModel.sortOrder.collect { order ->
                    binding.radioGroupSort.check(
                        if (order == SortOrder.NEWEST) R.id.radioNewest else R.id.radioOldest
                    )
                }
            }
        }
    }

    private fun showMissingIdTest() {
        val options = arrayOf(getString(R.string.test_open_detail), getString(R.string.test_open_form))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.test_missing_id)
            .setItems(options) { _, which ->
                if (which == 0) {
                    (activity as MainActivity).openDetail(MISSING_ID)
                } else {
                    startActivity(FormActivity.newIntent(requireContext(), MISSING_ID))
                }
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val MISSING_ID = 999_999L
    }
}
