package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalVnStrings
import com.example.data.PortfolioProject
import com.example.data.UiState
import com.example.data.VnDirectoryData
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.components.resolveVnDrawable
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PortfolioScreen(
    currentUserId: String,
    projectsState: UiState<List<PortfolioProject>>,
    onCreateProject: (
        title: String,
        category: String,
        description: String,
        clientType: String,
        tools: List<String>,
        skills: List<String>,
        imageKey: String,
        visibility: String
    ) -> Unit,
    onDeleteProject: (String) -> Unit
) {
    val strings = LocalVnStrings.current
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var activeProject by remember { mutableStateOf<PortfolioProject?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(VnBlack)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VnSectionHeader(
                    title = strings.navPortfolio,
                    subtitle = "Case studies, brand identities & production reels"
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        VnFilterChip(
                            label = strings.all,
                            selected = selectedCategory == "All",
                            onClick = { selectedCategory = "All" }
                        )
                    }
                    items(VnDirectoryData.allCategoryNames) { cat ->
                        VnFilterChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }

            when (projectsState) {
                is UiState.Loading -> {
                    item {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                            CircularProgressIndicator(color = VnRed)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        VnEmptyState(icon = Icons.Filled.Collections, title = "Portfolio unavailable", body = projectsState.message)
                    }
                }
                is UiState.Success -> {
                    val filtered = if (selectedCategory == "All") projectsState.data
                    else projectsState.data.filter { it.category.equals(selectedCategory, ignoreCase = true) }

                    if (filtered.isEmpty()) {
                        item { VnEmptyState(icon = Icons.Filled.Collections) }
                    } else {
                        items(filtered, key = { it.id }) { project ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = VnSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeProject = project }
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = resolveVnDrawable(project.imageKey)),
                                            contentDescription = project.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.4f to Color.Transparent,
                                                        1.0f to VnBlack.copy(alpha = 0.85f)
                                                    )
                                                )
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(12.dp)
                                        ) {
                                            if (project.featured) {
                                                Surface(shape = RoundedCornerShape(50.dp), color = VnRed) {
                                                    Text(
                                                        text = "FEATURED",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = VnWhite,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                            Surface(shape = RoundedCornerShape(50.dp), color = VnBlack.copy(alpha = 0.72f)) {
                                                Text(
                                                    text = project.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = VnWhite,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = project.title,
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = VnWhite
                                            )
                                            Text(
                                                text = "by ${project.ownerName} • ${project.clientType}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = VnGray
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(project.description, style = MaterialTheme.typography.bodyMedium, color = VnGray)
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                project.tools.take(3).forEach { tool ->
                                                    Surface(shape = RoundedCornerShape(6.dp), color = VnSurfaceElevated) {
                                                        Text(
                                                            text = tool,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = VnWhite,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        val url = "${VnDirectoryData.OFFICIAL_DOMAIN}/project/${project.slug}"
                                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "text/plain"
                                                            putExtra(Intent.EXTRA_TEXT, "${project.title} on VN Digital\n$url")
                                                        }
                                                        context.startActivity(Intent.createChooser(intent, strings.share))
                                                    }
                                                ) {
                                                    Icon(Icons.Outlined.Share, contentDescription = strings.share, tint = VnGray)
                                                }
                                                if (project.ownerId == currentUserId) {
                                                    IconButton(onClick = { onDeleteProject(project.id) }) {
                                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete project", tint = VnRed)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = VnRed,
            contentColor = VnWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("portfolio_add_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.addProject)
        }
    }

    if (showAddDialog) {
        AddProjectDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, cat, desc, client, tools, skills, img ->
                onCreateProject(title, cat, desc, client, tools, skills, img, "public")
                showAddDialog = false
            }
        )
    }

    activeProject?.let { proj ->
        AlertDialog(
            containerColor = VnSurface,
            onDismissRequest = { activeProject = null },
            title = { Text(proj.title, color = VnWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(id = resolveVnDrawable(proj.imageKey)),
                        contentDescription = proj.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Text("Client: ${proj.clientType}", style = MaterialTheme.typography.labelLarge, color = VnRed)
                    Text(proj.description, style = MaterialTheme.typography.bodyMedium, color = VnGray)
                    Text(
                        "${VnDirectoryData.OFFICIAL_DOMAIN}/project/${proj.slug}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VnWhite
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { activeProject = null }) {
                    Text("Close", color = VnRed)
                }
            }
        )
    }
}

@Composable
private fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, List<String>, List<String>, String) -> Unit
) {
    val strings = LocalVnStrings.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Design") }
    var clientType by remember { mutableStateOf("Luxury Retail") }
    var description by remember { mutableStateOf("") }
    var toolsText by remember { mutableStateOf("Figma, Blender") }
    var imageKey by remember { mutableStateOf("branding") }

    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text(strings.addProject, color = VnWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(VnDirectoryData.allCategoryNames) { cat ->
                        VnFilterChip(label = cat, selected = category == cat, onClick = { category = cat })
                    }
                }
                OutlinedTextField(
                    value = clientType,
                    onValueChange = { clientType = it },
                    label = { Text("Client type") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Case study description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = toolsText,
                    onValueChange = { toolsText = it },
                    label = { Text("Tools (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("branding" to "Branding", "campaign" to "Campaign", "digital" to "3D Digital")) { (k, l) ->
                        VnFilterChip(label = l, selected = imageKey == k, onClick = { imageKey = k })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tools = toolsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSave(title, category, description, clientType, tools, listOf(category), imageKey)
                },
                enabled = title.trim().length >= 2 && description.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) {
                Text(strings.publish, color = VnWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) }
        }
    )
}
