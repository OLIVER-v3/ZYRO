package com.zyro.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyro.vpn.config.ConfigItem
import com.zyro.vpn.config.ConfigStore
import com.zyro.vpn.config.ConfigParser
import com.zyro.vpn.vpn.ZyroVpnService

private val Navy = Color(0xFF10182D)
private val Panel = Color(0xFF1B2945)
private val Blue = Color(0xFF2459EF)
private val Muted = Color(0xFF9EACCC)

class MainActivity : ComponentActivity() {
    private val vpnPermission = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startService(Intent(this, ZyroVpnService::class.java).setAction(ZyroVpnService.ACTION_START))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Blue, background = Navy, surface = Panel,
                onBackground = Color.White, onSurface = Color.White
            )) {
                ZyroApp(
                    onStart = {
                        val intent = VpnService.prepare(this)
                        if (intent != null) vpnPermission.launch(intent)
                        else startService(Intent(this, ZyroVpnService::class.java).setAction(ZyroVpnService.ACTION_START))
                    },
                    onStop = { startService(Intent(this, ZyroVpnService::class.java).setAction(ZyroVpnService.ACTION_STOP)) }
                )
            }
        }
    }
}

@Composable
private fun ZyroApp(onStart: () -> Unit, onStop: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    var connected by remember { mutableStateOf(false) }
    var configs by remember { mutableStateOf(ConfigStore.items) }
    var importText by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(Navy).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(15.dp), color = Blue, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("ZYRO VPN", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(if (connected) "Connected" else "Secure • Fast • Simple", color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.Security, null, tint = Color(0xFF5B8CFF))
        }
        Spacer(Modifier.height(22.dp))
        NavigationBar(containerColor = Panel) {
            listOf(Icons.Default.Home to "Home", Icons.Default.List to "Config", Icons.Default.Settings to "Settings").forEachIndexed { i, pair ->
                NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(pair.first, null) }, label = { Text(pair.second) })
            }
        }
        Spacer(Modifier.height(14.dp))
        when (tab) {
            0 -> HomeScreen(connected, onStart = onStart, onStop = onStop, selected)
            1 -> ConfigScreen(configs, importText, { importText = it }, {
                val parsed = ConfigParser.parse(it)
                if (parsed != null) { ConfigStore.add(parsed); configs = ConfigStore.items; selected = parsed.name; importText = "" }
            }, { selected = it })
            else -> SettingsScreen()
        }
    }
}

@Composable
private fun HomeScreen(connected: Boolean, onStart: () -> Unit, onStop: () -> Unit, selected: String?) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(18.dp))
        Text(if (connected) "CONNECTED" else "NOT CONNECTED", color = if (connected) Color(0xFF4DE4A1) else Muted, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Surface(shape = CircleShape, color = Color(0xFF203B80), modifier = Modifier.size(150.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Surface(shape = CircleShape, color = Blue, modifier = Modifier.size(122.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PowerSettingsNew, null, tint = Color.White, modifier = Modifier.size(66.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Button(onClick = { if (connected) onStop() else onStart() }, modifier = Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(18.dp)) {
            Text(if (connected) "STOP" else "START", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TrafficCard("↓", "0 KB", "Download", Modifier.weight(1f))
            TrafficCard("↑", "0 KB", "Upload", Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Active configuration", color = Muted, fontSize = 12.sp)
                Text(selected ?: "No config selected", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("VPN engine integration required before real connections are available.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun TrafficCard(symbol: String, amount: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(16.dp)) {
            Text(symbol, color = Color(0xFF52D8FF), fontSize = 22.sp)
            Text(amount, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ConfigScreen(configs: List<ConfigItem>, text: String, onText: (String) -> Unit, onImport: () -> Unit, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("CONFIGURATIONS", fontWeight = FontWeight.Bold, color = Muted)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = text, onValueChange = onText, modifier = Modifier.fillMaxWidth(), label = { Text("Paste config URI") }, placeholder = { Text("vless:// or vmess:// ...") }, minLines = 3)
        Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("IMPORT CONFIG") }
        Spacer(Modifier.height(10.dp))
        Text("Supported formats: VLESS • VMess • Trojan • SS • SOCKS • HTTP", color = Muted, fontSize = 11.sp)
        LazyColumn {
            items(configs) { item ->
                Card(onClick = { onSelect(item.name) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VpnKey, null, tint = Blue)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) { Text(item.name, fontWeight = FontWeight.SemiBold); Text(item.type, color = Muted, fontSize = 12.sp) }
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    var shareProxy by remember { mutableStateOf(false) }
    var shareFull by remember { mutableStateOf(false) }
    var port by remember { mutableStateOf("8080") }
    Column(Modifier.fillMaxSize()) {
        Text("SETTINGS", fontWeight = FontWeight.Bold, color = Muted)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Share Hotspot VPN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Turn on Android Wi-Fi hotspot first.", color = Muted, fontSize = 12.sp)
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("Proxy sharing"); Text("HTTP / SOCKS proxy", color = Muted, fontSize = 11.sp) }
                    Switch(shareProxy, { shareProxy = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("Full VPN hotspot"); Text("Requires packet forwarding support", color = Muted, fontSize = 11.sp) }
                    Switch(shareFull, { shareFull = it })
                }
                Text("Proxy port", fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = port == "8080", onClick = { port = "8080" }, label = { Text("8080") })
                    Spacer(Modifier.width(12.dp))
                    FilterChip(selected = port == "10000", onClick = { port = "10000" }, label = { Text("10000") })
                }
                Text("Sharing controls are UI/configuration only in this starter; forwarding is not active yet.", color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        ListItem(headlineContent = { Text("Auto connect") }, supportingContent = { Text("Connect when app opens") }, trailingContent = { Switch(false, {}) }, colors = ListItemDefaults.colors(containerColor = Panel))
        ListItem(headlineContent = { Text("Dark theme") }, trailingContent = { Switch(true, {}, enabled = false) }, colors = ListItemDefaults.colors(containerColor = Panel))
        ListItem(headlineContent = { Text("About ZYRO VPN") }, supportingContent = { Text("Version 0.1.0") }, colors = ListItemDefaults.colors(containerColor = Panel))
    }
}
