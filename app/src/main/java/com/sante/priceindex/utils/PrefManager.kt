package com.sante.priceindex.utils

import android.content.Context
import android.content.SharedPreferences

class PrefManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sante_prefs", Context.MODE_PRIVATE)

    fun saveUser(vendorName: String, shopName: String) {
        prefs.edit().apply {
            putString("vendor_name", vendorName)
            putString("shop_name", shopName)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun registerUser(name: String, phone: String, password: String, shopName: String) {
        prefs.edit().apply {
            putString("registered_name", name)
            putString("registered_phone", phone)
            putString("registered_password", password)
            putString("registered_shop", shopName)
            apply()
        }
    }

    fun hasRegisteredUser(): Boolean {
        return prefs.getString("registered_phone", null)?.isNotBlank() == true &&
            prefs.getString("registered_password", null)?.isNotBlank() == true
    }

    fun validateCredentials(phone: String, password: String): Boolean {
        val savedPhone = prefs.getString("registered_phone", null)
        val savedPassword = prefs.getString("registered_password", null)
        return phone == savedPhone && password == savedPassword
    }

    fun loginRegisteredUser(): Boolean {
        if (!hasRegisteredUser()) return false

        val name = prefs.getString("registered_name", "Vendor") ?: "Vendor"
        val shop = prefs.getString("registered_shop", "My Shop") ?: "My Shop"
        saveUser(name, shop)
        return true
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)
    
    fun getVendorName(): String = prefs.getString("vendor_name", "Vendor") ?: "Vendor"

    fun getShopName(): String = prefs.getString("shop_name", "My Shop") ?: "My Shop"

    fun isFirstLaunch(): Boolean {
        val isFirst = prefs.getBoolean("first_launch", true)
        if (isFirst) {
            prefs.edit().putBoolean("first_launch", false).apply()
        }
        return isFirst
    }

    fun logout() {
        prefs.edit().apply {
            putBoolean("is_logged_in", false)
            putString("vendor_name", "")
            putString("shop_name", "")
            apply()
        }
    }

    fun setThemeMode(isDark: Boolean) {
        prefs.edit().putBoolean("is_dark_theme", isDark).apply()
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean("is_dark_theme", false)

    fun setLanguage(langCode: String) {
        prefs.edit().putString("language_code", langCode).apply()
    }

    fun getLanguage(): String = prefs.getString("language_code", "en") ?: "en"
}
