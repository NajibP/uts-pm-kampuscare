package com.example.kampuscare.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.kampuscare.R
import com.example.kampuscare.data.Note
import com.example.kampuscare.databinding.FragmentDetailBinding
import kotlinx.coroutines.launch

class DetailFragment : Fragment() {
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailViewModel by viewModels { AppViewModelFactory }
    private val noteId: Long by lazy { requireArguments().getLong(ARG_ID) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.load(noteId)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.buttonEdit.setOnClickListener {
            startActivity(FormActivity.newIntent(requireContext(), noteId))
        }
        binding.buttonDelete.setOnClickListener {
            if (childFragmentManager.findFragmentByTag(DeleteDialogFragment.TAG) == null) {
                DeleteDialogFragment().show(childFragmentManager, DeleteDialogFragment.TAG)
            }
        }
        binding.buttonRetry.setOnClickListener { viewModel.retry() }
        binding.buttonBack.setOnClickListener { parentFragmentManager.popBackStack() }

        childFragmentManager.setFragmentResultListener(
            DeleteDialogFragment.RESULT_KEY, viewLifecycleOwner
        ) { _, _ -> viewModel.delete() }

        collectOnStarted {
            launch { viewModel.note.collect { render(it) } }
            launch {
                viewModel.deleteStatus.collect { status ->
                    binding.buttonDelete.isEnabled = status == DeleteStatus.IDLE
                    binding.buttonEdit.isEnabled = status == DeleteStatus.IDLE
                    when (status) {
                        DeleteStatus.DELETED -> {
                            toast(R.string.msg_deleted)
                            parentFragmentManager.popBackStack()
                        }
                        DeleteStatus.FAILED -> {
                            toast(R.string.msg_delete_failed)
                            viewModel.deleteFailureShown()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun render(state: UiState<Note>) {
        // Saat proses hapus, record yang hilang bukan kondisi "tidak ditemukan"
        val deleting = viewModel.deleteStatus.value == DeleteStatus.IN_PROGRESS ||
            viewModel.deleteStatus.value == DeleteStatus.DELETED
        if (deleting && state is UiState.Empty) return

        binding.progress.isVisible = state is UiState.Loading
        binding.scrollContent.isVisible = state is UiState.Success
        binding.layoutMessage.isVisible = state is UiState.Empty || state is UiState.Error
        binding.buttonRetry.isVisible = state is UiState.Error
        binding.textMessage.setText(
            if (state is UiState.Error) R.string.state_load_failed else R.string.msg_not_found
        )

        if (state is UiState.Success) {
            val note = state.data
            binding.textTitle.text = note.judul
            binding.textCategory.text = note.kategori
            binding.textLocation.text = note.lokasi
            binding.textDescription.text = note.deskripsi
            binding.textTime.text = formatTime(note.waktuDibuat)
            binding.textId.text = note.id.toString()
        }
    }

    private fun toast(message: Int) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ID = "note_id"

        fun newInstance(noteId: Long) = DetailFragment().apply {
            arguments = bundleOf(ARG_ID to noteId)
        }
    }
}
