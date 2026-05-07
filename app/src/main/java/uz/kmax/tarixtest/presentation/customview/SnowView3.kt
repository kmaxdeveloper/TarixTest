package uz.kmax.tarixtest.presentation.customview

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.scale
import java.util.Calendar
import kotlin.random.Random

class SnowView3 @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var seasonalBitmaps: List<Bitmap> = listOf()
    private val snowflakes = mutableListOf<Snowflake>()
    private var isSnowing = true

    init {
        seasonalBitmaps = getSeasonalBitmaps()
        for (i in 0 until 40) { // Reduced count slightly so it's not too cluttered
            snowflakes.add(Snowflake())
        }
        initSnowflakes()
    }

    // Convert an Emoji string to a Bitmap
    private fun textAsBitmap(text: String, textSize: Float): Bitmap {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = textSize
        paint.textAlign = Paint.Align.LEFT
        val baseline = -paint.ascent()
        val width = (paint.measureText(text) + 0.5f).toInt().coerceAtLeast(1)
        val height = (baseline + paint.descent() + 0.5f).toInt().coerceAtLeast(1)
        val image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        canvas.drawText(text, 0f, baseline, paint)
        return image
    }

    private fun getSeasonalBitmaps(): List<Bitmap> {
        val month = Calendar.getInstance().get(Calendar.MONTH)
        val emojis = when (month) {
            11, 0, 1 -> listOf("❄️", "❅", "❆", "⛄") // Qish (Dec, Jan, Feb)
            2, 3, 4 -> listOf("🌸", "🍃", "🌱", "🦋") // Bahor (Mar, Apr, May)
            5, 6, 7 -> listOf("✨", "☀️", "🌻", "🐝") // Yoz (Jun, Jul, Aug)
            8, 9, 10 -> listOf("🍂", "🍁", "🌾", "🌰") // Kuz (Sep, Oct, Nov)
            else -> listOf("❄️")
        }
        return emojis.map { textAsBitmap(it, 80f) }
    }

    fun setSnowflakeImages(vararg resIds: Int) {
        // Intentionally ignored to force dynamic seasonal emojis everywhere
    }

    private fun initSnowflakes() {
        snowflakes.forEach { flake ->
            val randomBitmap = seasonalBitmaps.random()
            flake.scaledBitmap = flake.createScaledBitmap(randomBitmap)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (flake in snowflakes) {
            if (isSnowing) {
                flake.y += flake.speed
                flake.x += (Random.nextFloat() - 0.5f) * 2f // Sway left and right

                if (flake.y > height) {
                    flake.y = -flake.size
                    flake.x = Random.nextFloat() * width
                }
                if (flake.x > width) flake.x = 0f
                if (flake.x < 0) flake.x = width.toFloat()
            }

            flake.scaledBitmap?.let { scaled ->
                canvas.drawBitmap(scaled, flake.x, flake.y, null)
            }
        }

        if (isSnowing) {
            postInvalidateDelayed(16)
        }
    }

    fun startSnow() {
        if (!isSnowing) {
            isSnowing = true
            postInvalidateOnAnimation()
        }
    }

    fun stopSnow() {
        isSnowing = false
        invalidate()
    }

    inner class Snowflake {
        var x = Random.nextFloat() * 1000f
        var y = Random.nextFloat() * 2000f
        var size = Random.nextFloat() * 64f + 32f // Range [32, 96]
        var speed = Random.nextFloat() * 3f + 1.5f // Range [1.5, 4.5]
        var scaledBitmap: Bitmap? = null

        fun createScaledBitmap(originalBitmap: Bitmap): Bitmap {
            val sizeInt = size.toInt().coerceAtLeast(1)
            return originalBitmap.scale(sizeInt, sizeInt, false)
        }
    }
}
