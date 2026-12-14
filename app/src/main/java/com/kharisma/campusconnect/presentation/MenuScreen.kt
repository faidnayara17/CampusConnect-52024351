package com.kharisma.campusconnect.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MenuScreen(
    onOpenCourses: () -> Unit,
    onOpenAnnouncement: () -> Unit,
    onOpenInfoMitra: () -> Unit,
    onOpenNotification: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CampusConnect",
            style = MaterialTheme.typography.headlineMedium
        )
        MenuButton("Mata Kuliah", onOpenCourses)
        MenuButton("Pengumuman Kampus", onOpenAnnouncement)
        MenuButton("Info Mitra", onOpenInfoMitra)
        MenuButton("Notifikasi Live", onOpenNotification)
    }
}

@Composable
private fun MenuButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label)
    }
}
