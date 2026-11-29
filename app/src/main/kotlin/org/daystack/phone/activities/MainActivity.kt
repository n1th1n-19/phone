package org.daystack.phone.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.graphics.drawable.Icon
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.os.Handler
import android.provider.Settings
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.viewpager.widget.ViewPager
import com.google.android.material.snackbar.Snackbar
import me.grantland.widget.AutofitHelper
import org.daystack.commons.dialogs.ChangeViewTypeDialog
import org.daystack.commons.dialogs.ConfirmationDialog
import org.daystack.commons.dialogs.PermissionRequiredDialog
import org.daystack.commons.dialogs.RadioGroupDialog
import org.daystack.commons.extensions.*
import org.daystack.commons.helpers.*
import org.daystack.commons.models.FAQItem
import org.daystack.commons.models.RadioItem
import org.daystack.commons.models.contacts.Contact
import org.daystack.phone.BuildConfig
import org.daystack.phone.R
import org.daystack.phone.adapters.FavouritesRowAdapter
import org.daystack.phone.adapters.ViewPagerAdapter
import org.daystack.phone.databinding.ActivityMainBinding
import org.daystack.phone.dialogs.ChangeSortingDialog
import org.daystack.phone.dialogs.FilterContactSourcesDialog
import org.daystack.phone.extensions.clearMissedCalls
import org.daystack.phone.extensions.config
import org.daystack.phone.extensions.handleFullScreenNotificationsPermission
import org.daystack.phone.extensions.launchCreateNewContactIntent
import org.daystack.phone.extensions.startCallWithConfirmationCheck
import org.daystack.phone.fragments.ContactsFragment
import org.daystack.phone.fragments.FavoritesFragment
import org.daystack.phone.fragments.MyViewPagerFragment
import org.daystack.phone.fragments.RecentsFragment
import org.daystack.phone.helpers.OPEN_DIAL_PAD_AT_LAUNCH
import org.daystack.phone.helpers.RecentsHelper
import org.daystack.phone.helpers.TAB_KEYPAD
import org.daystack.phone.helpers.tabsList
import org.daystack.phone.models.Events
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class MainActivity : SimpleActivity() {
    override var isSearchBarEnabled = true
    
    private val binding by viewBinding(ActivityMainBinding::inflate)

    private var launchedDialer = false
    private var storedShowTabs = 0
    private var storedFontSize = 0
    private var storedStartNameWithSurname = false
    var cachedContacts = ArrayList<Contact>()
    private var favouritesAdapter: FavouritesRowAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        appLaunched(BuildConfig.APPLICATION_ID)
        setupOptionsMenu()
        refreshMenuItems()
        setupEdgeToEdge(
            padTopSystem = listOf(binding.statusScrim),
            padBottomImeAndSystem = listOf(binding.mainBottomNav.root)
        )
        setupBottomNav(binding.mainBottomNav.root, keypadSelected = false)
        setupHomeHeader()
        // The pager sits above the tab bar, which is not part of the pager's own layout
        binding.mainBottomNav.root.addOnLayoutChangeListener { _, _, top, _, bottom, _, _, _, _ ->
            val barHeight = bottom - top
            val params = binding.mainHolder.layoutParams as ViewGroup.MarginLayoutParams
            if (params.bottomMargin != barHeight) {
                params.bottomMargin = barHeight
                binding.mainHolder.layoutParams = params
            }
        }

        EventBus.getDefault().register(this)
        launchedDialer = savedInstanceState?.getBoolean(OPEN_DIAL_PAD_AT_LAUNCH) ?: false

        if (isDefaultDialer()) {
            checkContactPermissions()

            if (!config.wasOverlaySnackbarConfirmed && !Settings.canDrawOverlays(this)) {
                val snackbar = Snackbar.make(
                    binding.mainHolder,
                    R.string.allow_displaying_over_other_apps,
                    Snackbar.LENGTH_INDEFINITE
                ).setAction(R.string.ok) {
                    config.wasOverlaySnackbarConfirmed = true
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                }

                snackbar.setBackgroundTint(getProperBackgroundColor().darkenColor())
                snackbar.setTextColor(getProperTextColor())
                snackbar.setActionTextColor(getProperTextColor())
                snackbar.show()
            }

            handleFullScreenNotificationsPermission { granted ->
                if (!granted) {
                    toast(org.daystack.commons.R.string.notifications_disabled)
                }
            }
        } else {
            launchSetDefaultDialerIntent()
        }

        if (isQPlus() && (config.blockUnknownNumbers || config.blockHiddenNumbers)) {
            setDefaultCallerIdApp()
        }

        setupTabs()
        Contact.sorting = config.sorting
    }

    override fun onResume() {
        super.onResume()
        if (storedShowTabs != config.showTabs) {
            config.lastUsedViewPagerPage = 0
            System.exit(0)
            return
        }

        updateMenuColors()
        styleHomeHeader()
        binding.statusScrim.setBackgroundColor(getProperBackgroundColor())
        updateTextColors(binding.mainHolder)
        setupTabColors()

        getAllFragments().forEach {
            it?.setupColors(getProperTextColor(), getProperPrimaryColor(), getProperPrimaryColor())
        }

        val configStartNameWithSurname = config.startNameWithSurname
        if (storedStartNameWithSurname != configStartNameWithSurname) {
            getContactsFragment()?.startNameWithSurnameChanged(configStartNameWithSurname)
            getFavoritesFragment()?.startNameWithSurnameChanged(configStartNameWithSurname)
            storedStartNameWithSurname = config.startNameWithSurname
        }

        if (!binding.mainMenu.isSearchOpen) {
            refreshItems(true)
        }

        val configFontSize = config.fontSize
        if (storedFontSize != configFontSize) {
            getAllFragments().forEach {
                it?.fontSizeChanged()
            }
        }

        checkShortcuts()
        Handler().postDelayed({
            getRecentsFragment()?.refreshItems()
        }, 2000)
    }

    override fun onPause() {
        super.onPause()
        storedShowTabs = config.showTabs
        storedStartNameWithSurname = config.startNameWithSurname
        config.lastUsedViewPagerPage = binding.viewPager.currentItem
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        // we don't really care about the result, the app can work without being the default Dialer too
        if (requestCode == REQUEST_CODE_SET_DEFAULT_DIALER) {
            checkContactPermissions()
        } else if (requestCode == REQUEST_CODE_SET_DEFAULT_CALLER_ID && resultCode != Activity.RESULT_OK) {
            toast(R.string.must_make_default_caller_id_app, length = Toast.LENGTH_LONG)
            baseConfig.blockUnknownNumbers = false
            baseConfig.blockHiddenNumbers = false
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(OPEN_DIAL_PAD_AT_LAUNCH, launchedDialer)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        refreshItems()
    }

    override fun onBackPressedCompat(): Boolean {
        return if (binding.mainMenu.isSearchOpen) {
            binding.mainMenu.closeSearch()
            true
        } else if (visibleTabs().getOrNull(binding.viewPager.currentItem) == TAB_CONTACTS && TAB_CALL_HISTORY in visibleTabs()) {
            // Contacts opens from Home, so Back returns there
            binding.mainTabsHolder.getTabAt(positionOf(TAB_CALL_HISTORY))?.select()
            true
        } else {
            false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    private fun refreshMenuItems() {
        val currentFragment = getCurrentFragment()
        binding.mainMenu.requireToolbar().menu.apply {
            findItem(R.id.clear_call_history).isVisible = currentFragment == getRecentsFragment()
            findItem(R.id.sort).isVisible = currentFragment != getRecentsFragment()
            findItem(R.id.filter).isVisible = currentFragment != getRecentsFragment()
            findItem(R.id.create_new_contact).isVisible = currentFragment == getContactsFragment()
            findItem(R.id.change_view_type).isVisible = currentFragment == getFavoritesFragment()
            findItem(R.id.column_count).isVisible = currentFragment == getFavoritesFragment() && config.viewType == VIEW_TYPE_GRID
        }
    }

    private fun setupOptionsMenu() {
        binding.mainMenu.apply {
            requireToolbar().inflateMenu(R.menu.menu)
            toggleHideOnScroll(false)
            setupMenu()

            // While searching, chips and favourites make way so the results have the room
            onSearchOpenListener = {
                this@MainActivity.binding.mainHomeHeader.homeHeaderBlock.visibility = android.view.View.GONE
            }

            onSearchClosedListener = {
                getAllFragments().forEach {
                    it?.onSearchQueryChanged("")
                }
                updateLargeTitle()
            }

            onSearchTextChangedListener = { text ->
                getCurrentFragment()?.onSearchQueryChanged(text)
            }

            requireToolbar().setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.clear_call_history -> clearCallHistory()
                    R.id.create_new_contact -> launchCreateNewContactIntent()
                    R.id.sort -> showSortingDialog(showCustomSorting = getCurrentFragment() is FavoritesFragment)
                    R.id.filter -> showFilterDialog()
                    R.id.settings -> launchSettings()
                    R.id.change_view_type -> changeViewType()
                    R.id.column_count -> changeColumnCount()
                    R.id.about -> launchAbout()
                    else -> return@setOnMenuItemClickListener false
                }
                return@setOnMenuItemClickListener true
            }
        }
    }

    private fun changeColumnCount() {
        val items = ArrayList<RadioItem>()
        for (i in 1..CONTACTS_GRID_MAX_COLUMNS_COUNT) {
            items.add(RadioItem(i, resources.getQuantityString(R.plurals.column_counts, i, i)))
        }

        val currentColumnCount = config.contactsGridColumnCount
        RadioGroupDialog(this, ArrayList(items), currentColumnCount) {
            val newColumnCount = it as Int
            if (currentColumnCount != newColumnCount) {
                config.contactsGridColumnCount = newColumnCount
                getFavoritesFragment()?.columnCountChanged()
            }
        }
    }

    private fun changeViewType() {
        ChangeViewTypeDialog(this) {
            refreshMenuItems()
            getFavoritesFragment()?.refreshItems()
        }
    }

    private fun updateMenuColors() {
        binding.mainMenu.updateColors()
    }

    private fun checkContactPermissions() {
        handlePermission(PERMISSION_READ_CONTACTS) {
            initFragments()
        }
    }

    private fun clearCallHistory() {
        val confirmationText = "${getString(R.string.clear_history_confirmation)}\n\n${getString(R.string.cannot_be_undone)}"
        ConfirmationDialog(this, confirmationText) {
            RecentsHelper(this).removeAllRecentCalls(this) {
                runOnUiThread {
                    getRecentsFragment()?.refreshItems(invalidate = true)
                }
            }
        }
    }

    @SuppressLint("NewApi")
    private fun checkShortcuts() {
        val appIconColor = config.appIconColor
        if (isNougatMR1Plus() && config.lastHandledShortcutColor != appIconColor) {
            val launchDialpad = getLaunchDialpadShortcut(appIconColor)

            try {
                shortcutManager.dynamicShortcuts = listOf(launchDialpad)
                config.lastHandledShortcutColor = appIconColor
            } catch (ignored: Exception) {
            }
        }
    }

    @SuppressLint("NewApi")
    private fun getLaunchDialpadShortcut(appIconColor: Int): ShortcutInfo {
        val newEvent = getString(R.string.dialpad)
        val drawable = resources.getDrawable(R.drawable.shortcut_dialpad)
        (drawable as LayerDrawable).findDrawableByLayerId(R.id.shortcut_dialpad_background).applyColorFilter(appIconColor)
        val bmp = drawable.convertToBitmap()

        val intent = Intent(this, DialpadActivity::class.java)
        intent.action = Intent.ACTION_VIEW
        return ShortcutInfo.Builder(this, "launch_dialpad")
            .setShortLabel(newEvent)
            .setLongLabel(newEvent)
            .setIcon(Icon.createWithBitmap(bmp))
            .setIntent(intent)
            .build()
    }

    private fun setupTabColors() {
        val activeView = binding.mainTabsHolder.getTabAt(binding.viewPager.currentItem)?.customView
        updateBottomTabItemColors(activeView, true, getSelectedTabDrawableIds()[binding.viewPager.currentItem])

        getInactiveTabIndexes(binding.viewPager.currentItem).forEach { index ->
            val inactiveView = binding.mainTabsHolder.getTabAt(index)?.customView
            updateBottomTabItemColors(inactiveView, false, getDeselectedTabDrawableIds()[index])
        }

        val bottomBarColor = getBottomNavigationBackgroundColor()
        binding.mainTabsHolder.setBackgroundColor(bottomBarColor)
    }

    private fun getInactiveTabIndexes(activeIndex: Int) = (0 until binding.mainTabsHolder.tabCount).filter { it != activeIndex }

    private fun visibleTabs() = tabsList.filter { config.showTabs and it != 0 }

    private fun positionOf(tab: Int) = visibleTabs().indexOf(tab)

    private fun tabsWithKeypad() = visibleTabs() + TAB_KEYPAD

    private fun getSelectedTabDrawableIds(): List<Int> = tabsWithKeypad().map {
        when (it) {
            TAB_CONTACTS -> R.drawable.ic_person_vector
            TAB_KEYPAD -> R.drawable.ic_dialpad_vector
            else -> R.drawable.ic_clock_filled_vector
        }
    }

    private fun getDeselectedTabDrawableIds(): ArrayList<Int> = ArrayList(tabsWithKeypad().map {
        when (it) {
            TAB_CONTACTS -> R.drawable.ic_person_outline_vector
            TAB_KEYPAD -> R.drawable.ic_dialpad_vector
            else -> R.drawable.ic_clock_vector
        }
    })

    private fun initFragments() {
        binding.viewPager.offscreenPageLimit = 2
        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

            override fun onPageSelected(position: Int) {
                binding.mainTabsHolder.getTabAt(position)?.select()
                getAllFragments().forEach {
                    it?.finishActMode()
                }
                refreshMenuItems()
                updateLargeTitle()
            }
        })

        // selecting the proper tab sometimes glitches, add an extra selector to make sure we have it right
        binding.mainTabsHolder.onGlobalLayout {
            Handler().postDelayed({
                var wantedTab = getDefaultTab()

                // open the Recents tab if we got here by clicking a missed call notification
                if (intent.action == Intent.ACTION_VIEW && config.showTabs and TAB_CALL_HISTORY > 0) {
                    wantedTab = positionOf(TAB_CALL_HISTORY)
                }

                binding.mainTabsHolder.getTabAt(wantedTab)?.select()
                refreshMenuItems()
            }, 100L)
        }

        binding.viewPager.onGlobalLayout {
            refreshMenuItems()
        }

        if (config.openDialPadAtLaunch && !launchedDialer) {
            launchDialpad()
            launchedDialer = true
        }
    }

    private fun setupTabs() {
        binding.viewPager.adapter = null
        binding.mainTabsHolder.removeAllTabs()
        tabsList.forEach { value ->
            if (config.showTabs and value != 0) {
                binding.mainTabsHolder.newTab().setCustomView(R.layout.bottom_tablayout_item).apply {
                    customView?.findViewById<ImageView>(R.id.tab_item_icon)?.setImageDrawable(getTabIcon(value))
                    customView?.findViewById<TextView>(R.id.tab_item_label)?.text = getTabLabel(value)
                    AutofitHelper.create(customView?.findViewById(R.id.tab_item_label))
                    binding.mainTabsHolder.addTab(this)
                }
            }
        }

        binding.mainTabsHolder.newTab().setCustomView(R.layout.bottom_tablayout_item).apply {
            customView?.findViewById<ImageView>(R.id.tab_item_icon)?.setImageDrawable(getTabIcon(TAB_KEYPAD))
            customView?.findViewById<TextView>(R.id.tab_item_label)?.text = getTabLabel(TAB_KEYPAD)
            AutofitHelper.create(customView?.findViewById(R.id.tab_item_label))
            binding.mainTabsHolder.addTab(this)
        }

        binding.mainTabsHolder.onTabSelectionChanged(
            tabUnselectedAction = {
                updateBottomTabItemColors(it.customView, false, getDeselectedTabDrawableIds()[it.position])
            },
            tabSelectedAction = {
                if (it.position == visibleTabs().size) {
                    // Keypad is an action, not a page: open it and keep the current page selected
                    launchDialpad()
                    binding.mainTabsHolder.getTabAt(binding.viewPager.currentItem)?.select()
                } else {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                    binding.viewPager.currentItem = it.position
                    updateBottomTabItemColors(it.customView, true, getSelectedTabDrawableIds()[it.position])

                    if (it.position == positionOf(TAB_CALL_HISTORY)) {
                        clearMissedCalls()
                    }
                }
            }
        )

        binding.mainTabsHolder.beGoneIf(binding.mainTabsHolder.tabCount == 1)
        storedShowTabs = config.showTabs
        storedStartNameWithSurname = config.startNameWithSurname
    }

    private fun getTabIcon(tab: Int): Drawable {
        val drawableId = when (tab) {
            TAB_CONTACTS -> R.drawable.ic_person_vector
            TAB_KEYPAD -> R.drawable.ic_dialpad_vector
            else -> R.drawable.ic_clock_vector
        }

        return resources.getColoredDrawableWithColor(drawableId, getProperTextColor())
    }

    private fun getTabLabel(tab: Int): String {
        val stringId = when (tab) {
            TAB_CONTACTS -> R.string.contacts_tab
            TAB_KEYPAD -> R.string.dialpad
            else -> R.string.call_history_tab
        }

        return resources.getString(stringId)
    }

    private fun refreshItems(openLastTab: Boolean = false) {
        if (isDestroyed || isFinishing) {
            return
        }

        binding.apply {
            if (viewPager.adapter == null) {
                viewPager.adapter = ViewPagerAdapter(this@MainActivity)
                viewPager.currentItem = getDefaultTab()
                viewPager.onGlobalLayout {
                    refreshFragments()
                }
            } else {
                refreshFragments()
            }
        }
    }

    private fun launchDialpad() {
        Intent(applicationContext, DialpadActivity::class.java).apply {
            startActivity(this)
        }
    }

    fun expandHeader() {
        binding.mainMenu.expandNow()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Coming back from Keypad through the Home button: show the call history, not a leftover Contacts page
        showHomePage()
    }

    private fun showHomePage() {
        binding.mainTabsHolder.getTabAt(positionOf(TAB_CALL_HISTORY))?.select()
    }

    fun onHomeReselected() {
        if (visibleTabs().getOrNull(binding.viewPager.currentItem) == TAB_CONTACTS) showHomePage()
        getCurrentFragment()?.scrollListToTop()
        binding.mainMenu.expandNow()
    }

    private fun updateLargeTitle() {
        val tab = visibleTabs().getOrNull(binding.viewPager.currentItem) ?: return
        binding.mainMenu.setLargeTitle(null)
        // Chips and favourites belong to Home (call history); Contacts shows only the search pill
        binding.mainHomeHeader.homeHeaderBlock.visibility =
            if (tab == TAB_CALL_HISTORY) android.view.View.VISIBLE else android.view.View.GONE
        // The header is shared by all pages: reopen it when the new page is at the top of its list
        if (getCurrentFragment()?.listScrollOffset() == 0) {
            binding.mainMenu.expandNow()
        }
    }

    private fun setupHomeHeader() {
        val header = binding.mainHomeHeader
        val filters = mapOf(
            header.chipAll.id to RecentsFragment.FILTER_ALL,
            header.chipMissed.id to RecentsFragment.FILTER_MISSED,
            header.chipContacts.id to RecentsFragment.FILTER_CONTACTS,
            header.chipUnknown.id to RecentsFragment.FILTER_UNKNOWN
        )
        header.homeChips.setOnCheckedStateChangeListener { _, checkedIds ->
            getRecentsFragment()?.setFilter(filters[checkedIds.firstOrNull()] ?: RecentsFragment.FILTER_ALL)
        }
        header.viewContactsButton.setOnClickListener {
            binding.mainTabsHolder.getTabAt(positionOf(TAB_CONTACTS))?.select()
        }
        header.favouritesToggle.setOnClickListener {
            val show = header.favouritesList.visibility != android.view.View.VISIBLE
            header.favouritesList.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
            header.favouritesChevron.setImageResource(
                if (show) R.drawable.ic_chevron_up_vector else R.drawable.ic_chevron_down_vector
            )
            styleHomeHeader()
        }
        favouritesAdapter = FavouritesRowAdapter(emptyList(), getProperTextColor()) { contact ->
            val number = (contact.phoneNumbers.firstOrNull { it.isPrimary } ?: contact.phoneNumbers.firstOrNull())?.value
            if (number != null) startCallWithConfirmationCheck(number, contact.getNameToDisplay())
        }
        header.favouritesList.adapter = favouritesAdapter
        binding.mainMenu.updateHintText(getString(org.daystack.commons.R.string.search_contacts))
        styleHomeHeader()
    }

    private fun styleHomeHeader() {
        val header = binding.mainHomeHeader
        val label = getColor(org.daystack.commons.R.color.ds_label)
        val selectedFill = getColor(org.daystack.commons.R.color.ds_bg_card_pressed)
        val stroke = getColor(org.daystack.commons.R.color.ds_separator)
        val checked = intArrayOf(android.R.attr.state_checked)
        listOf(header.chipAll, header.chipMissed, header.chipContacts, header.chipUnknown).forEach { chip ->
            chip.chipBackgroundColor = ColorStateList(arrayOf(checked, intArrayOf()), intArrayOf(selectedFill, getColor(org.daystack.commons.R.color.ds_bg_grouped)))
            chip.chipStrokeColor = ColorStateList(arrayOf(checked, intArrayOf()), intArrayOf(Color.TRANSPARENT, stroke))
            chip.chipStrokeWidth = resources.displayMetrics.density
            chip.setTextColor(label)
            chip.checkedIconTint = ColorStateList.valueOf(label)
        }
        header.favouritesTitle.setTextColor(label)
        header.favouritesChevron.applyColorFilter(label)
        header.viewContactsButton.backgroundTintList = ColorStateList.valueOf(selectedFill)
        header.viewContactsButton.setTextColor(label)
    }

    private fun updateFavourites() {
        if (isDestroyed || isFinishing) return
        val header = binding.mainHomeHeader
        val favourites = cachedContacts
            .filter { it.starred == 1 && it.phoneNumbers.isNotEmpty() }
            .distinctBy { c -> c.phoneNumbers.first().normalizedNumber.filter(Char::isDigit).takeLast(10) }
            .sortedBy { it.getNameToDisplay().lowercase() }
        val hasFavourites = favourites.isNotEmpty()
        favouritesAdapter?.update(favourites, getProperTextColor())
        header.favouritesTitle.visibility = if (hasFavourites) android.view.View.VISIBLE else android.view.View.GONE
        header.favouritesChevron.visibility = if (hasFavourites) android.view.View.VISIBLE else android.view.View.GONE
        header.favouritesToggle.isEnabled = hasFavourites
        if (!hasFavourites) header.favouritesList.visibility = android.view.View.GONE
    }

    fun refreshFragments() {
        updateLargeTitle()
        cacheContacts()
        getContactsFragment()?.refreshItems()
        getFavoritesFragment()?.refreshItems()
        getRecentsFragment()?.refreshItems()
    }

    private fun getAllFragments(): ArrayList<MyViewPagerFragment<*>?> {
        val fragments = arrayListOf<MyViewPagerFragment<*>?>()
        visibleTabs().forEach {
            fragments.add(
                when (it) {
                    TAB_CONTACTS -> getContactsFragment()
                    TAB_FAVORITES -> getFavoritesFragment()
                    else -> getRecentsFragment()
                }
            )
        }

        return fragments
    }

    private fun getCurrentFragment(): MyViewPagerFragment<*>? = getAllFragments().getOrNull(binding.viewPager.currentItem)

    private fun getContactsFragment(): ContactsFragment? = findViewById(R.id.contacts_fragment)

    private fun getFavoritesFragment(): FavoritesFragment? = findViewById(R.id.favorites_fragment)

    private fun getRecentsFragment(): RecentsFragment? = findViewById(R.id.recents_fragment)

    private fun getDefaultTab(): Int {
        val visible = visibleTabs()
        return when (config.defaultTab) {
            TAB_LAST_USED -> if (config.lastUsedViewPagerPage < visible.size) config.lastUsedViewPagerPage else 0
            else -> visible.indexOf(config.defaultTab).coerceAtLeast(0)
        }
    }

    private fun launchSettings() {
        hideKeyboard()
        startActivity(Intent(applicationContext, SettingsActivity::class.java))
    }

    private fun launchAbout() {
        val licenses = LICENSE_GLIDE or LICENSE_INDICATOR_FAST_SCROLL or LICENSE_AUTOFITTEXTVIEW or
            LICENSE_INTER or LICENSE_DOTO or LICENSE_SPACE_MONO

        val faqItems = arrayListOf(
            FAQItem(R.string.faq_1_title, R.string.faq_1_text),
            FAQItem(R.string.faq_2_title, R.string.faq_2_text),
            FAQItem(R.string.faq_3_title, R.string.faq_3_text),
            FAQItem(R.string.faq_9_title_commons, R.string.faq_9_text_commons)
        )

        startAboutActivity(R.string.app_name, licenses, BuildConfig.VERSION_NAME, faqItems, true)
    }

    private fun showSortingDialog(showCustomSorting: Boolean) {
        ChangeSortingDialog(this, showCustomSorting) {
            getFavoritesFragment()?.refreshItems {
                if (binding.mainMenu.isSearchOpen) {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                }
            }

            getContactsFragment()?.refreshItems {
                if (binding.mainMenu.isSearchOpen) {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                }
            }
        }
    }

    private fun showFilterDialog() {
        FilterContactSourcesDialog(this) {
            getFavoritesFragment()?.refreshItems {
                if (binding.mainMenu.isSearchOpen) {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                }
            }

            getContactsFragment()?.refreshItems {
                if (binding.mainMenu.isSearchOpen) {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                }
            }

            getRecentsFragment()?.refreshItems {
                if (binding.mainMenu.isSearchOpen) {
                    getCurrentFragment()?.onSearchQueryChanged(binding.mainMenu.getCurrentQuery())
                }
            }
        }
    }

    fun cacheContacts() {
        val privateCursor = getMyContactsCursor(favoritesOnly = false, withPhoneNumbersOnly = true)
        ContactsHelper(this).getContacts(getAll = true, showOnlyContactsWithNumbers = true) { contacts ->
            if (SMT_PRIVATE !in config.ignoredContactSources) {
                val privateContacts = MyContactsContentProvider.getContacts(this, privateCursor)
                if (privateContacts.isNotEmpty()) {
                    contacts.addAll(privateContacts)
                    contacts.sort()
                }
            }

            try {
                cachedContacts.clear()
                cachedContacts.addAll(contacts)
            } catch (ignored: Exception) {
            }
            runOnUiThread { updateFavourites() }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun refreshCallLog(event: Events.RefreshCallLog) {
        getRecentsFragment()?.refreshItems()
    }
}
