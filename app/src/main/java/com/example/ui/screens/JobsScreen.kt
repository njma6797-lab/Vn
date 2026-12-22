package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.JobApplication
import com.example.data.JobListing
import com.example.data.LocalVnStrings
import com.example.data.UiState
import com.example.ui.components.VnCard
import com.example.ui.components.VnEmptyState
import com.example.ui.components.VnFilterChip
import com.example.ui.components.VnSectionHeader
import com.example.ui.theme.VnAmber
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBlue
import com.example.ui.theme.VnEmerald
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnSurfaceElevated
import com.example.ui.theme.VnWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JobsScreen(
    jobsState: UiState<List<JobListing>>,
    myApplicationsState: UiState<List<JobApplication>>,
    onCreateJob: (
        company: String,
        title: String,
        spec: String,
        desc: String,
        skills: List<String>,
        country: String,
        workMode: String,
        compensation: String
    ) -> Unit,
    onApply: (JobListing, String, String) -> Unit,
    onWithdraw: (String) -> Unit
) {
    val strings = LocalVnStrings.current
    var activeTab by remember { mutableStateOf("open") }
    var workModeFilter by remember { mutableStateOf("all") }
    var applyTarget by remember { mutableStateOf<JobListing?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(VnBlack)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                VnSectionHeader(
                    title = strings.navJobs,
                    subtitle = "Global roles, freelance briefs & creative collaborations"
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VnFilterChip(label = "Opportunities", selected = activeTab == "open", onClick = { activeTab = "open" })
                    VnFilterChip(label = "My Applications", selected = activeTab == "apps", onClick = { activeTab = "apps" })
                }
            }

            if (activeTab == "open") {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("all" to strings.all, "remote" to "Remote", "hybrid" to "Hybrid", "onsite" to "On-site")) { (k, l) ->
                            VnFilterChip(label = l, selected = workModeFilter == k, onClick = { workModeFilter = k })
                        }
                    }
                }

                when (jobsState) {
                    is UiState.Loading -> item {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(32.dp)) {
                            CircularProgressIndicator(color = VnRed)
                        }
                    }
                    is UiState.Error -> item {
                        VnEmptyState(icon = Icons.Filled.WorkOutline, title = "Jobs unavailable", body = jobsState.message)
                    }
                    is UiState.Success -> {
                        val filtered = if (workModeFilter == "all") jobsState.data
                        else jobsState.data.filter { it.workMode == workModeFilter }

                        if (filtered.isEmpty()) {
                            item { VnEmptyState(icon = Icons.Filled.WorkOutline) }
                        } else {
                            items(filtered, key = { it.id }) { job ->
                                VnCard {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(job.companyName, style = MaterialTheme.typography.labelLarge, color = VnRed)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                job.title,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = VnWhite
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(6.dp), color = VnSurfaceElevated) {
                                            Text(
                                                job.workMode.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = VnWhite,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = VnGray, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${job.country} • ${job.compensationRange.ifBlank { "Open" }}", style = MaterialTheme.typography.bodySmall, color = VnGray)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(job.description, style = MaterialTheme.typography.bodyMedium, color = VnGray)
                                    Spacer(Modifier.height(10.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        job.requiredSkills.take(5).forEach { skill ->
                                            Surface(shape = RoundedCornerShape(6.dp), color = VnSurfaceElevated) {
                                                Text(skill, style = MaterialTheme.typography.labelSmall, color = VnWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { applyTarget = job },
                                        colors = ButtonDefaults.buttonColors(containerColor = VnRed),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text(strings.apply, color = VnWhite)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                when (myApplicationsState) {
                    is UiState.Loading -> item { CircularProgressIndicator(color = VnRed) }
                    is UiState.Error -> item { VnEmptyState(icon = Icons.Filled.WorkOutline, title = "Error", body = myApplicationsState.message) }
                    is UiState.Success -> {
                        if (myApplicationsState.data.isEmpty()) {
                            item {
                                VnEmptyState(
                                    icon = Icons.Filled.WorkOutline,
                                    title = "No applications yet",
                                    body = "Apply to open roles or creative collaborations to track them here."
                                )
                            }
                        } else {
                            items(myApplicationsState.data, key = { it.id }) { app ->
                                val statusColor = when (app.status) {
                                    "shortlisted" -> VnEmerald
                                    "rejected" -> VnRed
                                    "withdrawn" -> VnGray
                                    else -> VnAmber
                                }
                                VnCard {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, color = VnWhite, modifier = Modifier.weight(1f))
                                        Surface(shape = RoundedCornerShape(50.dp), color = statusColor.copy(alpha = 0.16f)) {
                                            Text(
                                                app.status.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(app.coverMessage, style = MaterialTheme.typography.bodySmall, color = VnGray)
                                    if (app.status == "submitted") {
                                        Spacer(Modifier.height(10.dp))
                                        OutlinedButton(onClick = { onWithdraw(app.id) }) {
                                            Text(strings.withdraw, color = VnWhite)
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
            onClick = { showCreateDialog = true },
            containerColor = VnRed,
            contentColor = VnWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("jobs_create_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = strings.postOpportunity)
        }
    }

    applyTarget?.let { job ->
        ApplyJobDialog(
            job = job,
            onDismiss = { applyTarget = null },
            onSubmit = { cover, url ->
                onApply(job, cover, url)
                applyTarget = null
            }
        )
    }

    if (showCreateDialog) {
        PostJobDialog(
            onDismiss = { showCreateDialog = false },
            onPublish = { company, title, spec, desc, skills, country, mode, comp ->
                onCreateJob(company, title, spec, desc, skills, country, mode, comp)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun ApplyJobDialog(job: JobListing, onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    val strings = LocalVnStrings.current
    var cover by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://vndigital.duckdns.org") }
    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text("Apply: ${job.title}", color = VnWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Applying does not guarantee selection or payment. Share your relevant experience below.", style = MaterialTheme.typography.bodySmall, color = VnBlue)
                OutlinedTextField(
                    value = cover,
                    onValueChange = { cover = it },
                    label = { Text("Cover note") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Portfolio link (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(cover, url) },
                enabled = cover.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) { Text(strings.submitApplication, color = VnWhite) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) } }
    )
}

@Composable
private fun PostJobDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, List<String>, String, String, String) -> Unit
) {
    val strings = LocalVnStrings.current
    var company by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("Brand Identity Designer") }
    var desc by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("Branding, Figma") }
    var country by remember { mutableStateOf("Remote") }
    var workMode by remember { mutableStateOf("remote") }
    var comp by remember { mutableStateOf("Project-based") }

    AlertDialog(
        containerColor = VnSurface,
        onDismissRequest = onDismiss,
        title = { Text(strings.postOpportunity, color = VnWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company / Studio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Role title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialization") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills (comma-separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("remote", "hybrid", "onsite")) { m ->
                        VnFilterChip(label = m, selected = workMode == m, onClick = { workMode = m })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val list = skills.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onPublish(company, title, spec, desc, list, country, workMode, comp)
                },
                enabled = company.length >= 2 && title.length >= 2 && desc.length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = VnRed)
            ) { Text(strings.publish, color = VnWhite) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = VnGray) } }
    )
}
