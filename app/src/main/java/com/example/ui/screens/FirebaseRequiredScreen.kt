package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalVnStrings
import com.example.data.VnDirectoryData
import com.example.ui.components.VnLogoMark
import com.example.ui.theme.VnBlack
import com.example.ui.theme.VnBorder
import com.example.ui.theme.VnGray
import com.example.ui.theme.VnRed
import com.example.ui.theme.VnSurface
import com.example.ui.theme.VnWhite

/**
 * Hard stop screen rendered whenever Firebase App or Cloud Firestore is not connected.
 * Local fallback and demo/guest sessions are strictly disabled.
 */
@Composable
fun FirebaseRequiredScreen(
    hasFirebaseApp: Boolean,
    hasDatabaseId: Boolean,
    hasWebClientId: Boolean,
    language: String,
    onLanguageChange: (String) -> Unit,
    onRetryCheck: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalVnStrings.current
    val isArabic = language == "ar"

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(VnBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("firebase_required_screen")
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VnLogoMark(size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "VN DIGITAL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = VnWhite
                )
            }
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = VnSurface,
                border = BorderStroke(1.dp, VnBorder),
                modifier = Modifier
                    .height(48.dp)
                    .clickable { onLanguageChange(if (isArabic) "en" else "ar") }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Language,
                        contentDescription = "Switch language",
                        tint = VnRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isArabic) "English" else "العربية",
                        style = MaterialTheme.typography.labelLarge,
                        color = VnWhite
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = VnSurface,
            border = BorderStroke(1.dp, VnRed.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(VnRed.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = strings.firebaseNotConnectedTitle,
                        tint = VnRed,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.firebaseNotConnectedTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = VnWhite
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.firebaseNotConnectedBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VnGray
                )

                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E1110),
                    border = BorderStroke(1.dp, VnRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        CheckRow("google-services.json / FirebaseApp", hasFirebaseApp)
                        CheckRow("firestore_database_id", hasDatabaseId)
                        CheckRow("default_web_client_id (Google Sign-In)", hasWebClientId)
                    }
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onRetryCheck,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VnRed,
                        contentColor = VnWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("firebase_retry_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "إعادة فحص الاتصال" else "Recheck Connection",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(VnDirectoryData.OFFICIAL_DOMAIN))
                    runCatching { context.startActivity(intent) }
                }
        ) {
            Text(
                text = "${VnDirectoryData.OFFICIAL_DOMAIN} • ${VnDirectoryData.OWNER_EMAIL}",
                style = MaterialTheme.typography.labelSmall,
                color = VnGray
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = "Open official website",
                tint = VnRed,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CheckRow(label: String, ok: Boolean) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = VnWhite)
        Text(
            text = if (ok) "OK" else "MISSING",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (ok) Color(0xFF22C55E) else VnRed
        )
    }
}
