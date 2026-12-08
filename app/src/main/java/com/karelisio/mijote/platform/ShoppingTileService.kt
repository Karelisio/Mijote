package com.karelisio.mijote.platform

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.net.toUri
import com.karelisio.mijote.MainActivity
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Quick settings tile "Shopping list": its subtitle is the number of items left (active tile,
 * refreshed through [requestUpdate] whenever the list changes); a tap opens the list.
 */
class ShoppingTileService : TileService() {
    private var scope: CoroutineScope? = null

    override fun onStartListening() {
        val container = (application as MijoteApp).container
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).apply {
            launch {
                val count = withContext(Dispatchers.IO) { if (container.awaitReady()) container.shopping.remainingCount() else 0 }
                val tile = qsTile ?: return@launch
                val left = resources.getQuantityString(R.plurals.tile_shopping_left, count, count)
                tile.state = if (count > 0) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                if (Build.VERSION.SDK_INT >= 29) tile.subtitle = left else tile.label = getString(R.string.tile_shopping_label, count)
                tile.contentDescription = "${getString(R.string.tile_shopping)}, $left"
                tile.updateTile()
            }
        }
    }

    override fun onStopListening() {
        scope?.cancel()
        scope = null
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        val intent = Intent(Intent.ACTION_VIEW, "mijote://shopping".toUri(), this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    companion object {
        /** Asks the system to bind the tile so that it shows the new count. */
        fun requestUpdate(context: Context) {
            try {
                requestListeningState(context, ComponentName(context, ShoppingTileService::class.java))
            } catch (_: Exception) {
                // Tile not added, or the system refused (some vendors): it refreshes when shown.
            }
        }
    }
}
