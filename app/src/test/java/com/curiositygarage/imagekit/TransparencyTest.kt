package com.curiositygarage.imagekit

import android.graphics.Bitmap
import android.graphics.Color
import com.curiositygarage.imagekit.model.ExportFormat
import com.curiositygarage.imagekit.util.BitmapProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TransparencyTest {

  private fun solidBgWithObject(
    width: Int = 200,
    height: Int = 200,
    bg: Int = Color.WHITE,
    fg: Int = Color.RED,
    objLeft: Int = 60,
    objTop: Int = 60,
    objRight: Int = 140,
    objBottom: Int = 140
  ): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width * height) { bg }
    for (y in objTop until objBottom) {
      for (x in objLeft until objRight) {
        pixels[y * width + x] = fg
      }
    }
    bmp.setPixels(pixels, 0, width, 0, 0, width, height)
    return bmp
  }

  private fun gradientBgWithObject(): Bitmap {
    val width = 200
    val height = 200
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width * height)
    for (y in 0 until height) {
      for (x in 0 until width) {
        val t = x.toFloat() / (width - 1)
        val r = (255 - 55 * t).toInt()
        val g = (255 - 50 * t).toInt()
        val b = (255 - 45 * t).toInt()
        pixels[y * width + x] = Color.rgb(r, g, b)
      }
    }
    for (y in 60 until 140) {
      for (x in 60 until 140) {
        pixels[y * width + x] = Color.RED
      }
    }
    bmp.setPixels(pixels, 0, width, 0, 0, width, height)
    return bmp
  }

  private fun alphaAt(bmp: Bitmap, x: Int, y: Int): Int = Color.alpha(bmp.getPixel(x, y))

  private fun countPartialAlpha(bmp: Bitmap): Int {
    val w = bmp.width
    val h = bmp.height
    val pixels = IntArray(w * h)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    return pixels.count { val a = Color.alpha(it); a in 1..254 }
  }

  @Test
  fun `solid background becomes transparent and foreground stays opaque`() {
    val src = solidBgWithObject()
    val result = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 0f)

    assertEquals(src.width, result.width)
    assertEquals(src.height, result.height)
    assertEquals("corner background must be fully transparent", 0, alphaAt(result, 5, 5))
    assertEquals("object centre must stay fully opaque", 255, alphaAt(result, 100, 100))
    assertTrue("result must carry an alpha channel", result.hasAlpha())
  }

  @Test
  fun `same-colour hole inside the object is also removed`() {
    val width = 200
    val height = 200
    val src = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width * height) { Color.WHITE }
    for (y in 60 until 140) {
      for (x in 60 until 140) {
        pixels[y * width + x] = Color.RED
      }
    }
    for (y in 90 until 110) {
      for (x in 90 until 110) {
        pixels[y * width + x] = Color.WHITE
      }
    }
    src.setPixels(pixels, 0, width, 0, 0, width, height)

    val result = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 0f)
    assertEquals("internal background-colour hole must be transparent", 0, alphaAt(result, 100, 100))
    assertEquals("object body must stay opaque", 255, alphaAt(result, 70, 70))
  }

  @Test
  fun `gradient background is removed at both ends`() {
    val src = gradientBgWithObject()
    val result = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 0f)

    assertEquals("light end of gradient must be transparent", 0, alphaAt(result, 10, 100))
    assertEquals("dark end of gradient must be transparent", 0, alphaAt(result, 190, 100))
    assertEquals("object centre must stay opaque", 255, alphaAt(result, 100, 100))
  }

  @Test
  fun `border palette reports multiple colours for a gradient`() {
    val palette = BitmapProcessor.detectBackgroundPalette(gradientBgWithObject())
    assertTrue("gradient border needs >= 2 palette colours, got ${palette.size}", palette.size >= 2)
  }

  @Test
  fun `edge smoothing softens the object boundary`() {
    val src = solidBgWithObject()
    val hard = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 0f)
    val soft = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 60f)

    assertEquals("unsmoothed boundary pixel is fully opaque", 255, alphaAt(hard, 60, 100))
    assertTrue(
      "smoothed boundary pixel must be partially transparent, got ${alphaAt(soft, 60, 100)}",
      alphaAt(soft, 60, 100) < 255
    )
    assertTrue(
      "smoothing must create feathered pixels",
      countPartialAlpha(soft) > countPartialAlpha(hard)
    )
  }

  @Test
  fun `jpeg is coerced to an alpha-safe format only while transparency is active`() {
    assertEquals(ExportFormat.PNG, BitmapProcessor.alphaSafeExportFormat(ExportFormat.JPEG, true))
    assertEquals(ExportFormat.JPEG, BitmapProcessor.alphaSafeExportFormat(ExportFormat.JPEG, false))
    assertEquals(ExportFormat.PNG, BitmapProcessor.alphaSafeExportFormat(ExportFormat.PNG, true))
    assertEquals(ExportFormat.WEBP, BitmapProcessor.alphaSafeExportFormat(ExportFormat.WEBP, true))
  }

  @Test
  fun `transparency survives downscaling`() {
    val src = solidBgWithObject()
    val cut = BitmapProcessor.makeBackgroundTransparent(src, tolerance = 30f, edgeSmooth = 0f)
    val resized = BitmapProcessor.resizeToDimensions(cut, 100, 100, maintainAspect = true)

    assertEquals(100, resized.width)
    assertEquals("background stays transparent after resize", 0, alphaAt(resized, 2, 2))
    assertEquals("object stays opaque after resize", 255, alphaAt(resized, 50, 50))
  }
}