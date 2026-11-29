package org.daystack.phone.helpers

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.HapticFeedbackConstants
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import org.daystack.phone.R
import org.daystack.phone.activities.SimpleActivity
import org.daystack.phone.adapters.RecentCallsAdapter
import org.daystack.phone.extensions.config
import org.daystack.phone.models.RecentCall
import kotlin.math.abs
import kotlin.math.min

/**
 * Swipe right on a Home card to run the right action (green), left for the left action (blue).
 * The card slides aside to show the colour, then springs back. Actions come from Config.
 */
class CallCardSwipe(
    private val activity: SimpleActivity,
    private val adapter: () -> RecentCallsAdapter?
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val radius = activity.resources.displayMetrics.density * 16
    private val iconSize = (activity.resources.displayMetrics.density * 28).toInt()
    private val iconInset = (activity.resources.displayMetrics.density * 24).toInt()
    private val green = ContextCompat.getColor(activity, org.daystack.commons.R.color.ds_green)
    private val blue = ContextCompat.getColor(activity, org.daystack.commons.R.color.ds_blue_msg)
    private var crossed = false

    private fun callAt(vh: RecyclerView.ViewHolder): RecentCall? =
        adapter()?.currentList?.getOrNull(vh.bindingAdapterPosition) as? RecentCall

    private fun actionFor(direction: Int) =
        if (direction == ItemTouchHelper.RIGHT) activity.config.swipeRightAction else activity.config.swipeLeftAction

    override fun getMovementFlags(rv: RecyclerView, vh: RecyclerView.ViewHolder): Int {
        val call = callAt(vh) ?: return 0
        if (call.isUnknownNumber || call.phoneNumber.isBlank()) return 0
        var flags = 0
        if (actionFor(ItemTouchHelper.RIGHT) != SwipeActions.NONE) flags = flags or ItemTouchHelper.RIGHT
        if (actionFor(ItemTouchHelper.LEFT) != SwipeActions.NONE) flags = flags or ItemTouchHelper.LEFT
        return makeMovementFlags(0, flags)
    }

    override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

    override fun getSwipeThreshold(vh: RecyclerView.ViewHolder) = 0.4f

    override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
        val call = callAt(vh)
        val position = vh.bindingAdapterPosition
        // Put the card back before the other app opens; nothing is removed.
        adapter()?.notifyItemChanged(position)
        if (call != null) {
            SwipeActions.perform(activity, actionFor(direction), call.phoneNumber, call.name)
        }
    }

    override fun onChildDraw(
        c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
        dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
    ) {
        val v = vh.itemView
        if (dX != 0f) {
            val progress = min(1f, abs(dX) / (v.width * 0.4f))
            val right = dX > 0
            paint.color = if (right) green else blue
            c.drawRoundRect(RectF(v.left.toFloat(), v.top.toFloat(), v.right.toFloat(), v.bottom.toFloat()), radius, radius, paint)

            val action = actionFor(if (right) ItemTouchHelper.RIGHT else ItemTouchHelper.LEFT)
            val icon = ContextCompat.getDrawable(
                activity,
                if (action == SwipeActions.CALL) R.drawable.ic_phone_vector else org.daystack.commons.R.drawable.ic_sms_vector
            )?.mutate()
            icon?.let {
                it.setTint(0xFFFFFFFF.toInt())
                it.alpha = (min(1f, progress * 2f) * 255).toInt()
                val left = if (right) v.left + iconInset else v.right - iconInset - iconSize
                val top = v.top + (v.height - iconSize) / 2
                it.setBounds(left, top, left + iconSize, top + iconSize)
                it.draw(c)
            }

            if (isCurrentlyActive && progress >= 1f && !crossed) {
                crossed = true
                v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            } else if (progress < 1f) {
                crossed = false
            }
        }
        super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive)
    }
}
