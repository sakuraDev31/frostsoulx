/*
 * ArchiveTune (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package dev.vxs.frostsoulx.ui.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher

/**
 * Safely launches a system file/document picker on Android TV devices that may lack
 * a DocumentsUI / file manager activity, preventing crashes with a clear toast message.
 */
fun <I> ActivityResultLauncher<I>.safeLaunch(
    input: I,
    context: Context,
    unavailableMessage: String = "No file picker app available on this TV device",
): Boolean =
    try {
        launch(input)
        true
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, unavailableMessage, Toast.LENGTH_LONG).show()
        false
    } catch (_: SecurityException) {
        Toast.makeText(context, unavailableMessage, Toast.LENGTH_LONG).show()
        false
    }
