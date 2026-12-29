package com.auvalys.music.feature.appearance

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.auvalys.music.R

/**
 * WOTAKU's launcher icon: the themed alias and a solid-colour one used when "Dynamic icon colors" is off.
 * Switching enables the new alias before disabling the other, so the app never disappears from the launcher.
 */
object LauncherIcons {
    class Icon(val id: String, val alias: String, val label: Int, val mipmap: Int)

    val all: List<Icon> =
        listOf(
            Icon("default", "LauncherDefault", R.string.look_icon_default, R.mipmap.ic_launcher),
        )

    /** The solid-colour Default (no themed version). */
    private const val STATIC_ALIAS = "LauncherDefaultStatic"

    private fun component(context: Context, alias: String) = ComponentName(context.packageName, "com.auvalys.music.$alias")

    /** Which alias should be the launcher entry for [id] and the dynamic-colour switch. */
    /** Name of the launcher icon [id] ("Bawaan" when unknown). */
    fun labelOf(id: String): Int = (all.firstOrNull { it.id == id } ?: all.first()).label

    fun aliasFor(id: String, dynamicColors: Boolean): String {
        val icon = all.firstOrNull { it.id == id } ?: all.first()
        return if (icon.id == "default" && !dynamicColors) STATIC_ALIAS else icon.alias
    }

    /** Switches the launcher entry. Safe to call repeatedly; failures are swallowed (the old icon stays). */
    fun apply(context: Context, id: String, dynamicColors: Boolean) {
        val pm = context.packageManager
        val target = aliasFor(id, dynamicColors)
        fun enabled(alias: String): Boolean {
            val state = pm.getComponentEnabledSetting(component(context, alias))
            return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED || (state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && alias == "LauncherDefault")
        }
        runCatching {
            // the new entry first, so the app is never missing from the launcher
            if (!enabled(target)) {
                pm.setComponentEnabledSetting(component(context, target), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            }
            for (alias in all.map { it.alias } + STATIC_ALIAS) {
                if (alias != target && enabled(alias)) {
                    pm.setComponentEnabledSetting(component(context, alias), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
                }
            }
        }
    }
}
