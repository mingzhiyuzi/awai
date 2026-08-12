package com.mingzhiyuzi.awai.main

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ActivityMainBinding
import com.mingzhiyuzi.awai.main.discovery.DiscoveryFragment
import com.mingzhiyuzi.awai.main.feed.FeedFragment
import com.mingzhiyuzi.awai.main.message.MessageFragment
import com.mingzhiyuzi.awai.main.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    companion object {
        private const val FEED_TAG = "feed"
        private const val DISCOVERY_TAG = "discovery"
        private const val MESSAGE_TAG = "message"
        private const val PROFILE_TAG = "profile"
        private const val TAG = "MainActivity"
    }

    private lateinit var binding: ActivityMainBinding




    // region 底部导航栏
    private fun setupBottomNavigation() {
        binding.mainBottomNavigation.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.navigationFeed -> showFragment(FEED_TAG)
                R.id.navigationMessage -> showFragment(MESSAGE_TAG)
                R.id.navigationProfile -> showFragment(PROFILE_TAG)
                R.id.navigationDiscovery -> showFragment(DISCOVERY_TAG)
                else -> return@setOnItemSelectedListener false
            }
            true
        }
    }

    /**
     * 显示 Fragment
     */
    private fun showFragment(tag: String) {

        // 若存在则复用，并隐藏其他，若不存在则创建新实例
        val fragmentManager = supportFragmentManager
        val targetFragment = fragmentManager.findFragmentByTag(tag) ?: createFragment(tag)

        val transaction = fragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)


        // 仅调用 hide() 不会完整降低 Fragment 生命周期。
        // 隐藏页面可能仍处于 RESUMED，LiveData 观察者也可能继续收到更新。
        fragmentManager.fragments.forEach {  fragment ->
            if(fragment == targetFragment) {
                transaction.show(fragment)
                transaction.setMaxLifecycle(
                    fragment,
                    Lifecycle.State.RESUMED
                )
            }else {
                transaction.hide(fragment)
                transaction.setMaxLifecycle(
                    fragment,
                    Lifecycle.State.STARTED
                )
            }
        }

        // 若目标 Fragment 未添加，则添加
        if(!targetFragment.isAdded) {
            transaction.add(R.id.mainFragmentContainer, targetFragment, tag)
            transaction.setMaxLifecycle(
                targetFragment,
                Lifecycle.State.RESUMED
            )
        }

        transaction.commit()

    }

    private fun createFragment(tag: String) = when(tag) {
        FEED_TAG -> FeedFragment()
        MESSAGE_TAG -> MessageFragment()
        PROFILE_TAG -> ProfileFragment()
        DISCOVERY_TAG -> DiscoveryFragment()
        else -> error("未知的 Fragment tag: $tag")
    }
    // endregion

    // region Activity生命周期

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 添加底部导航栏
        setupBottomNavigation()

        // 设备旋转后，FragmentManager 会自动恢复原来的 Fragment，无需手动添加
        if(savedInstanceState == null) {
            // 为空说明是第一次创建，若不为空，说明是恢复状态，不需添加底部导航栏
            showFragment(FEED_TAG)
        }

    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        Log.d(TAG, "onSaveInstanceState")
        super.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        Log.d(TAG, "onRestoreInstanceState")
    }
    // endregion

}