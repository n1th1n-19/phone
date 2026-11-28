package org.daystack.phone.activities

import android.content.Intent
import android.graphics.Typeface
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import org.daystack.commons.activities.BaseSimpleActivity
import org.daystack.commons.extensions.applyColorFilter
import org.daystack.phone.R

open class SimpleActivity : BaseSimpleActivity() {
    override fun getAppIconIDs() = arrayListOf(
        R.mipmap.ic_launcher_red,
        R.mipmap.ic_launcher_pink,
        R.mipmap.ic_launcher_purple,
        R.mipmap.ic_launcher_deep_purple,
        R.mipmap.ic_launcher_indigo,
        R.mipmap.ic_launcher_blue,
        R.mipmap.ic_launcher_light_blue,
        R.mipmap.ic_launcher_cyan,
        R.mipmap.ic_launcher_teal,
        R.mipmap.ic_launcher,
        R.mipmap.ic_launcher_light_green,
        R.mipmap.ic_launcher_lime,
        R.mipmap.ic_launcher_yellow,
        R.mipmap.ic_launcher_amber,
        R.mipmap.ic_launcher_orange,
        R.mipmap.ic_launcher_deep_orange,
        R.mipmap.ic_launcher_brown,
        R.mipmap.ic_launcher_blue_grey,
        R.mipmap.ic_launcher_grey_black
    )

    override fun getAppLauncherName() = getString(R.string.app_launcher_name)

    override fun getRepositoryName() = "Phone"

    /**
     * Wires the shared Home/Keypad bar (R.layout.bottom_nav). Home and Keypad are separate screens
     * that show the same bar, so switching uses no animation and reads as one tab bar.
     */
    fun setupBottomNav(nav: View, keypadSelected: Boolean) {
        val selectedColor = ContextCompat.getColor(this, org.daystack.commons.R.color.ds_label)
        val idleColor = ContextCompat.getColor(this, org.daystack.commons.R.color.ds_label_secondary)

        fun style(indicator: Int, icon: Int, label: Int, selected: Boolean) {
            nav.findViewById<View>(indicator).isVisible = true
            nav.findViewById<View>(indicator).background.alpha = if (selected) 255 else 0
            nav.findViewById<ImageView>(icon).applyColorFilter(if (selected) selectedColor else idleColor)
            nav.findViewById<TextView>(label).apply {
                setTextColor(if (selected) selectedColor else idleColor)
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
            }
        }

        style(R.id.nav_home_indicator, R.id.nav_home_icon, R.id.nav_home_label, !keypadSelected)
        style(R.id.nav_keypad_indicator, R.id.nav_keypad_icon, R.id.nav_keypad_label, keypadSelected)

        nav.findViewById<View>(R.id.nav_home).setOnClickListener {
            if (keypadSelected) {
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                finish()
                overridePendingTransition(0, 0)
            } else {
                (this as? MainActivity)?.onHomeReselected()
            }
        }
        nav.findViewById<View>(R.id.nav_keypad).setOnClickListener {
            if (!keypadSelected) {
                startActivity(Intent(this, DialpadActivity::class.java))
                overridePendingTransition(0, 0)
            }
        }
    }
}
