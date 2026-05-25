package com.fvbox.data.bean.box

import android.graphics.drawable.Drawable

data class XposedModuleBean(
    val userID: Int,
    val pkg: String,
    val name: String,
    val icon: Drawable?,
    val enabled: Boolean
)
