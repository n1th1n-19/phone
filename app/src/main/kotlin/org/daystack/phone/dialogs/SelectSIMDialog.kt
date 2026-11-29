package org.daystack.phone.dialogs

import android.annotation.SuppressLint
import android.telecom.PhoneAccountHandle
import androidx.appcompat.app.AlertDialog
import org.daystack.commons.activities.BaseSimpleActivity
import org.daystack.commons.extensions.beGoneIf
import org.daystack.commons.extensions.getAlertDialogBuilder
import org.daystack.commons.extensions.getProperTextColor
import org.daystack.commons.extensions.setupDialogStuff
import org.daystack.commons.extensions.viewBinding
import org.daystack.phone.R
import org.daystack.phone.databinding.DialogSelectSimBinding
import org.daystack.phone.databinding.ItemSimOptionBinding
import org.daystack.phone.extensions.config
import org.daystack.phone.extensions.getAvailableSIMCardLabels

@SuppressLint("MissingPermission")
class SelectSIMDialog(
    val activity: BaseSimpleActivity,
    val phoneNumber: String,
    onDismiss: () -> Unit = {},
    val callback: (handle: PhoneAccountHandle?) -> Unit
) {
    private var dialog: AlertDialog? = null
    private val binding by activity.viewBinding(DialogSelectSimBinding::inflate)

    init {
        binding.selectSimRememberHolder.setOnClickListener {
            binding.selectSimRemember.toggle()
        }

        val textColor = activity.getProperTextColor()
        activity.getAvailableSIMCardLabels().forEachIndexed { index, sim ->
            val row = ItemSimOptionBinding.inflate(activity.layoutInflater, binding.selectSimList, false)
            row.simOptionName.text = activity.getString(R.string.sim_option_name, index + 1, sim.label.substringBefore(" ("))
            row.simOptionNumber.text = sim.phoneNumber
            row.simOptionNumber.beGoneIf(sim.phoneNumber.isBlank())
            row.simOptionIndex.text = (index + 1).toString()
            if (sim.color != 0) row.simOptionIcon.setColorFilter(sim.color)
            row.simOptionName.setTextColor(textColor)
            row.simOptionNumber.setTextColor(textColor)
            row.root.contentDescription = row.simOptionName.text
            row.root.setOnClickListener { selectedSIM(sim.handle) }
            binding.selectSimList.addView(row.root)
        }
        binding.selectSimCancel.setOnClickListener { dialog?.dismiss() }

        activity.getAlertDialogBuilder()
            .apply {
                activity.setupDialogStuff(binding.root, this) { alertDialog ->
                    dialog = alertDialog
                }
            }

        dialog?.setOnDismissListener {
            onDismiss()
        }
    }

    private fun selectedSIM(handle: PhoneAccountHandle) {
        if (binding.selectSimRemember.isChecked) {
            activity.config.saveCustomSIM(phoneNumber, handle)
        }

        callback(handle)
        dialog?.dismiss()
    }
}
