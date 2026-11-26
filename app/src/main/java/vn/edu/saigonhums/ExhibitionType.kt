package vn.edu.saigonhums

import android.content.Context
import android.graphics.Typeface

/** Asset fonts work on every supported API, including Android 7. */
internal object ExhibitionType {
    fun title(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/spectral_semibold.ttf")
    fun caption(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/bricolage_medium.ttf")
    fun description(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/alegreya_italic.ttf")
    fun station(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/alegreya_semibold.ttf")
}
