package com.example.kampuscare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.kampuscare.data.Note
import com.example.kampuscare.databinding.FragmentListBinding
import kotlinx.coroutines.launch

class ListFragment : Fragment() {
    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ListViewModel by viewModels { AppViewModelFactory }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = NoteAdapter { note: Note -> (activity as MainActivity).openDetail(note.id) }
        binding.recyclerNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerNotes.adapter = adapter

        val openForm = View.OnClickListener {
            startActivity(FormActivity.newIntent(requireContext()))
        }
        binding.fabAdd.setOnClickListener(openForm)
        binding.buttonAddFirst.setOnClickListener(openForm)
        binding.buttonRetry.setOnClickListener { viewModel.retry() }

        collectOnStarted {
            launch {
                viewModel.notes.collect { state ->
                    binding.progress.isVisible = state is UiState.Loading
                    binding.layoutEmpty.isVisible = state is UiState.Empty
                    binding.layoutError.isVisible = state is UiState.Error
                    binding.recyclerNotes.isVisible = state is UiState.Success
                    binding.fabAdd.isVisible = state is UiState.Success
                    if (state is UiState.Success) adapter.submitList(state.data)
                    if (state is UiState.Empty) adapter.submitList(emptyList())
                }
            }
        }
    }

    override fun onDestroyView() {
        binding.recyclerNotes.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
