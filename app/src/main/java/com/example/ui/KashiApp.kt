package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun KashiApp(viewModel: MainViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()

    Scaffold(
        topBar = {
            Surface(
                color = KashiCard,
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "KASHI STUDIO",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KashiText,
                        letterSpacing = 0.6.sp
                    )
                    Surface(
                        color = KashiGreenBg,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "∞ MOBILE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = KashiGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = KashiCard.copy(alpha = 0.96f),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(1.dp, KashiBorder)
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Create") },
                    label = { Text("Create", fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = KashiAccent,
                        selectedTextColor = KashiAccent,
                        unselectedIconColor = KashiMuted,
                        unselectedTextColor = KashiMuted,
                        indicatorColor = KashiCard2
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = "Library") },
                    label = { Text("Library", fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = KashiAccent,
                        selectedTextColor = KashiAccent,
                        unselectedIconColor = KashiMuted,
                        unselectedTextColor = KashiMuted,
                        indicatorColor = KashiCard2
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    icon = { Icon(Icons.Default.Audiotrack, contentDescription = "Player") },
                    label = { Text("Player", fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = KashiAccent,
                        selectedTextColor = KashiAccent,
                        unselectedIconColor = KashiMuted,
                        unselectedTextColor = KashiMuted,
                        indicatorColor = KashiCard2
                    )
                )
            }
        },
        containerColor = KashiBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> CreateScreen(viewModel = viewModel) {
                    viewModel.selectTab(2)
                }
                1 -> LibraryScreen(viewModel = viewModel) {
                    viewModel.selectTab(2)
                }
                2 -> PlayerScreen(viewModel = viewModel)
            }
        }
    }
}
