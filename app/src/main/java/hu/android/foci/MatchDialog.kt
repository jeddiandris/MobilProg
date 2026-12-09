package hu.android.foci

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import hu.android.foci.data.FootballMatch
import kotlinx.android.synthetic.main.dialog_match.view.*
import java.util.*

class MatchDialog : DialogFragment() {

    private lateinit var matchHandler: MatchHandler

    private lateinit var etName: EditText
    private lateinit var etStadium: EditText
    private lateinit var etDate: EditText
    private lateinit var etWinner: EditText

    interface MatchHandler {
        fun matchCreated(match: FootballMatch)

        fun matchUpdated(match: FootballMatch)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)

        if (context is MatchHandler) {
            matchHandler = context
        } else {
            throw RuntimeException("The Activity does not implement the MatchHandler interface")
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())

        builder.setTitle(getString(R.string.dialog_new_match))

        initDialogContent(builder)

        builder.setPositiveButton(getString(R.string.ok)) { _, _ ->
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        return builder.create()
    }

    private fun isEditMode(): Boolean {
        return arguments != null && requireArguments().containsKey(MainActivity.KEY_MATCH_TO_EDIT)
    }

    private fun initDialogContent(builder: AlertDialog.Builder) {
        val rootView = requireActivity().layoutInflater.inflate(R.layout.dialog_match, null)
        etName = rootView.etName
        etStadium = rootView.etStadium
        etDate = rootView.etDate
        etWinner = rootView.etWinner
        builder.setView(rootView)

        etDate.setOnClickListener {
            showDatePicker()
        }

        if (isEditMode()) {
            val match = requireArguments().getSerializable(MainActivity.KEY_MATCH_TO_EDIT) as FootballMatch
            etName.setText(match.name)
            etStadium.setText(match.stadium)
            etDate.setText(match.date)
            etWinner.setText(match.winner)

            builder.setTitle(getString(R.string.dialog_edit_match))
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(requireContext(), { _, year, month, day ->
            etDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            etDate.error = null
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onResume() {
        super.onResume()

        val dialog = dialog as AlertDialog
        val positiveButton = dialog.getButton(Dialog.BUTTON_POSITIVE)

        positiveButton.setOnClickListener {
            if (isInputValid()) {
                if (isEditMode()) {
                    handleMatchEdit()
                } else {
                    handleMatchCreate()
                }
                dialog.dismiss()
            }
        }
    }

    private fun isInputValid(): Boolean {
        var valid = true
        if (etName.text.toString().trim().isEmpty()) {
            etName.error = getString(R.string.error_empty)
            valid = false
        }
        if (etStadium.text.toString().trim().isEmpty()) {
            etStadium.error = getString(R.string.error_empty)
            valid = false
        }
        if (etDate.text.toString().isEmpty()) {
            etDate.error = getString(R.string.error_empty)
            valid = false
        }
        return valid
    }

    private fun handleMatchCreate() {
        matchHandler.matchCreated(FootballMatch(
                null,
                etName.text.toString().trim(),
                etStadium.text.toString().trim(),
                etDate.text.toString(),
                etWinner.text.toString().trim(),
                false
        ))
    }

    private fun handleMatchEdit() {
        val matchToEdit = requireArguments().getSerializable(MainActivity.KEY_MATCH_TO_EDIT) as FootballMatch
        matchToEdit.name = etName.text.toString().trim()
        matchToEdit.stadium = etStadium.text.toString().trim()
        matchToEdit.date = etDate.text.toString()
        matchToEdit.winner = etWinner.text.toString().trim()

        matchHandler.matchUpdated(matchToEdit)
    }
}
