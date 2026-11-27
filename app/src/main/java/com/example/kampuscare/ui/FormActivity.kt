package com.example.kampuscare.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.kampuscare.R
import com.example.kampuscare.data.Field
import com.example.kampuscare.data.Note
import com.example.kampuscare.data.NoteInput
import com.example.kampuscare.data.NoteValidator
import com.example.kampuscare.data.ValidationError
import com.example.kampuscare.databinding.ActivityFormBinding
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class FormActivity : LifecycleLogActivity() {
    private lateinit var binding: ActivityFormBinding
    private val viewModel: FormViewModel by viewModels { AppViewModelFactory }
    private var isEditMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyScreenInsets(binding.root)

        isEditMode = intent.hasExtra(EXTRA_NOTE_ID)
        val noteId = if (isEditMode) intent.getLongExtra(EXTRA_NOTE_ID, -1L) else null

        binding.toolbar.setTitle(if (isEditMode) R.string.title_edit else R.string.title_add)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Item pertama hanya petunjuk, bukan kategori yang valid
        val categories = listOf(getString(R.string.hint_category)) + NoteValidator.CATEGORIES
        binding.spinnerCategory.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, categories).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }

        binding.buttonSave.setOnClickListener { viewModel.save(readInput()) }
        binding.buttonRetry.setOnClickListener { viewModel.load() }
        binding.buttonBack.setOnClickListener { finish() }

        viewModel.start(noteId)
        observeViewModel()
    }

    /** Listener dipasang setelah state View dipulihkan agar pesan galat tidak hilang saat rotasi. */
    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        binding.inputTitle.doAfterTextChanged { viewModel.clearError(Field.JUDUL) }
        binding.inputLocation.doAfterTextChanged { viewModel.clearError(Field.LOKASI) }
        binding.inputDescription.doAfterTextChanged { viewModel.clearError(Field.DESKRIPSI) }
        binding.spinnerCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position > 0) viewModel.clearError(Field.KATEGORI)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun readInput() = NoteInput(
        judul = binding.inputTitle.text.toString(),
        kategori = if (binding.spinnerCategory.selectedItemPosition > 0) {
            binding.spinnerCategory.selectedItem.toString()
        } else "",
        lokasi = binding.inputLocation.text.toString(),
        deskripsi = binding.inputDescription.text.toString()
    )

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.errors.collect { showErrors(it) } }
                launch {
                    viewModel.saveFailed.collect { failed ->
                        if (failed) {
                            toast(R.string.msg_save_failed)
                            viewModel.saveFailureShown()
                        }
                    }
                }
            }
        }
    }

    private fun render(state: FormState) {
        val showForm = state is FormState.Editing || state is FormState.Saving ||
            state is FormState.Saved
        binding.scrollForm.isVisible = showForm
        binding.progress.isVisible = state is FormState.Loading || state is FormState.Saving
        binding.layoutMessage.isVisible =
            state is FormState.NotFound || state is FormState.LoadFailed
        binding.buttonRetry.isVisible = state is FormState.LoadFailed
        binding.textMessage.setText(
            if (state is FormState.LoadFailed) R.string.state_load_failed else R.string.msg_not_found
        )
        binding.buttonSave.isEnabled = state is FormState.Editing
        binding.buttonSave.setText(
            if (state is FormState.Saving) R.string.state_saving else R.string.action_save
        )

        when (state) {
            is FormState.Editing -> fillOnce(state.note)
            FormState.Saved -> {
                toast(if (isEditMode) R.string.msg_updated else R.string.msg_saved)
                setResult(RESULT_OK)
                finish()
            }
            else -> Unit
        }
    }

    private fun fillOnce(note: Note?) {
        if (note == null || viewModel.isFormFilled) return
        binding.inputTitle.setText(note.judul)
        val index = NoteValidator.CATEGORIES.indexOf(note.kategori)
        binding.spinnerCategory.setSelection(index + 1)
        binding.inputLocation.setText(note.lokasi)
        binding.inputDescription.setText(note.deskripsi)
        viewModel.isFormFilled = true
    }

    private fun showErrors(errors: Map<Field, ValidationError>) {
        setError(binding.layoutTitle, errors[Field.JUDUL], R.string.field_title, NoteValidator.JUDUL_LENGTH)
        setError(binding.layoutLocation, errors[Field.LOKASI], R.string.field_location, NoteValidator.LOKASI_LENGTH)
        setError(binding.layoutDescription, errors[Field.DESKRIPSI], R.string.field_description, NoteValidator.DESKRIPSI_LENGTH)
        binding.textCategoryError.isVisible = Field.KATEGORI in errors
    }

    private fun setError(layout: TextInputLayout, error: ValidationError?, name: Int, range: IntRange) {
        val field = getString(name)
        layout.error = when (error) {
            ValidationError.REQUIRED -> getString(R.string.error_required, field, range.first, range.last)
            ValidationError.TOO_SHORT -> getString(R.string.error_too_short, field, range.first)
            ValidationError.TOO_LONG -> getString(R.string.error_too_long, field, range.last)
            null -> null
        }
    }

    private fun toast(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val EXTRA_NOTE_ID = "extra_note_id"

        /** Explicit Intent. Tanpa noteId = tambah; dengan noteId = ubah. */
        fun newIntent(context: Context, noteId: Long? = null) =
            Intent(context, FormActivity::class.java).apply {
                if (noteId != null) putExtra(EXTRA_NOTE_ID, noteId)
            }
    }
}
