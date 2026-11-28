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
import org.daystack.commons.views.MyRecyclerView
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

    private fun listView(): MyRecyclerView? =
        if (::innerBinding.isInitialized) innerBinding.fragmentList ?: innerBinding.recentsList else null

    /** Absolute scroll offset of this page's list. */
    fun listScrollOffset(): Int = listView()?.computeVerticalScrollOffset() ?: 0

    fun scrollListToTop() {
        listView()?.smoothScrollToPosition(0)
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
