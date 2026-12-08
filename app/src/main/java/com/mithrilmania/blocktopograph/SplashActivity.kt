package com.mithrilmania.blocktopograph

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreenViewProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mithrilmania.blocktopograph.worldlist.WorldItemListActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.milliseconds

class SplashActivity : AppCompatActivity() {

    private val animationPhase1Duration = 1000.milliseconds
    private val animationPhase2Duration = 250L
    private val animationPhase3Duration = 750L
    lateinit var mCoroutineScope: CoroutineScope

    // TODO you can disable startup animation in settings
    @OptIn(ExperimentalAtomicApi::class)
    private var mKeepOnAtomicBool = AtomicBoolean(true)

    @OptIn(ExperimentalAtomicApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mSplashScreen = installSplashScreen()
        setContentView(R.layout.activity_splash)
        supportActionBar!!.hide()


        mSplashScreen.setKeepOnScreenCondition { mKeepOnAtomicBool.load() }

        mSplashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            startSplashScreenExit(splashScreenViewProvider)
        }

        mCoroutineScope = CoroutineScope(Job() + Dispatchers.Main)
        mCoroutineScope.launch(Dispatchers.IO) {
            delay(animationPhase1Duration)
            mKeepOnAtomicBool.compareAndSet(expectedValue = true, newValue = false)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        mCoroutineScope.cancel()
    }


    private fun startSplashScreenExit(splashScreenViewProvider: SplashScreenViewProvider) {
        val splashScreenView = splashScreenViewProvider.view
        val iconView = splashScreenViewProvider.iconView
        val interpolator = AccelerateInterpolator()

        val splashAlphaAnim = ObjectAnimator.ofFloat(splashScreenView, View.ALPHA, 1f, 0f)
        splashAlphaAnim.duration = animationPhase2Duration
        splashAlphaAnim.interpolator = interpolator


        val splashMoveAnim = ObjectAnimator.ofFloat(iconView, View.TRANSLATION_Y, iconView.translationY, -150f)
        splashMoveAnim.duration = animationPhase2Duration
        splashMoveAnim.interpolator = interpolator

        val stubAnim = ObjectAnimator.ofFloat(iconView,View.ROTATION,0f,6767f)
        stubAnim.duration = animationPhase3Duration

        val animatorSet0 = AnimatorSet()
        animatorSet0.playTogether(splashAlphaAnim,splashMoveAnim)
        val animatorSet = AnimatorSet()
        animatorSet.playSequentially(animatorSet0, stubAnim)
        animatorSet.doOnEnd { onAnimEnd(splashScreenViewProvider) }
        animatorSet.start()
    }


    private fun onAnimEnd(splashScreenViewProvider: SplashScreenViewProvider) {
        splashScreenViewProvider.remove()
        goToMainActivity()
    }

    private fun goToMainActivity() {
        // Thread.sleep(animationThirdPhaseDuration)
        startActivity(Intent(this@SplashActivity, WorldItemListActivity::class.java))
        this@SplashActivity.finish()
    }
}