package com.sentuh.feature_iot.customview

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

@SuppressLint("ClickableViewAccessibility")
class DrawingView(context: Context, attrs: AttributeSet) : View(context, attrs) {

    private val paint = Paint()
    private val path = Path()
    private var isDrawing = false
    private var hasDrawn = false
    private var drawingListener: DrawingListener? = null
    interface DrawingListener {
        fun onDrawStateChanged(hasDrawn: Boolean)
    }

    fun setDrawingListener(listener: DrawingListener) {
        drawingListener = listener
    }

    init {
        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f

        setOnTouchListener { _, event ->
            handleTouchEvent(event)
        }
    }

    private fun handleTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                path.moveTo(event.x, event.y)
                isDrawing = true
            }
            MotionEvent.ACTION_MOVE -> {
                path.lineTo(event.x, event.y)
            }
            MotionEvent.ACTION_UP -> {
                // Drawing finished
                isDrawing = false
                hasDrawn = true
            }
        }
        updateDrawingState()
        invalidate()
        return true
    }

    private fun updateDrawingState() {
        drawingListener?.onDrawStateChanged(hasDrawn)
        // Other logic as needed
    }
    fun resetDrawing() {
        path.reset()
        isDrawing = false
        hasDrawn = false
        invalidate()
        updateDrawingState()
    }

    fun isUserDrawing(): Boolean {
        return isDrawing
    }

    fun exportToBitmap(): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawPath(path, paint)
    }
}