package com.example.branding

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.R

enum class LauncherIconStyle(
    val aliasClassName: String,
    val labelAr: String,
    val previewDrawableRes: Int
) {
    VOLT("com.example.LauncherVolt", "أخضر فولت", R.drawable.ic_ironbike_logo),
    RED("com.example.LauncherRed", "أحمر ناري", R.drawable.ic_ironbike_logo_red),
    GOLD("com.example.LauncherGold", "ذهبي فاخر", R.drawable.ic_ironbike_logo_gold),
    STEEL("com.example.LauncherSteel", "أزرق حديدي", R.drawable.ic_ironbike_logo_steel);

    companion object {
        fun getActiveStyle(context: Context): LauncherIconStyle {
            val pm = context.packageManager
            for (style in entries) {
                val state = pm.getComponentEnabledSetting(
                    ComponentName(context.packageName, style.aliasClassName)
                )
                if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                    return style
                }
            }
            return VOLT
        }

        fun setActiveStyle(context: Context, selected: LauncherIconStyle) {
            val pm = context.packageManager
            entries.forEach { style ->
                val newState = if (style == selected) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                pm.setComponentEnabledSetting(
                    ComponentName(context.packageName, style.aliasClassName),
                    newState,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
    }
}
