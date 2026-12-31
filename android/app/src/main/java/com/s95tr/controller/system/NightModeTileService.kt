package com.s95tr.controller.system

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.s95tr.controller.protocol.TemescalOneShot
import java.util.concurrent.Executors

/**
 * Quick Settings Tile na barra de notificações do Android para alternar o
 * Modo Noturno da Soundbar LG com 1 toque sem abrir o app.
 */
class NightModeTileService : TileService() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onStartListening() {
        super.onStartListening()
        executor.execute {
            val ip = TemescalOneShot.getSavedIp(applicationContext)
            val data = TemescalOneShot.query(ip, "SETTING_VIEW_INFO")?.optJSONObject("data")
            val nightOn = data?.optBoolean("b_night_time", false)
            updateTile(nightOn)
        }
    }

    override fun onClick() {
        super.onClick()
        executor.execute {
            val next = TemescalOneShot.toggleNightMode(applicationContext)
            updateTile(next)
        }
    }

    private fun updateTile(nightOn: Boolean?) {
        val tile = qsTile ?: return
        when (nightOn) {
            true -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "Noturno LG: ON"
            }
            false -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "Noturno LG: OFF"
            }
            null -> {
                tile.state = Tile.STATE_UNAVAILABLE
                tile.label = "Soundbar Offline"
            }
        }
        tile.updateTile()
    }
}
