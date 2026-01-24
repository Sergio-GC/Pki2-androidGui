package ch.zemog.ki2.gui.screen.wday

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Picture
import android.view.View
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.core.graphics.createBitmap

/**
 * Renders a @Composable function to a Bitmap.
 *
 * @param context The context, typically from LocalContext.current.
 * @param content The @Composable content to be rendered.
 * @return A Bitmap containing the rendered composable content.
 */
suspend fun composableToBitmap(
    context: Context,
    content: @Composable () -> Unit
): Bitmap {
    // Retrieve the activity from the context
    val activity = context as? android.app.Activity

    // 1. Create a ComposeView to host the composable
    val composeView = ComposeView(context).apply {
        setContent {
            MaterialTheme {
                content()
            }
        }
    }
    // Attach to activity's content view temporarily
    val rootView = activity!!.window.decorView.findViewById<android.view.ViewGroup>(android.R.id.content)
    rootView.addView(composeView, android.view.ViewGroup.LayoutParams(
        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
        android.view.ViewGroup.LayoutParams.WRAP_CONTENT
    ))

    delay(300)

    // 2. Measure and layout the ComposeView with an unconstrained height
    val widthSpec = View.MeasureSpec.makeMeasureSpec(
        context.resources.displayMetrics.widthPixels, // Use screen width as a constraint
        View.MeasureSpec.EXACTLY
    )
    val heightSpec = View.MeasureSpec.makeMeasureSpec(
        0, // Unconstrained height
        View.MeasureSpec.UNSPECIFIED
    )

    composeView.measure(widthSpec, heightSpec)
    val width = composeView.measuredWidth
    val height = composeView.measuredHeight

    // Update layout params with actual measured height
    composeView.layoutParams = android.view.ViewGroup.LayoutParams(width, height)
    composeView.layout(0, 0, width, height)

    // 4. Convert the Picture to a Bitmap
    val bitmap = createBitmap(width, height)
    val canvas = Canvas(bitmap)
    composeView.draw(canvas)

    // Remove the ComposeView from the view
    rootView.removeView(composeView)

    return bitmap
}