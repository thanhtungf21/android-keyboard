package dev.luma.keyboard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import dev.luma.keyboard.engine.EditorPolicy
import dev.luma.keyboard.settings.KeyboardPreferences
import dev.luma.keyboard.settings.KeyboardTheme
import dev.luma.keyboard.settings.KeyboardThemes
import dev.luma.keyboard.ui.IosKeyboardView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Draws the keyboard in every theme, checks the painted background and writes one contact sheet for review. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h873dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeRenderTest {
    @Test fun keyboardPaintsEveryTheme() {
        val shots = KeyboardThemes.presets.flatMap { preset ->
            listOf(KeyboardTheme.LIGHT, KeyboardTheme.DARK).map { mode -> render(KeyboardPreferences(themeId = preset.id, theme = mode)) }
        }
        val width = shots.maxOf { it.first.width }
        val height = shots.maxOf { it.first.height }
        val sheet = Bitmap.createBitmap(width * 2, height * (shots.size / 2), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(sheet)
        shots.forEachIndexed { i, (bitmap, view) ->
            // A pixel in the top-left gap between keys shows the theme background.
            assertEquals("theme ${view.preferences.themeId}/${view.preferences.theme}", view.colors.background, bitmap.getPixel(2, bitmap.height - 2))
            canvas.drawBitmap(bitmap, (i % 2 * width).toFloat(), (i / 2 * height).toFloat(), null)
        }
        val file = File("build/test-screenshots/themes.png").apply { parentFile?.mkdirs() }
        file.outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
        assertTrue(file.length() > 1000)
    }

    private fun render(prefs: KeyboardPreferences): Pair<Bitmap, IosKeyboardView> {
        val view = IosKeyboardView(RuntimeEnvironment.getApplication()).apply {
            updateState(prefs, EditorPolicy(1), false, false)
            measure(View.MeasureSpec.makeMeasureSpec(786, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.AT_MOST))
            layout(0, 0, measuredWidth, measuredHeight)
        }
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return bitmap to view
    }
}
