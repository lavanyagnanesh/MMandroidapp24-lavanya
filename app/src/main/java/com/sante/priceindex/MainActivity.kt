package com.sante.priceindex

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.sante.priceindex.databinding.ActivityMainBinding
import com.sante.priceindex.utils.LocaleHelper
import com.sante.priceindex.utils.PrefManager
import com.sante.priceindex.utils.ThemeHelper

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var prefManager: PrefManager
    private lateinit var navController: NavController
    private val bottomTabDestinations = setOf(
        R.id.pricesFragment,
        R.id.profitCalculatorFragment,
        R.id.priceBoardFragment,
        R.id.trendsFragment
    )

    override fun attachBaseContext(newBase: Context) {
        val prefs = PrefManager(newBase)
        super.attachBaseContext(LocaleHelper.setLocale(newBase, prefs.getLanguage()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        prefManager = PrefManager(this)
        ThemeHelper.applyTheme(prefManager.isDarkTheme())
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation(savedInstanceState == null)
    }

    private fun setupNavigation(shouldResetGraph: Boolean) {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        if (shouldResetGraph) {
            val graph = navController.navInflater.inflate(R.navigation.nav_graph).apply {
                setStartDestination(if (prefManager.isLoggedIn()) R.id.homeFragment else R.id.signInFragment)
            }
            navController.graph = graph
        }

        binding.tabPrices.setOnClickListener { navigateToTab(R.id.pricesFragment) }
        binding.tabCalculate.setOnClickListener { navigateToTab(R.id.profitCalculatorFragment) }
        binding.tabBoard.setOnClickListener { navigateToTab(R.id.priceBoardFragment) }
        binding.tabTrends.setOnClickListener { navigateToTab(R.id.trendsFragment) }

        binding.topAppBar.setOnMenuItemClickListener { menuItem ->
            if (menuItem.itemId == R.id.profileFragment) {
                if (navController.currentDestination?.id != R.id.profileFragment) {
                    navController.navigate(R.id.profileFragment)
                }
                true
            } else {
                false
            }
        }

        binding.toolbarHome.setOnClickListener {
            if (navController.currentDestination?.id != R.id.homeFragment) {
                navController.navigate(
                    R.id.homeFragment,
                    null,
                    navOptions {
                        launchSingleTop = true
                        popUpTo(R.id.homeFragment) {
                            inclusive = false
                        }
                    }
                )
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val showChrome = destination.id !in setOf(
                R.id.splashFragment,
                R.id.signInFragment,
                R.id.signUpFragment
            )
            binding.appBarLayout.visibility = if (showChrome) View.VISIBLE else View.GONE
            binding.bottomBarCard.visibility = if (showChrome) View.VISIBLE else View.GONE
            updateBottomTabSelection(destination.id.takeIf { it in bottomTabDestinations })
            binding.topAppBar.navigationIcon = null
            binding.topAppBar.setNavigationOnClickListener(null)
        }
    }

    private fun navigateToTab(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return
        navController.navigate(
            destinationId,
            null,
            navOptions {
                launchSingleTop = true
                popUpTo(R.id.homeFragment) {
                    inclusive = false
                }
            }
        )
    }

    private fun updateBottomTabSelection(selectedDestinationId: Int?) {
        styleTab(binding.tabPrices, binding.iconPrices, binding.labelPrices, selectedDestinationId == R.id.pricesFragment)
        styleTab(binding.tabCalculate, binding.iconCalculate, binding.labelCalculate, selectedDestinationId == R.id.profitCalculatorFragment)
        styleTab(binding.tabBoard, binding.iconBoard, binding.labelBoard, selectedDestinationId == R.id.priceBoardFragment)
        styleTab(binding.tabTrends, binding.iconTrends, binding.labelTrends, selectedDestinationId == R.id.trendsFragment)
    }

    private fun styleTab(container: View, icon: ImageView, label: TextView, selected: Boolean) {
        val background = if (selected) R.drawable.bg_bottom_tab_selected else R.drawable.bg_bottom_tab_idle
        val color = if (selected) R.color.phonepe_text else R.color.phonepe_muted
        container.background = ContextCompat.getDrawable(this, background)
        icon.setColorFilter(ContextCompat.getColor(this, color))
        label.setTextColor(ContextCompat.getColor(this, color))
    }
}
