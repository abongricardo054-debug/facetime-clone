package com.example.facetime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FaceTimeApp() }
    }
}

data class Call(val name: String, val time: String, val missed: Boolean = false)

@Composable
fun FaceTimeApp() {
    var inCall by remember { mutableStateOf<String?>(null) }
    val calls = listOf(
        Call("Mum", "Today, 5:42 PM"),
        Call("John", "Today, 3:15 PM", true),
        Call("Aisha", "Yesterday, 8:30 PM"),
        Call("David", "Yesterday, 1:02 PM"),
        Call("Sarah", "Monday, 9:47 AM", true)
    )

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(Modifier.fillMaxSize(), color = Color.Black) {
            if (inCall != null) {
                CallScreen(inCall!!) { inCall = null }
            } else {
                Column(Modifier.padding(20.dp)) {
                    Spacer(Modifier.height(30.dp))
                    Text("FaceTime", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { inCall = "New Link" }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E)), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Link, null, tint = Color(0xFF30D158)); Spacer(Modifier.width(8.dp)); Text("Create Link", color = Color.White)
                        }
                        Button(onClick = { inCall = "Contact" }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158)), shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.VideoCall, null); Spacer(Modifier.width(8.dp)); Text("New FaceTime")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    LazyColumn {
                        items(calls) { call ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF636366)), contentAlignment = Alignment.Center) {
                                    Text(call.name.first().toString(), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(call.name, color = if (call.missed) Color.Red else Color.White, fontSize = 17.sp)
                                    Text("FaceTime Video • ${call.time}", color = Color.Gray, fontSize = 13.sp)
                                }
                                IconButton(onClick = { inCall = call.name }) { Icon(Icons.Default.Videocam, null, tint = Color(0xFF30D158)) }
                                IconButton(onClick = { inCall = call.name }) { Icon(Icons.Default.Call, null, tint = Color(0xFF30D158)) }
                            }
                            HorizontalDivider(color = Color(0xFF2C2C2E))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CallScreen
(name: String, onEnd: () -> Unit) {
    var muted by remember { mutableStateOf(false) }
    var camOff by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color(0xFF1C1C1E))) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(110.dp).clip(CircleShape).background(Color(0xFF636366)), contentAlignment = Alignment.Center) {
                Text(name.first().toString(), fontSize = 44.sp, color = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            Text(name, fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text("connecting...", color = Color.Gray)
        }
        Box(Modifier.align(Alignment.TopEnd).padding(20.dp).size(100.dp, 140.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF3A3A3C)), contentAlignment = Alignment.Center) {
            Icon(if (camOff) Icons.Default.VideocamOff else Icons.Default.Person, null, tint = Color.White)
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 50.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            CallBtn(if (muted) Icons.Default.MicOff else Icons.Default.Mic, Color(0xFF2C2C2E)) { muted = !muted }
            CallBtn(if (camOff) Icons.Default.VideocamOff else Icons.Default.Videocam, Color(0xFF2C2C2E)) { camOff = !camOff }
            CallBtn(Icons.Default.CallEnd, Color.Red) { onEnd() }
            CallBtn(Icons.Default.Cameraswitch, Color(0xFF2C2C2E)) {}
        }
    }
}

@Composable
fun CallBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, bg: Color, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(62.dp).clip(CircleShape).background(bg)) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}
