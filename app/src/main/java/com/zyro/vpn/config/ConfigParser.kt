package com.zyro.vpn.config

import android.util.Base64
import org.json.JSONObject
import java.net.URI

object ConfigParser {
    fun parse(input: String): ConfigItem? {
        val raw = input.trim().lineSequence().firstOrNull { it.contains("://") } ?: return null
        val scheme = raw.substringBefore("://").lowercase()
        val type = when (scheme) {
            "vless" -> "VLESS"
            "vmess" -> "VMess"
            "trojan" -> "Trojan"
            "ss", "shadowsocks" -> "Shadowsocks"
            "socks", "socks5" -> "SOCKS"
            "http", "https" -> "HTTP"
            else -> return null
        }
        val name = runCatching {
            when (scheme) {
                "vmess" -> {
                    val payload = raw.substringAfter("://").substringBefore("#")
                    val decoded = String(Base64.decode(payload, Base64.DEFAULT))
                    JSONObject(decoded).optString("ps").ifBlank { "VMess config" }
                }
                else -> URI(raw).fragment?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                    ?.ifBlank { null } ?: "$type config"
            }
        }.getOrDefault("$type config")
        return ConfigItem(name, type, raw)
    }
}
