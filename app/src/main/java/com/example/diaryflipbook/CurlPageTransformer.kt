
package com.example.diaryflipbook

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.viewpager2.widget.ViewPager2

class CurlPageTransformer : ViewPager2.PageTransformer {
    override fun transformPage(view: View, position: Float) {
        val w = view.width.toFloat()
        val h = view.height.toFloat()
        view.cameraDistance = view.resources.displayMetrics.density * 20000f
        val sd = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.TRANSPARENT, Color.parseColor("#20000000")))
        view.background = sd
        when {
            position < -1 -> view.alpha = 0f
            position <= 0 -> {
                view.alpha = 1f
                view.pivotX = w
                view.pivotY = h/2
                view.rotationY = -120f * position
                view.scaleX = 1f + 0.05f * (-position)
            }
            position <= 1 -> {
                view.alpha = 1f
                view.pivotX = 0f
                view.pivotY = h/2
                view.rotationY = -120f * position
            }
            else -> view.alpha = 0f
        }
    }
}
