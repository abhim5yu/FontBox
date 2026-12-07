package com.abhim5yu.fontbox.ui.navigation

object FontBoxDestinations {
    const val LIST = "font_list"
    const val DETAIL = "font_detail/{fontId}"
    fun detail(fontId: String) = "font_detail/$fontId"
}
