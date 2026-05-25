package com.fvbox.app.ui.xposed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.fvbox.app.base.BaseViewModel
import com.fvbox.data.XposedRepository
import com.fvbox.data.state.XposedModuleState

class XposedModulesViewModel : BaseViewModel() {

    private val mModuleState = MutableLiveData<XposedModuleState>()
    val moduleState: LiveData<XposedModuleState> = mModuleState

    fun loadModuleList(userID: Int) {
        mModuleState.postValue(XposedModuleState.Loading)
        launchIO {
            val list = XposedRepository.getModuleList(userID)
            if (list.isEmpty()) {
                mModuleState.postValue(XposedModuleState.Empty)
            } else {
                mModuleState.postValue(XposedModuleState.Success(list))
            }
        }
    }

    fun toggleModule(userID: Int, pkg: String, enabled: Boolean) {
        launchIO {
            XposedRepository.setModuleEnabled(userID, pkg, enabled)
            loadModuleList(userID)
        }
    }
}
