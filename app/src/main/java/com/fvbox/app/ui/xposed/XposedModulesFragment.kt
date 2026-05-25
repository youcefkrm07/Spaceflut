package com.fvbox.app.ui.xposed

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.fvbox.R
import com.fvbox.app.base.BaseActivity
import com.fvbox.app.base.BaseFragment
import com.fvbox.data.state.XposedModuleState
import com.fvbox.databinding.FragmentXposedModulesBinding
import com.fvbox.util.property.viewBinding
import com.mikepenz.fastadapter.adapters.FastItemAdapter
import androidx.core.os.bundleOf

class XposedModulesFragment : BaseFragment(R.layout.fragment_xposed_modules) {

    private val binding by viewBinding(FragmentXposedModulesBinding::bind)
    private val viewModel by viewModels<XposedModulesViewModel>()
    private val fastAdapter by lazy { FastItemAdapter<XposedModuleItem>() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        observeData()
        loadModules()
    }

    private fun loadModules() {
        val userID = requireArguments().getInt(BaseActivity.INTENT_USERID)
        viewModel.loadModuleList(userID)
    }

    private fun initRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.itemAnimator = DefaultItemAnimator()
        binding.recyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        binding.recyclerView.adapter = fastAdapter

        fastAdapter.onClickListener = { _, _, item, _ ->
            item.moduleBean?.let { bean ->
                val newEnabled = !bean.enabled
                val userID = requireArguments().getInt(BaseActivity.INTENT_USERID)
                viewModel.toggleModule(userID, bean.pkg, newEnabled)
            }
            true
        }
    }

    private fun observeData() {
        viewModel.moduleState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is XposedModuleState.Loading -> binding.stateView.showLoading()
                is XposedModuleState.Empty -> {
                    binding.stateView.showEmpty()
                    fastAdapter.clear()
                }
                is XposedModuleState.Success -> {
                    binding.stateView.showContent()
                    fastAdapter.set(state.list.map {
                        XposedModuleItem(it)
                    })
                }
            }
        }
    }

    companion object {
        fun create(userID: Int): XposedModulesFragment {
            val fragment = XposedModulesFragment()
            fragment.arguments = bundleOf(BaseActivity.INTENT_USERID to userID)
            return fragment
        }
    }
}
