package com.kharisma.campusconnect.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

object Routes {
    const val MENU = "menu"
    const val COURSES = "courses"
    const val ANNOUNCEMENT = "announcement"
    const val INFO_MITRA = "info_mitra"
    const val NOTIFICATION = "notification"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: Routes.MENU

    val title = when (route) {
        Routes.COURSES -> "Mata Kuliah"
        Routes.ANNOUNCEMENT -> "Pengumuman Kampus"
        Routes.INFO_MITRA -> "Info Mitra"
        Routes.NOTIFICATION -> "Notifikasi Live"
        else -> "CampusConnect"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (route != Routes.MENU) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.MENU,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.MENU) {
                MenuScreen(
                    onOpenCourses = { navController.navigate(Routes.COURSES) },
                    onOpenAnnouncement = { navController.navigate(Routes.ANNOUNCEMENT) },
                    onOpenInfoMitra = { navController.navigate(Routes.INFO_MITRA) },
                    onOpenNotification = { navController.navigate(Routes.NOTIFICATION) }
                )
            }
            composable(Routes.COURSES) { HomeScreen() }
            composable(Routes.ANNOUNCEMENT) { AnnouncementScreen() }
            composable(Routes.INFO_MITRA) { InfoMitraScreen() }
            composable(Routes.NOTIFICATION) { NotificationScreen() }
        }
    }
}
