package com.fvbox.app.ui.xposed

import android.view.LayoutInflater
import android.view.ViewGroup
import com.fvbox.R
import com.fvbox.data.bean.box.XposedModuleBean
import com.fvbox.databinding.ItemXposedModuleBinding
import com.mikepenz.fastadapter.binding.AbstractBindingItem

class XposedModuleItem(
    var moduleBean: XposedModuleBean? = null
) : AbstractBindingItem<ItemXposedModuleBinding>() {

    override val type: Int
        get() = R.id.module_name

    override fun createBinding(inflater: LayoutInflater, parent: ViewGroup?): ItemXposedModuleBinding {
        return ItemXposedModuleBinding.inflate(inflater, parent, false)
    }

    override fun bindView(binding: ItemXposedModuleBinding, payloads: List<Any>) {
        super.bindView(binding, payloads)
        moduleBean?.let { bean ->
            binding.moduleName.text = bean.name
            binding.modulePkg.text = bean.pkg
            binding.moduleIcon.setImageDrawable(bean.icon)
            binding.moduleSwitch.isChecked = bean.enabled
        }
    }
}
