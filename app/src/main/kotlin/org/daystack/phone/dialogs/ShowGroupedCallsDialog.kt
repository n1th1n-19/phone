package org.daystack.phone.dialogs

import androidx.appcompat.app.AlertDialog
import org.daystack.commons.activities.BaseSimpleActivity
import org.daystack.commons.extensions.getAlertDialogBuilder
import org.daystack.commons.extensions.setupDialogStuff
import org.daystack.commons.extensions.viewBinding
import org.daystack.phone.activities.SimpleActivity
import org.daystack.phone.adapters.RecentCallsAdapter
import org.daystack.phone.databinding.DialogShowGroupedCallsBinding
import org.daystack.phone.models.RecentCall

class ShowGroupedCallsDialog(val activity: BaseSimpleActivity, recentCalls: List<RecentCall>) {
    private var dialog: AlertDialog? = null
    private val binding by activity.viewBinding(DialogShowGroupedCallsBinding::inflate)

    init {
        activity.runOnUiThread {
            RecentCallsAdapter(
                activity = activity as SimpleActivity,
                recyclerView = binding.selectGroupedCallsList,
                refreshItemsListener = null,
                showOverflowMenu = false,
                itemClick = {}
            ).apply {
                binding.selectGroupedCallsList.adapter = this
                updateItems(recentCalls)
            }
        }

        activity.getAlertDialogBuilder()
            .apply {
                activity.setupDialogStuff(binding.root, this) { alertDialog ->
                    dialog = alertDialog
                }
            }
    }
}
