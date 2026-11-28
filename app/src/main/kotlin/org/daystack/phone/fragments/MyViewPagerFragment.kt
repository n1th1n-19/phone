package org.daystack.phone.fragments

import android.content.Context
import android.util.AttributeSet
import android.widget.RelativeLayout
import org.daystack.commons.adapters.MyRecyclerViewAdapter
import org.daystack.commons.extensions.getProperPrimaryColor
import org.daystack.commons.extensions.getProperTextColor
import org.daystack.commons.extensions.getTextSize
import org.daystack.commons.helpers.SORT_BY_FIRST_NAME
import org.daystack.commons.helpers.SORT_BY_SURNAME
import androidx.recyclerview.widget.RecyclerView
import org.daystack.commons.views.MyRecyclerView
import org.daystack.commons.views.MySearchMenu
import org.daystack.phone.activities.MainActivity
import org.daystack.phone.activities.SimpleActivity
import org.daystack.phone.adapters.ContactsAdapter
import org.daystack.phone.adapters.RecentCallsAdapter
import org.daystack.phone.databinding.FragmentLettersLayoutBinding
import org.daystack.phone.databinding.FragmentRecentsBinding
import org.daystack.phone.extensions.config
import org.daystack.phone.helpers.Config

abstract class MyViewPagerFragment<BINDING : MyViewPagerFragment.InnerBinding>(context: Context, attributeSet: AttributeSet) :
    RelativeLayout(context, attributeSet) {
    protected var activity: SimpleActivity? = null
    protected lateinit var innerBinding: BINDING
    private lateinit var config: Config

    fun setupFragment(activity: SimpleActivity) {
        config = activity.config
        if (this.activity == null) {
            this.activity = activity

            setupFragment()
            setupColors(activity.getProperTextColor(), activity.getProperPrimaryColor(), activity.getProperPrimaryColor())
        }
    }

    private var headerAttached = false

    private fun listView(): MyRecyclerView? =
        if (::innerBinding.isInitialized) innerBinding.fragmentList ?: innerBinding.recentsList else null

    /** Absolute scroll offset of this page's list, used to size the large-title header. */
    fun listScrollOffset(): Int = listView()?.computeVerticalScrollOffset() ?: 0

    /** Makes the large-title header follow this page's list. Safe to call more than once. */
    fun attachHeader(header: MySearchMenu, isCurrentPage: () -> Boolean) {
        val list = listView() ?: return
        if (headerAttached) return
        headerAttached = true
        list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (isCurrentPage()) header.onListScrolled(recyclerView.computeVerticalScrollOffset())
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE && isCurrentPage()) {
                    val delta = header.snapDelta()
                    if (delta != 0) recyclerView.smoothScrollBy(0, delta)
                }
            }
        })
    }

    fun startNameWithSurnameChanged(startNameWithSurname: Boolean) {
        if (this !is RecentsFragment) {
            (innerBinding.fragmentList?.adapter as? ContactsAdapter)?.apply {
                config.sorting = if (startNameWithSurname) SORT_BY_SURNAME else SORT_BY_FIRST_NAME
                (this@MyViewPagerFragment.activity!! as MainActivity).refreshFragments()
            }
        }
    }

    fun finishActMode() {
        (innerBinding.fragmentList?.adapter as? MyRecyclerViewAdapter)?.finishActMode()
        (innerBinding.recentsList?.adapter as? MyRecyclerViewAdapter)?.finishActMode()
    }

    fun fontSizeChanged() {
        if (this is RecentsFragment) {
            (innerBinding.recentsList.adapter as? RecentCallsAdapter)?.apply {
                fontSize = activity.getTextSize()
                notifyDataSetChanged()
            }
        } else {
            (innerBinding.fragmentList?.adapter as? ContactsAdapter)?.apply {
                fontSize = activity.getTextSize()
                notifyDataSetChanged()
            }
        }
    }

    abstract fun setupFragment()

    abstract fun setupColors(textColor: Int, primaryColor: Int, properPrimaryColor: Int)

    abstract fun onSearchClosed()

    abstract fun onSearchQueryChanged(text: String)

    interface InnerBinding {
        val fragmentList: MyRecyclerView?
        val recentsList: MyRecyclerView?
    }

    class LettersInnerBinding(val binding: FragmentLettersLayoutBinding) : InnerBinding {
        override val fragmentList: MyRecyclerView = binding.fragmentList
        override val recentsList = null
    }

    class RecentsInnerBinding(val binding: FragmentRecentsBinding) : InnerBinding {
        override val fragmentList = null
        override val recentsList = binding.recentsList
    }
}
