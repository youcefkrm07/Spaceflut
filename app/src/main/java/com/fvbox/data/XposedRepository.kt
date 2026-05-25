package com.fvbox.data

import com.fvbox.data.bean.box.XposedModuleBean
import com.fvbox.data.bean.db.RuleBean
import com.fvbox.data.bean.db.RuleState
import com.fvbox.lib.FCore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object XposedRepository {

    suspend fun getModuleList(userID: Int): List<XposedModuleBean> = withContext(Dispatchers.IO) {
        val fcore = FCore.get()
        val installedApps = fcore.getInstalledApplications(userID)
        val enabledSet = getEnabledModuleSet(userID)

        installedApps.mapNotNull { appInfo ->
            val pi = appInfo.packageInfo ?: return@mapNotNull null
            val applicationInfo = pi.applicationInfo

            val isXposedModule = applicationInfo.metaData?.getBoolean("xposedmodule") == true
                    || applicationInfo.metaData?.getBoolean("xposedminversion") != null
            if (!isXposedModule) return@mapNotNull null

            XposedModuleBean(
                userID = userID,
                pkg = applicationInfo.packageName,
                name = applicationInfo.loadLabel(fcore.packageManager).toString(),
                icon = applicationInfo.loadIcon(fcore.packageManager),
                enabled = enabledSet.contains(applicationInfo.packageName)
            )
        }
    }

    fun setModuleEnabled(userID: Int, pkg: String, enabled: Boolean) {
        if (enabled) {
            BoxDatabase.instance.ruleDao().addComponent(
                RuleBean(0, pkg, userID, RuleState.XPOSED_MODULE, pkg)
            )
        } else {
            BoxDatabase.instance.ruleDao().removeComponent(pkg, userID, RuleState.XPOSED_MODULE, pkg)
        }
    }

    private fun getEnabledModuleSet(userID: Int): Set<String> {
        return BoxDatabase.instance.ruleDao()
            .getRulesByType(userID, RuleState.XPOSED_MODULE)
            .map { it.componentName }
            .toSet()
    }
}
