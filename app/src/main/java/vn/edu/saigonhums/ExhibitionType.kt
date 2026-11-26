package vn.edu.saigonhums

import android.content.Context
import android.graphics.Typeface

/** Asset fonts work on every supported API, including Android 7. */
internal object ExhibitionType {
    fun title(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/spectral_semibold.ttf")
    fun caption(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/xanh_mono_regular.ttf")
    fun body(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/source_sans_regular.ttf")
    fun label(context: Context): Typeface = Typeface.createFromAsset(context.assets, "fonts/source_sans_semibold.ttf")
}
