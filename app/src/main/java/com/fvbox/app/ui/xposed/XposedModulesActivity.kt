package com.fvbox.app.ui.xposed

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.commit
import com.fvbox.R
import com.fvbox.app.base.BaseActivity

class XposedModulesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_xposed_modules)
        setUpToolbar(R.string.xposed_manager, true)

        supportFragmentManager.commit {
            replace(R.id.fragmentContainer, XposedModulesFragment.create(currentUserID()))
        }
    }

    companion object {
        fun start(context: Context, userID: Int) {
            val intent = Intent(context, XposedModulesActivity::class.java)
            intent.putExtra(INTENT_USERID, userID)
            context.startActivity(intent)
        }
    }
}
