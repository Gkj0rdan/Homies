package com.homies.men.ui.screens.groups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.ui.theme.HomiesBlack
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryBorder
import com.homies.men.ui.theme.HomiesWhite

data class GroupRoom(
    val id: String,
    val title: String,
    val description: String,
    val hostName: String,
    val isHostOnline: Boolean,
    val activeMembers: Int
)

@Composable
fun GroupsScreen(
    onJoinGroup: (GroupRoom) -> Unit
) {
    val rooms = listOf(
        GroupRoom("1", "Divorce & Custody Support", "Peer guidance and legal navigation for men", "Adv. Ramesh Kumar", true, 42),
        GroupRoom("2", "Legal Advice & Rights", "Know your legal protections & family laws", "Counsel Priya Sharma", true, 28),
        GroupRoom("3", "Financial Planning & Alimony", "Managing finances during marital splits", "CA Ankit Mehta", false, 15),
        GroupRoom("4", "Loneliness & Stress Wellness", "Safe space for emotional & mental health", "Dr. Vikram Roy", true, 56)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Live Support Groups",
                    color = HomiesWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Hosted by verified experts & peers",
                    color = HomiesGray2,
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.Filled.Group,
                contentDescription = null,
                tint = HomiesPrimary,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            contentPadding = PaddingValues(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(rooms) { room ->
                GroupRoomCard(room = room, onJoin = { onJoinGroup(room) })
            }
        }
    }
}

@Composable
fun GroupRoomCard(
    room: GroupRoom,
    onJoin: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = room.isHostOnline, onClick = onJoin),
        shape = RoundedCornerShape(16.dp),
        color = HomiesCardBackground,
        border = BorderStroke(1.dp, if (room.isHostOnline) HomiesPrimaryBorder else Color.Gray.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = room.title,
                    color = HomiesWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                // Live Indicator
                Surface(
                    color = if (room.isHostOnline) Color(0xFF1B5E20) else Color(0xFF333333),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (room.isHostOnline) Color(0xFF4CAF50) else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (room.isHostOnline) "LIVE NOW" else "OFFLINE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = room.description,
                color = HomiesGray2,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Host: ${room.hostName} • ${room.activeMembers} present",
                    color = HomiesGray2,
                    fontSize = 12.sp
                )

                Button(
                    onClick = onJoin,
                    enabled = room.isHostOnline,
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (room.isHostOnline) {
                        Text("Join Room", color = HomiesWhite, fontSize = 12.sp)
                    } else {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Locked", color = HomiesWhite, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
