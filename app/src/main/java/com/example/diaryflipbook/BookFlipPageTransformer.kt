
package com.example.diaryflipbook

import android.view.View
import androidx.viewpager2.widget.ViewPager2

class BookFlipPageTransformer : ViewPager2.PageTransformer {
    override fun transformPage(view: View, position: Float) {
        val pageWidth = view.width.toFloat()
        val pageHeight = view.height.toFloat()

        view.cameraDistance = view.resources.displayMetrics.density * 20000f

        when {
            position < -1 -> {
                view.alpha = 0f
            }
            position <= 0 -> {
                // Page moving in from the left
                view.alpha = 1f
                view.pivotX = pageWidth
                view.pivotY = pageHeight / 2
                view.rotationY = -180f * position
                view.elevation = if (position == 0f) 8f else 0f
            }
            position <= 1 -> {
                // Page moving out to the right
                view.alpha = 1f
                view.pivotX = 0f
                view.pivotY = pageHeight / 2
                view.rotationY = -180f * position
            }
            else -> {
                view.alpha = 0f
            }
        }
    }
}
