package com.s95tr.controller.protocol

import com.s95tr.controller.model.DiscoveredSoundbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket

/**
 * Scanner paralelo na sub-rede Wi-Fi local (/24) para descobrir automaticamente
 * qualquer Soundbar LG com a porta TCP 9741 (Temescal) aberta.
 */
object SoundbarScanner {

    suspend fun scanLocalNetwork(port: Int = TemescalClient.DEFAULT_PORT): List<DiscoveredSoundbar> =
        withContext(Dispatchers.IO) {
            val prefix = findLocalSubnetPrefix() ?: return@withContext emptyList()
            coroutineScope {
                (1..254).map { host ->
                    async {
                        val ip = "$prefix.$host"
                        val start = System.currentTimeMillis()
                        try {
                            Socket().use { sock ->
                                sock.connect(InetSocketAddress(ip, port), 350)
                                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                                DiscoveredSoundbar(ip = ip, latencyMs = elapsed)
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }.awaitAll().filterNotNull().sortedBy { it.latencyMs }
            }
        }

    private fun findLocalSubnetPrefix(): String? {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return null
        while (interfaces.hasMoreElements()) {
            val nif = interfaces.nextElement()
            if (!nif.isUp || nif.isLoopback || nif.isVirtual) continue
            val addrs = nif.inetAddresses
            while (addrs.hasMoreElements()) {
                val addr = addrs.nextElement()
                if (addr is Inet4Address && !addr.isLoopbackAddress && addr.isSiteLocalAddress) {
                    val host = addr.hostAddress ?: continue
                    val parts = host.split(".")
                    if (parts.size == 4) {
                        return "${parts[0]}.${parts[1]}.${parts[2]}"
                    }
                }
            }
        }
        return null
    }
}
