package com.fvbox.data.state

import com.fvbox.data.bean.box.XposedModuleBean

sealed class XposedModuleState {
    object Loading : XposedModuleState()
    object Empty : XposedModuleState()
    data class Success(val list: List<XposedModuleBean>) : XposedModuleState()
}
