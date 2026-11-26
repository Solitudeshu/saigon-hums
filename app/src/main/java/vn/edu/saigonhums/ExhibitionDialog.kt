package vn.edu.saigonhums

import android.app.AlertDialog
import android.content.DialogInterface


/** Give the platform picker and confirmation the same type as the map keys. */
internal fun AlertDialog.Builder.showExhibitionDialog() {
    val dialog = show()
    val face = ExhibitionType.caption(context)
    for (which in listOf(DialogInterface.BUTTON_NEGATIVE, DialogInterface.BUTTON_POSITIVE)) {
        dialog.getButton(which)?.apply {
            typeface = face
            isAllCaps = false
        }
    }

}
