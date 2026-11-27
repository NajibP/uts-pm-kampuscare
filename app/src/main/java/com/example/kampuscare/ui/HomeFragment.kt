package com.example.kampuscare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.kampuscare.R
import com.example.kampuscare.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels { AppViewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.buttonAdd.setOnClickListener {
            startActivity(FormActivity.newIntent(requireContext()))
        }
        binding.buttonOpenList.setOnClickListener { (activity as MainActivity).openList() }
        binding.buttonRetry.setOnClickListener { viewModel.retry() }

        collectOnStarted {
            launch {
                viewModel.count.collect { state ->
                    binding.progress.isVisible = state is UiState.Loading
                    binding.buttonRetry.isVisible = state is UiState.Error
                    binding.textCount.isVisible = state is UiState.Success
                    binding.textCountLabel.text = when (state) {
                        UiState.Loading -> getString(R.string.state_loading)
                        UiState.Error -> getString(R.string.state_load_failed)
                        else ->
                            if (state is UiState.Success && state.data > 0) {
                                getString(R.string.home_count_label)
                            } else {
                                getString(R.string.empty_title)
                            }
                    }
                    if (state is UiState.Success) binding.textCount.text = state.data.toString()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
