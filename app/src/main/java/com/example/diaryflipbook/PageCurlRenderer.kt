
package com.example.diaryflipbook

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class PageCurlRenderer : GLSurfaceView.Renderer {
    private var angle = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.95f, 0.96f, 0.98f, 1.0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        // Minimal placeholder: animate a curled strip via line loop
        // (For production, replace with full mesh + texture)
        val n = 100
        val pts = FloatArray(n * 2)
        for (i in 0 until n) {
            val t = i / (n-1f)
            val x = -1f + 2f * t
            val curl = 0.15f * sin((t + angle) * 3.1415f)
            val y = 0.5f + curl
            pts[i*2] = x
            pts[i*2+1] = y
        }
        // Draw using GL10 immediate mode (compat), minimal example
        gl?.glColor4f(0f, 0.42f, 1f, 1f)
        gl?.glLineWidth(6f)
        gl?.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        val bb = java.nio.ByteBuffer.allocateDirect(pts.size * 4)
        bb.order(java.nio.ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
        fb.put(pts)
        fb.position(0)
        gl?.glVertexPointer(2, GL10.GL_FLOAT, 0, fb)
        gl?.glDrawArrays(GL10.GL_LINE_STRIP, 0, n)
        gl?.glDisableClientState(GL10.GL_VERTEX_ARRAY)
        angle += 0.01f
    }
}
