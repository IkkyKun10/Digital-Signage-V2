package com.sentuh.dsv2.presenter.ui.component.item.content

import android.view.View
import android.widget.FrameLayout
import android.widget.RelativeLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.commit
import com.sentuh.dsv2.presenter.MainActivity
import id.sentuhdigital.pptfrag.PptFragment

/**
 * @author riezky maisyar
 */

@Composable
fun PptxToImageComponent(
    filePath: String,
    modifier: Modifier = Modifier
) {
    // Use AndroidView to host the Fragment
    AndroidView(
        modifier = modifier, // Adjust height as needed
        // Create a FrameLayout with a unique ID
        factory = { context ->
            FrameLayout(context).apply {
                // Generate a unique ID for this container
                id = View.generateViewId()
                layoutParams = RelativeLayout.LayoutParams(
                    RelativeLayout.LayoutParams.MATCH_PARENT,
                    RelativeLayout.LayoutParams.MATCH_PARENT
                )
            }
        },
        // Add the fragment to the container
        update = { frameLayout ->
            // Get the current activity
            val fragmentManager = (frameLayout.context as MainActivity).supportFragmentManager

            // Only add the fragment if it hasn't been added yet
            fragmentManager.commit {
                replace(
                    frameLayout.id, // Use the frameLayout's ID
                    PptFragment.newInstance(filePath)
                )
            }
        }
    )
}