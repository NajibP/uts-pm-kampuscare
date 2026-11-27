package com.example.kampuscare.ui

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.example.kampuscare.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Dialog konfirmasi hapus; tetap tampil saat layar diputar. */
class DeleteDialogFragment : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog =
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                setFragmentResult(RESULT_KEY, bundleOf())
            }
            .create()

    companion object {
        const val TAG = "delete_dialog"
        const val RESULT_KEY = "confirm_delete"
    }
}
