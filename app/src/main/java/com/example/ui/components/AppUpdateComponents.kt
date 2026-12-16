package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.update.AppUpdateCheckState
import com.example.core.update.RemoteReleaseInfo
import com.example.core.update.UpdateSource
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess

@Composable
fun AppUpdateAvailableDialog(
    release: RemoteReleaseInfo,
    source: UpdateSource,
    onInstallUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!release.isMandatory) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = AmberSecondary,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = "يتوفر تحديث جديد للتطبيق",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberSecondary.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الحالي: v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "الجديد: v${release.versionName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary
                        )
                    }
                }
                Text(
                    text = release.changelog.ifBlank { "تحسينات في الأداء وإصلاحات واستقرار النظام." },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (source == UpdateSource.GOOGLE_PLAY) {
                        "المصدر: تحديث تلقائي عبر متجر Google Play."
                    } else {
                        "ملاحظة: سيتم فتح رابط التحديث الآمن لتنزيل التحديث وتثبيته فوق النسخة الحالية دون فقدان بياناتك."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onInstallUpdate,
                colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_install_update_button")
            ) {
                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تحديث وتثبيت الآن")
            }
        },
        dismissButton = {
            if (!release.isMandatory) {
                OutlinedButton(onClick = onDismiss) {
                    Text("لاحقاً")
                }
            }
        }
    )
}

@Composable
fun AppUpdateSettingsCard(
    autoCheckEnabled: Boolean,
    savedFeedUrl: String,
    updateState: AppUpdateCheckState,
    onToggleAutoCheck: (Boolean) -> Unit,
    onSaveFeedUrl: (String) -> Unit,
    onCheckNow: () -> Unit,
    onInstallUpdate: (RemoteReleaseInfo, UpdateSource) -> Unit,
    onCompletePlayUpdate: () -> Unit
) {
    var feedInput by remember(savedFeedUrl) { mutableStateOf(savedFeedUrl) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = AmberSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "التحديث التلقائي للتطبيق",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الإصدار الحالي: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = autoCheckEnabled,
                    onCheckedChange = onToggleAutoCheck,
                    modifier = Modifier.testTag("auto_update_switch")
                )
            }

            BtpInputField(
                value = feedInput,
                onValueChange = { feedInput = it },
                label = "مصدر التحديث (مثلاً: user/repo على GitHub أو رابط version.json)"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSaveFeedUrl(feedInput) },
                    modifier = Modifier.weight(1f).testTag("save_update_feed_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حفظ المصدر")
                }
                Button(
                    onClick = {
                        if (feedInput.trim() != savedFeedUrl.trim()) {
                            onSaveFeedUrl(feedInput)
                        }
                        onCheckNow()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    modifier = Modifier.weight(1f).testTag("check_updates_now_button")
                ) {
                    if (updateState is AppUpdateCheckState.Checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("فحص التحديثات")
                }
            }

            when (updateState) {
                AppUpdateCheckState.Idle -> Unit
                AppUpdateCheckState.Checking -> {
                    Text(
                        text = "جاري التحقق من وجود تحديثات جديدة...",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberSecondary
                    )
                }
                is AppUpdateCheckState.UpToDate -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "أنت تستخدم أحدث إصدار (${updateState.currentVersion}).",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is AppUpdateCheckState.UpdateAvailable -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberSecondary.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.NewReleases, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "يتوفر الإصدار v${updateState.release.versionName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = updateState.release.changelog.take(100),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onInstallUpdate(updateState.release, updateState.source) },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberSecondary, contentColor = Color.White)
                            ) {
                                Text("تحديث")
                            }
                        }
                    }
                }
                is AppUpdateCheckState.PlayReadyToInstall -> {
                    Button(
                        onClick = onCompletePlayUpdate,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(updateState.message)
                    }
                }
                is AppUpdateCheckState.Error -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StatusDanger, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = updateState.message,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusDanger
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "يدعم الكشف التلقائي عبر Google Play أو GitHub Releases (عند وسم الإصدار بـ v*).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
