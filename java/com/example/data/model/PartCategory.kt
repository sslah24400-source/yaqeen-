package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

enum class PartCategory(
    val id: String,
    @StringRes val labelRes: Int,
    val arabicName: String,
    val shortSubtitle: String,
    @DrawableRes val imageRes: Int?
) {
    ALL(
        id = "all",
        labelRes = R.string.cat_all,
        arabicName = "الكل",
        shortSubtitle = "جميع قطع الدراجات",
        imageRes = null
    ),
    THROTTLES(
        id = "throttles",
        labelRes = R.string.cat_throttles,
        arabicName = "سكليترات",
        shortSubtitle = "مقابض سرعة وشاشات فولت",
        imageRes = R.drawable.img_cat_throttle
    ),
    TIRES(
        id = "tires",
        labelRes = R.string.cat_tires,
        arabicName = "تايرات",
        shortSubtitle = "توبلس وصلب لجميع المقاسات",
        imageRes = R.drawable.img_cat_tire
    ),
    BATTERIES(
        id = "batteries",
        labelRes = R.string.cat_batteries,
        arabicName = "بطاريات",
        shortSubtitle = "ليثيوم أصلية بنظام BMS",
        imageRes = R.drawable.img_cat_battery
    ),
    CHARGERS(
        id = "chargers",
        labelRes = R.string.cat_chargers,
        arabicName = "شواحن",
        shortSubtitle = "شواحن ذكية سريعة وآمنة",
        imageRes = R.drawable.img_cat_charger
    );

    companion object {
        val storeCategories: List<PartCategory>
            get() = listOf(THROTTLES, TIRES, BATTERIES, CHARGERS)
    }
}

data class StoreCategory(
    val id: String,
    val arabicName: String,
    val shortSubtitle: String,
    val iconKey: String = "bolt",
    @DrawableRes val imageRes: Int? = null,
    val sortOrder: Int = 0
) {
    companion object {
        val defaultStoreCategories: List<StoreCategory>
            get() = PartCategory.storeCategories.mapIndexed { index, cat ->
                StoreCategory(
                    id = cat.id,
                    arabicName = cat.arabicName,
                    shortSubtitle = cat.shortSubtitle,
                    iconKey = cat.id,
                    imageRes = cat.imageRes,
                    sortOrder = index
                )
            }

        @DrawableRes
        fun imageResFor(categoryId: String, iconKey: String): Int? = when {
            categoryId == "throttles" || iconKey == "throttles" -> R.drawable.img_cat_throttle
            categoryId == "tires" || iconKey == "tires" -> R.drawable.img_cat_tire
            categoryId == "batteries" || iconKey == "batteries" -> R.drawable.img_cat_battery
            categoryId == "chargers" || iconKey == "chargers" -> R.drawable.img_cat_charger
            else -> null
        }
    }
}

