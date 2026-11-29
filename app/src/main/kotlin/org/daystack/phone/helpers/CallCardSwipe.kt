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
    private var armed = false
    private var armedRight = true
    private var armedCall: RecentCall? = null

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

    // Never reached: the action fires on release (see onChildDrawOver) so the card is never swiped away.
    override fun getSwipeThreshold(vh: RecyclerView.ViewHolder) = 10f

    override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {}

    // The card itself stays put; the colour is drawn over it.
    override fun onChildDraw(
        c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
        dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
    ) = super.onChildDraw(c, rv, vh, 0f, dY, actionState, isCurrentlyActive)

    override fun onChildDrawOver(
        c: Canvas, rv: RecyclerView, vh: RecyclerView.ViewHolder,
        dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean
    ) {
        val v = vh.itemView
        val right = dX > 0
        if (dX != 0f) {
            val progress = min(1f, abs(dX) / (v.width * 0.4f))
            val filled = progress * v.width
            val card = RectF(v.left.toFloat(), v.top.toFloat(), v.right.toFloat(), v.bottom.toFloat())
            paint.color = if (right) green else blue
            c.save()
            if (right) c.clipRect(card.left, card.top, card.left + filled, card.bottom)
            else c.clipRect(card.right - filled, card.top, card.right, card.bottom)
            c.drawRoundRect(card, radius, radius, paint)
            c.restore()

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

            if (isCurrentlyActive) {
                armedRight = right
                val nowArmed = progress >= 1f
                if (nowArmed && !armed) v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                armed = nowArmed
                armedCall = callAt(vh)
            }
        }
        // Finger lifted while past the threshold: run the action once, the fill then fades back.
        if (!isCurrentlyActive && armed) {
            armed = false
            armedCall?.let {
                val action = actionFor(if (armedRight) ItemTouchHelper.RIGHT else ItemTouchHelper.LEFT)
                SwipeActions.perform(activity, action, it.phoneNumber, it.name)
            }
        }
        super.onChildDrawOver(c, rv, vh, 0f, dY, actionState, isCurrentlyActive)
    }
}
