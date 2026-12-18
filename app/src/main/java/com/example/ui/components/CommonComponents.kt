package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.GoldBrightOnDark
import com.example.ui.theme.SkyBrightOnDark
import com.example.ui.theme.CrimsonBrightOnDark
import com.example.ui.theme.AmberBrightOnDark
import com.example.ui.theme.VioletBrightOnDark
import com.example.ui.util.formatCompactInr
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.data.model.ForecastBarPoint
import com.example.ui.theme.ChartAmber
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.ChartPurple
import com.example.ui.theme.ChartRose
import com.example.ui.theme.ChartTeal
import com.example.ui.theme.AlabasterBg
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderObsidian
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltOnContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.InkMutedOnDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LocalIbmsPalette
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOnPrimary
import com.example.ui.theme.ObsidianPrimary
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SkyPositive
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.VioletTertiary
import com.example.ui.theme.auroraMeshBackground
import com.example.ui.viewmodel.ChartBucketPoint
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

// =====================================================================
// CRED-Inspired Architectural Elevated Card System (Zero Green)
// =====================================================================

@Composable
fun CredElevatedCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    borderColor: Color = Color.Unspecified,
    elevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIbmsPalette.current
    val resolvedContainer = when {
        containerColor == Color.Unspecified -> palette.cardGlass
        palette.isDark && (containerColor == SurfacePure || containerColor == AlabasterBg) -> palette.cardGlass
        palette.isDark && containerColor == SurfaceMuted -> palette.cardMuted
        else -> containerColor
    }
    val resolvedBorder = when {
        borderColor == Color.Unspecified -> palette.border
        palette.isDark && borderColor == BorderHairline -> palette.border
        else -> borderColor
    }
    val resolvedElevation = if (palette.isDark) 2.dp else elevation

    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = resolvedContainer,
            shadowElevation = resolvedElevation,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, resolvedBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = modifier
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            color = resolvedContainer,
            shadowElevation = resolvedElevation,
            tonalElevation = 0.dp,
            border = BorderStroke(1.dp, resolvedBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = modifier
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun CredObsidianCard(
    modifier: Modifier = Modifier,
    elevation: Dp = 10.dp,
    borderColor: Color = BorderObsidian,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    CredElevatedCard(
        modifier = modifier,
        containerColor = ObsidianPrimary,
        borderColor = borderColor,
        elevation = elevation,
        onClick = onClick,
        content = content
    )
}

@Composable
fun CredBracketCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    bracketColor: Color = Color.Unspecified,
    elevation: Dp = 7.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalIbmsPalette.current
    val resolvedBracket = if (bracketColor == Color.Unspecified) palette.accentPurple else bracketColor
    val bracketOverlayModifier = Modifier.drawBehind {
        val len = 14.dp.toPx()
        val inset = 5.dp.toPx()
        val strokeW = 2.dp.toPx()
        // Top-left L bracket
        drawLine(resolvedBracket, Offset(inset, inset), Offset(inset + len, inset), strokeWidth = strokeW)
        drawLine(resolvedBracket, Offset(inset, inset), Offset(inset, inset + len), strokeWidth = strokeW)
        // Bottom-right L bracket
        val r = size.width - inset
        val b = size.height - inset
        drawLine(resolvedBracket, Offset(r - len, b), Offset(r, b), strokeWidth = strokeW)
        drawLine(resolvedBracket, Offset(r, b - len), Offset(r, b), strokeWidth = strokeW)
    }

    CredElevatedCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = palette.border,
        elevation = elevation,
        onClick = onClick
    ) {
        Column(modifier = bracketOverlayModifier, content = content)
    }
}

@Composable
fun CredCircleBadge(
    icon: ImageVector,
    tint: Color = InkPrimary,
    containerColor: Color = SurfaceMuted,
    size: Dp = 40.dp,
    elevation: Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = CircleShape,
        shadowElevation = elevation,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.22f)),
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

@Composable
fun CredCircleTextBadge(
    text: String,
    textColor: Color = ObsidianOnPrimary,
    containerColor: Color = ObsidianPrimary,
    size: Dp = 38.dp,
    elevation: Dp = 3.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = CircleShape,
        shadowElevation = elevation,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CredCircleActionTile(
    icon: ImageVector,
    label: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                color = palette.card,
                shape = CircleShape,
                shadowElevation = if (palette.isDark) 2.dp else 4.dp,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = palette.accentPurple,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = palette.accentPurple,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(top = 42.dp)
                ) {
                    Text(
                        text = badgeText.uppercase(),
                        style = CredOverlineStyle.copy(fontSize = 8.sp),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CredSquareActionTile(
    icon: ImageVector,
    label: String,
    value: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
    ) {
        Surface(
            onClick = onClick,
            color = palette.card,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = if (palette.isDark) 2.dp else 3.dp,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = palette.accentPurple,
                    modifier = Modifier.size(24.dp)
                )
                if (!value.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =====================================================================
// Purposeful Alert Dialogs (Discard, Save, Delete, Permission Recovery)
// =====================================================================

@Composable
fun CredConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    confirmColor: Color = ObsidianPrimary,
    icon: ImageVector? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        icon = icon?.let {
            {
                CredCircleBadge(
                    icon = it,
                    tint = confirmColor,
                    containerColor = confirmColor.copy(alpha = 0.1f),
                    size = 44.dp
                )
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = confirmColor,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("dialog_confirm_button")
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_dismiss_button")
            ) {
                Text(dismissLabel, fontWeight = FontWeight.Bold, color = palette.textSecondary)
            }
        }
    )
}

@Composable
fun PermissionRecoveryDialog(
    title: String,
    message: String,
    acceptLabel: String,
    dismissLabel: String,
    secondaryLabel: String? = null,
    onAccept: () -> Unit,
    onSecondary: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        icon = {
            CredCircleBadge(
                icon = Icons.Default.Security,
                tint = palette.accentBlue,
                containerColor = palette.accentBlue.copy(alpha = 0.14f),
                size = 46.dp
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accentPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("permission_accept_button")
            ) {
                Text(acceptLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (secondaryLabel != null && onSecondary != null) {
                    OutlinedButton(
                        onClick = onSecondary,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(secondaryLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(dismissLabel, color = palette.textSecondary)
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubScreenScaffold(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalIbmsPalette.current
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent,
        modifier = Modifier.fillMaxSize().auroraMeshBackground(palette.isDark),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(palette.navBarBg)) {
                TopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle.uppercase(),
                                    style = CredOverlineStyle,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = 10.dp, end = 4.dp)) {
                            Surface(
                                onClick = onBack,
                                color = palette.cardMuted,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .testTag("subscreen_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    },
                    actions = actions,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = palette.textPrimary,
                        actionIconContentColor = palette.textPrimary
                    )
                )
                androidx.compose.material3.HorizontalDivider(color = palette.border, thickness = 1.dp)
            }
        },
        floatingActionButton = floatingActionButton
    ) { innerPadding ->
        content(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}

@Composable
fun TrainingTipBanner(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier
) {
    if (!visible || text.isBlank()) return
    CredElevatedCard(
        containerColor = ObsidianPrimary,
        borderColor = BorderObsidian,
        elevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CredCircleBadge(
                icon = Icons.Default.School,
                tint = ObsidianOnPrimary,
                containerColor = ObsidianElevated,
                size = 34.dp
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianOnPrimary
            )
        }
    }
}

@Composable
fun LanguageSelectorRow(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val langPalette = LocalIbmsPalette.current
        AppLanguage.entries.forEach { lang ->
            val isSelected = lang == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(lang) },
                label = {
                    Text(
                        text = lang.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = langPalette.accentPurple,
                    selectedLabelColor = Color.White,
                    containerColor = langPalette.card,
                    labelColor = langPalette.textPrimary
                ),
                modifier = Modifier.testTag("lang_chip_${lang.code}")
            )
        }
    }
}

@Composable
fun BoldMetricCard(
    title: String,
    value: String,
    accentColor: Color,
    containerColor: Color = Color.Unspecified,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    CredBracketCard(
        modifier = modifier.fillMaxHeight(),
        containerColor = if (containerColor == Color.Unspecified) palette.card else containerColor,
        bracketColor = accentColor,
        elevation = 6.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = CredOverlineStyle,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = CredMonoLargeStyle,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun credDarkTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ObsidianOnPrimary,
    unfocusedTextColor = ObsidianOnPrimary,
    focusedLabelColor = GoldBrightOnDark,
    unfocusedLabelColor = InkMutedOnDark,
    focusedBorderColor = GoldBrightOnDark,
    unfocusedBorderColor = BorderObsidian,
    cursorColor = GoldBrightOnDark,
    focusedPlaceholderColor = InkMutedOnDark,
    unfocusedPlaceholderColor = InkMutedOnDark
)

@Composable
fun CredAnimatedLoadingScreen(
    title: String = "IBMS VAULT",
    subtitle: String = "Syncing live stock, bills & ledger...",
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .auroraMeshBackground(palette.isDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            // Nova: three bouncing saffron dots (res/raw/nova_loading.json) instead of the old blue/purple orbit.
            com.example.ui.nova.NovaLottie(
                rawRes = com.example.ui.nova.NovaAnimations.Loading,
                size = 112.dp
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = CredOverlineStyle,
                    color = palette.accentPurple
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun MultiModeAnalyticsDeck(
    actualPoints: List<ChartBucketPoint>,
    forecastPoints: List<ForecastBarPoint>,
    categoryShare: List<Pair<String, Double>>,
    paymentShare: List<Pair<String, Double>>,
    salesLabel: String,
    purchaseLabel: String,
    profitLabel: String,
    forecastLabel: String,
    modifier: Modifier = Modifier
) {
    var selectedChartType by remember { mutableStateOf(0) } // 0=Bar, 1=Line, 2=Donut, 3=Picto
    val chartTypes = listOf("Bar", "Trend Line", "Donut Share", "Pictograph")
    val palette = LocalIbmsPalette.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            chartTypes.forEachIndexed { idx, label ->
                val active = selectedChartType == idx
                Surface(
                    onClick = { selectedChartType = idx },
                    color = if (active) palette.accentPurple else palette.cardMuted,
                    border = BorderStroke(1.dp, if (active) palette.accentPurple else palette.border),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("chart_mode_$idx")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (active) Color.White else palette.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        when (selectedChartType) {
            0 -> AnimatedSalesProfitChart(
                actualPoints = actualPoints,
                forecastPoints = forecastPoints,
                salesLabel = salesLabel,
                purchaseLabel = purchaseLabel,
                profitLabel = profitLabel,
                forecastLabel = forecastLabel
            )
            1 -> AnimatedLineAreaChart(
                actualPoints = actualPoints,
                forecastPoints = forecastPoints,
                salesLabel = salesLabel,
                profitLabel = profitLabel,
                forecastLabel = forecastLabel
            )
            2 -> AnimatedDonutShareChart(
                categoryShare = categoryShare,
                paymentShare = paymentShare,
                actualPoints = actualPoints
            )
            else -> AnimatedPictographChart(
                actualPoints = actualPoints,
                salesLabel = salesLabel,
                profitLabel = profitLabel
            )
        }
    }
}

@Composable
fun AnimatedSalesProfitChart(
    actualPoints: List<ChartBucketPoint>,
    forecastPoints: List<ForecastBarPoint>,
    salesLabel: String,
    purchaseLabel: String,
    profitLabel: String,
    forecastLabel: String,
    modifier: Modifier = Modifier
) {
    var playAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(actualPoints, forecastPoints) {
        playAnimation = false
        playAnimation = true
    }
    val progress by animateFloatAsState(
        targetValue = if (playAnimation) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "chart_anim"
    )

    val allValues = actualPoints.flatMap { listOf(it.sales, it.purchase, kotlin.math.max(0.0, it.profit)) } +
        forecastPoints.flatMap { listOf(it.sales, kotlin.math.max(0.0, it.profit)) }
    val maxVal = (allValues.maxOrNull() ?: 1000.0).coerceAtLeast(100.0)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChartLegendDot(color = ChartBlue, label = salesLabel)
            ChartLegendDot(color = ChartOrange, label = purchaseLabel)
            ChartLegendDot(color = ChartTeal, label = profitLabel)
            if (forecastPoints.isNotEmpty()) {
                ChartLegendDot(color = ChartPurple, label = forecastLabel)
            }
        }

        // Crisp numeric scale header
        val chartPalette = LocalIbmsPalette.current
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Peak: ${formatCompactInr(maxVal)}", style = MaterialTheme.typography.labelSmall, color = chartPalette.textSecondary, fontWeight = FontWeight.Bold)
            Text("Total Sales: ${formatCompactInr(actualPoints.sumOf { it.sales })}", style = MaterialTheme.typography.labelSmall, color = chartPalette.textPrimary, fontWeight = FontWeight.ExtraBold)
        }

        val totalSlots = actualPoints.size + forecastPoints.size
        if (totalSlots == 0) {
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No bill activity in selected range.", style = MaterialTheme.typography.bodyMedium, color = chartPalette.textSecondary)
            }
        } else {
            // Top numeric value row above each bar slot so numbers are ALWAYS readable
            Row(modifier = Modifier.fillMaxWidth()) {
                actualPoints.forEach { pt ->
                    Text(
                        text = if (pt.sales > 0) formatCompactInr(pt.sales) else if (pt.purchase > 0) "-${formatCompactInr(pt.purchase)}" else "₹0",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (pt.sales > 0) ChartBlue else chartPalette.textSecondary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f)
                    )
                }
                forecastPoints.forEach { fpt ->
                    Text(
                        text = formatCompactInr(fpt.sales),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = ChartPurple,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Canvas(
                modifier = Modifier.fillMaxWidth().height(165.dp)
            ) {
                val chartHeight = size.height - 12.dp.toPx()
                val slotWidth = size.width / totalSlots.coerceAtLeast(1)
                val barW = (slotWidth * 0.22f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                val gap = 3.dp.toPx()

                for (i in 0..3) {
                    val y = chartHeight * (i / 3f)
                    drawLine(
                        color = chartPalette.border,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (forecastPoints.isNotEmpty() && actualPoints.isNotEmpty()) {
                    val divX = actualPoints.size * slotWidth
                    drawLine(
                        color = ChartPurple,
                        start = Offset(divX, 0f),
                        end = Offset(divX, chartHeight),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                actualPoints.forEachIndexed { idx, pt ->
                    val centerX = idx * slotWidth + slotWidth / 2f
                    val sH = ((pt.sales / maxVal).toFloat().coerceIn(0f, 1f)) * chartHeight * progress
                    val pH = ((pt.purchase / maxVal).toFloat().coerceIn(0f, 1f)) * chartHeight * progress
                    val prH = ((kotlin.math.max(0.0, pt.profit) / maxVal).toFloat().coerceIn(0f, 1f)) * chartHeight * progress

                    val startX = centerX - (barW * 1.5f + gap)
                    if (sH > 1f) {
                        drawRoundRect(
                            color = ChartBlue,
                            topLeft = Offset(startX, chartHeight - sH),
                            size = Size(barW, sH),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                    if (pH > 1f) {
                        drawRoundRect(
                            color = ChartOrange,
                            topLeft = Offset(startX + barW + gap, chartHeight - pH),
                            size = Size(barW, pH),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                    if (prH > 1f) {
                        drawRoundRect(
                            color = ChartTeal,
                            topLeft = Offset(startX + (barW + gap) * 2f, chartHeight - prH),
                            size = Size(barW, prH),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }

                var prevForecastTop: Offset? = null
                forecastPoints.forEachIndexed { idx, fpt ->
                    val slotIdx = actualPoints.size + idx
                    val centerX = slotIdx * slotWidth + slotWidth / 2f
                    val sH = ((fpt.sales / maxVal).toFloat().coerceIn(0f, 1f)) * chartHeight * progress
                    val prH = ((kotlin.math.max(0.0, fpt.profit) / maxVal).toFloat().coerceIn(0f, 1f)) * chartHeight * progress

                    drawRoundRect(
                        color = ChartPurple.copy(alpha = 0.35f),
                        topLeft = Offset(centerX - barW - gap / 2f, chartHeight - sH),
                        size = Size(barW, sH),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    drawRoundRect(
                        color = ChartTeal.copy(alpha = 0.38f),
                        topLeft = Offset(centerX + gap / 2f, chartHeight - prH),
                        size = Size(barW, prH),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    val topPoint = Offset(centerX - barW / 2f, chartHeight - sH)
                    prevForecastTop?.let { prev ->
                        drawLine(
                            color = ChartPurple,
                            start = prev,
                            end = topPoint,
                            strokeWidth = 2.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }
                    drawCircle(color = ChartPurple, radius = 4.dp.toPx(), center = topPoint)
                    prevForecastTop = topPoint
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                actualPoints.forEach { pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
                forecastPoints.forEach { fpt ->
                    Text(
                        text = fpt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = ChartPurple,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }
            }

            // Profit numeric callout row
            Row(modifier = Modifier.fillMaxWidth()) {
                actualPoints.forEach { pt ->
                    Text(
                        text = if (pt.profit != 0.0) "P:${formatCompactInr(pt.profit)}" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = ChartTeal,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f)
                    )
                }
                forecastPoints.forEach { fpt ->
                    Text(
                        text = "P:${formatCompactInr(fpt.profit)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = ChartPurple,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedLineAreaChart(
    actualPoints: List<ChartBucketPoint>,
    forecastPoints: List<ForecastBarPoint>,
    salesLabel: String,
    profitLabel: String,
    forecastLabel: String
) {
    var play by remember { mutableStateOf(false) }
    LaunchedEffect(actualPoints, forecastPoints) { play = false; play = true }
    val progress by animateFloatAsState(
        targetValue = if (play) 1f else 0f,
        animationSpec = tween(durationMillis = 850),
        label = "line_anim"
    )

    val combinedSales = actualPoints.map { it.label to it.sales } + forecastPoints.map { it.label to it.sales }
    val combinedProfit = actualPoints.map { it.label to it.profit } + forecastPoints.map { it.label to it.profit }
    val maxVal = (combinedSales.maxOfOrNull { it.second } ?: 1000.0).coerceAtLeast(100.0)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ChartLegendDot(color = ChartBlue, label = "$salesLabel Curve")
            ChartLegendDot(color = ChartTeal, label = profitLabel)
            if (forecastPoints.isNotEmpty()) ChartLegendDot(color = ChartOrange, label = forecastLabel)
        }

        if (combinedSales.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                Text("Record bills to plot trend line.", color = InkSecondary)
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                combinedSales.forEachIndexed { idx, (_, value) ->
                    Text(
                        text = formatCompactInr(value),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = if (idx >= actualPoints.size) ChartOrange else ChartBlue,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val h = size.height - 14.dp.toPx()
                val slotW = size.width / combinedSales.size.coerceAtLeast(1)

                for (i in 0..3) {
                    val y = h * (i / 3f)
                    drawLine(BorderHairline, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                }

                val salesPts = combinedSales.mapIndexed { idx, (_, v) ->
                    val x = idx * slotW + slotW / 2f
                    val y = h - ((v / maxVal).toFloat().coerceIn(0f, 1f)) * h * progress
                    Offset(x, y)
                }
                val profitPts = combinedProfit.mapIndexed { idx, (_, v) ->
                    val x = idx * slotW + slotW / 2f
                    val y = h - ((kotlin.math.max(0.0, v) / maxVal).toFloat().coerceIn(0f, 1f)) * h * progress
                    Offset(x, y)
                }

                if (salesPts.size >= 2) {
                    val areaPath = Path().apply {
                        moveTo(salesPts.first().x, h)
                        salesPts.forEach { lineTo(it.x, it.y) }
                        lineTo(salesPts.last().x, h)
                        close()
                    }
                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(ChartBlue.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
                    for (i in 0 until salesPts.lastIndex) {
                        val isFc = i >= actualPoints.lastIndex && forecastPoints.isNotEmpty()
                        drawLine(
                            color = if (isFc) ChartOrange else ChartBlue,
                            start = salesPts[i],
                            end = salesPts[i + 1],
                            strokeWidth = 3.dp.toPx(),
                            pathEffect = if (isFc) PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f) else null
                        )
                    }
                }
                if (profitPts.size >= 2) {
                    for (i in 0 until profitPts.lastIndex) {
                        drawLine(
                            color = ChartTeal,
                            start = profitPts[i],
                            end = profitPts[i + 1],
                            strokeWidth = 2.2.dp.toPx()
                        )
                    }
                }
                salesPts.forEachIndexed { idx, pt ->
                    drawCircle(
                        color = if (idx >= actualPoints.size) ChartOrange else ChartBlue,
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(color = SurfacePure, radius = 2.dp.toPx(), center = pt)
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                combinedSales.forEach { (label, _) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedDonutShareChart(
    categoryShare: List<Pair<String, Double>>,
    paymentShare: List<Pair<String, Double>>,
    actualPoints: List<ChartBucketPoint>
) {
    var modeIdx by remember { mutableStateOf(0) } // 0 = Category Mix, 1 = Payment Mode Mix
    val slices = remember(modeIdx, categoryShare, paymentShare, actualPoints) {
        val raw = if (modeIdx == 0) categoryShare else paymentShare
        if (raw.isNotEmpty()) raw
        else {
            val s = actualPoints.sumOf { it.sales }
            val p = actualPoints.sumOf { it.purchase }
            val pr = kotlin.math.max(0.0, actualPoints.sumOf { it.profit })
            listOf("Sales" to s, "Purchase" to p, "Profit" to pr).filter { it.second > 0.0 }
        }
    }

    var play by remember { mutableStateOf(false) }
    LaunchedEffect(slices) { play = false; play = true }
    val sweepProgress by animateFloatAsState(
        targetValue = if (play) 1f else 0f,
        animationSpec = tween(durationMillis = 900),
        label = "donut_anim"
    )

    val palette = listOf(ChartBlue, ChartOrange, ChartTeal, ChartPurple, ChartAmber, ChartRose)
    val total = slices.sumOf { it.second }.coerceAtLeast(1.0)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val donutPalette = LocalIbmsPalette.current
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = modeIdx == 0,
                onClick = { modeIdx = 0 },
                label = { Text("Category Sales Split", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = donutPalette.accentPurple,
                    selectedLabelColor = if (donutPalette.isDark) Color(0xFF07231A) else Color.White,
                    containerColor = SurfaceMuted,
                    labelColor = InkPrimary
                )
            )
            FilterChip(
                selected = modeIdx == 1,
                onClick = { modeIdx = 1 },
                label = { Text("Payment Modes", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = donutPalette.accentPurple,
                    selectedLabelColor = if (donutPalette.isDark) Color(0xFF07231A) else Color.White,
                    containerColor = SurfaceMuted,
                    labelColor = InkPrimary
                )
            )
        }

        if (slices.isEmpty() || slices.sumOf { it.second } <= 0.0) {
            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                Text("No bill totals yet to draw Donut split.", color = InkSecondary)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(148.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        var startAngle = -90f
                        slices.forEachIndexed { idx, (_, value) ->
                            val sweep = ((value / total) * 360.0).toFloat() * sweepProgress
                            drawArc(
                                color = palette[idx % palette.size],
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                                useCenter = false,
                                style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL", style = CredOverlineStyle.copy(fontSize = 8.sp), color = InkSecondary)
                        Text(
                            text = formatCompactInr(slices.sumOf { it.second }),
                            style = CredMonoMediumStyle,
                            color = InkPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    slices.forEachIndexed { idx, (label, value) ->
                        val pct = ((value / total) * 100.0).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(palette[idx % palette.size])
                                )
                                Text(
                                    text = "$label ($pct%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = formatCompactInr(value),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedPictographChart(
    actualPoints: List<ChartBucketPoint>,
    salesLabel: String,
    profitLabel: String
) {
    var play by remember { mutableStateOf(false) }
    LaunchedEffect(actualPoints) { play = false; play = true }
    val progress by animateFloatAsState(
        targetValue = if (play) 1f else 0f,
        animationSpec = tween(durationMillis = 750),
        label = "picto_anim"
    )

    val maxSales = (actualPoints.maxOfOrNull { it.sales } ?: 1000.0).coerceAtLeast(100.0)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "EACH BLOCK ≈ ${(maxSales / 10.0).toInt().coerceAtLeast(1)} ₹ • LIVE NUMERIC PICTOGRAPH",
            style = CredOverlineStyle.copy(fontSize = 9.sp),
            color = InkSecondary
        )
        actualPoints.forEach { pt ->
            val filledBlocks = (((pt.sales / maxSales) * 10.0) * progress).toInt().coerceIn(0, 10)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = pt.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    modifier = Modifier.width(34.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    repeat(10) { step ->
                        val lit = step < filledBlocks
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        !lit -> SurfaceMuted
                                        step >= 7 -> ChartOrange
                                        step >= 4 -> ChartBlue
                                        else -> ChartTeal
                                    }
                                )
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(68.dp)) {
                    Text(
                        text = formatCompactInr(pt.sales),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )
                    Text(
                        text = "+${formatCompactInr(pt.profit)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = ChartTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun SignaturePreviewBox(
    strokesData: String,
    placeholderText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val strokes = remember(strokesData) { parseStrokes(strokesData) }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .border(1.5.dp, palette.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("signature_preview_box"),
        contentAlignment = Alignment.Center
    ) {
        if (strokes.isEmpty()) {
            Text(
                text = placeholderText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                drawScaledSignature(strokes, size.width, size.height, palette.textPrimary)
            }
        }
    }
}

@Composable
fun SignaturePadScreen(
    title: String,
    initialStrokes: String,
    clearLabel: String,
    saveLabel: String,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalIbmsPalette.current
    var strokes by remember(initialStrokes) { mutableStateOf(parseStrokes(initialStrokes)) }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    SubScreenScaffold(
        title = title,
        subtitle = "Draw cleanly with finger or stylus",
        onBack = onBack
    ) { innerModifier ->
        Column(
            modifier = innerModifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "AUTHORIZED SIGNATURE PAD",
                style = CredOverlineStyle,
                color = palette.textSecondary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.card)
                    .border(2.dp, palette.accentPurple, RoundedCornerShape(18.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            var currentPoints = listOf(down.position)
                            activeStroke = currentPoints
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                change.consume()
                                currentPoints = currentPoints + change.position
                                activeStroke = currentPoints
                            }
                            if (currentPoints.isNotEmpty()) {
                                strokes = strokes + listOf(currentPoints)
                            }
                            activeStroke = emptyList()
                        }
                    }
                    .testTag("signature_draw_canvas")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        color = palette.border,
                        start = Offset(24.dp.toPx(), size.height * 0.78f),
                        end = Offset(size.width - 24.dp.toPx(), size.height * 0.78f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                    val renderStroke: (List<Offset>) -> Unit = { pts ->
                        if (pts.size == 1) {
                            drawCircle(color = palette.textPrimary, radius = 2.5.dp.toPx(), center = pts.first())
                        } else if (pts.size >= 2) {
                            val path = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                for (i in 1 until pts.size) {
                                    val prev = pts[i - 1]
                                    val curr = pts[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    val midY = (prev.y + curr.y) / 2f
                                    quadraticTo(prev.x, prev.y, midX, midY)
                                }
                                lineTo(pts.last().x, pts.last().y)
                            }
                            drawPath(
                                path = path,
                                color = palette.textPrimary,
                                style = Stroke(
                                    width = 4.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                    strokes.forEach(renderStroke)
                    renderStroke(activeStroke)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (strokes.isNotEmpty()) strokes = strokes.dropLast(1)
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Undo")
                }
                OutlinedButton(
                    onClick = {
                        strokes = emptyList()
                        activeStroke = emptyList()
                    },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("clear_signature_button")
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(clearLabel)
                }
                Button(
                    onClick = { onSave(serializeStrokes(strokes)) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPurple, contentColor = Color.White),
                    modifier = Modifier.weight(1.3f).height(52.dp).testTag("save_signature_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(saveLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawScaledSignature(
    strokes: List<List<Offset>>,
    targetW: Float,
    targetH: Float,
    strokeColor: Color
) {
    val all = strokes.flatten()
    if (all.isEmpty()) return
    val minX = all.minOf { it.x }
    val maxX = all.maxOf { it.x }.coerceAtLeast(minX + 10f)
    val minY = all.minOf { it.y }
    val maxY = all.maxOf { it.y }.coerceAtLeast(minY + 10f)
    val scale = minOf(targetW / (maxX - minX), targetH / (maxY - minY))
    strokes.forEach { pts ->
        if (pts.size >= 2) {
            val path = Path().apply {
                moveTo((pts.first().x - minX) * scale, (pts.first().y - minY) * scale)
                pts.drop(1).forEach { pt ->
                    lineTo((pt.x - minX) * scale, (pt.y - minY) * scale)
                }
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private fun serializeStrokes(strokes: List<List<Offset>>): String =
    strokes.takeLast(40).joinToString("|") { stroke ->
        stroke.take(120).joinToString(";") { pt -> "${pt.x.toInt()},${pt.y.toInt()}" }
    }.take(19500)

private fun parseStrokes(raw: String): List<List<Offset>> {
    if (raw.isBlank()) return emptyList()
    return raw.split("|").mapNotNull { strokeStr ->
        val pts = strokeStr.split(";").mapNotNull { pair ->
            val parts = pair.split(",")
            if (parts.size == 2) {
                val x = parts[0].toFloatOrNull()
                val y = parts[1].toFloatOrNull()
                if (x != null && y != null) Offset(x, y) else null
            } else null
        }
        if (pts.isNotEmpty()) pts else null
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerScreen(
    title: String,
    onBarcodeDetected: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    var manualBarcode by remember { mutableStateOf("") }
    var showManualInput by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    val laserTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserPos by laserTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            showPermissionDeniedDialog = true
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(torchEnabled, boundCamera) {
        runCatching { boundCamera?.cameraControl?.enableTorch(torchEnabled) }
    }

    if (showPermissionDeniedDialog && !hasCameraPermission) {
        PermissionRecoveryDialog(
            title = "Camera Permission Denied",
            message = "Allow Camera permission so IBMS can scan wholesale product barcodes instantly. You can also open App Settings or enter the barcode manually.",
            acceptLabel = "Allow Camera",
            dismissLabel = "Manual Entry",
            secondaryLabel = "App Settings",
            onAccept = {
                showPermissionDeniedDialog = false
                launcher.launch(Manifest.permission.CAMERA)
            },
            onSecondary = {
                showPermissionDeniedDialog = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            onDismiss = {
                showPermissionDeniedDialog = false
                showManualInput = true
            }
        )
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060914))
            .testTag("barcode_scanner_hud")
    ) {
        if (hasCameraPermission) {
            val executor = remember { Executors.newSingleThreadExecutor() }
            val scanner = remember { BarcodeScanning.getClient() }
            DisposableEffect(Unit) {
                onDispose {
                    runCatching { boundCamera?.cameraControl?.enableTorch(false) }
                    executor.shutdown()
                    scanner.close()
                }
            }

            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                        var handled = false
                        analysis.setAnalyzer(executor) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage != null && !handled) {
                                val input = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees
                                )
                                scanner.process(input)
                                    .addOnSuccessListener { barcodes ->
                                        val code = barcodes.firstOrNull()?.rawValue
                                        if (!code.isNullOrBlank() && !handled) {
                                            handled = true
                                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                            com.example.ui.util.SuccessSoundPlayer.playSuccessChime()
                                            onBarcodeDetected(code)
                                        }
                                    }
                                    .addOnCompleteListener {
                                        imageProxy.close()
                                    }
                            } else {
                                imageProxy.close()
                            }
                        }
                        try {
                            cameraProvider.unbindAll()
                            boundCamera = cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                analysis
                            )
                        } catch (_: Exception) {
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Sleek Fintech Viewfinder Mask + Luminous Corner Brackets + Animated Neon Laser Sweep
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameW = size.width * 0.78f
                val frameH = (size.height * 0.30f).coerceIn(200f, 340f)
                val left = (size.width - frameW) / 2f
                val top = (size.height - frameH) / 2f - 40f
                val right = left + frameW
                val bottom = top + frameH

                // Darkened vignette around scan window
                val mask = Color(0x99060914)
                drawRect(mask, topLeft = Offset(0f, 0f), size = Size(size.width, top))
                drawRect(mask, topLeft = Offset(0f, bottom), size = Size(size.width, size.height - bottom))
                drawRect(mask, topLeft = Offset(0f, top), size = Size(left, frameH))
                drawRect(mask, topLeft = Offset(right, top), size = Size(size.width - right, frameH))

                // Subtle frame border
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.25f),
                    topLeft = Offset(left, top),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 2f)
                )

                // Luminous Aurora Corner Brackets
                val cornerLen = 44f
                val bracketBrush = Brush.linearGradient(
                    listOf(Color(0xFFFFB02E), Color(0xFF46E0A0), Color(0xFF6FB3D2))
                )
                val stroke = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                // Top-Left
                drawPath(Path().apply { moveTo(left, top + cornerLen); lineTo(left, top); lineTo(left + cornerLen, top) }, bracketBrush, style = stroke)
                // Top-Right
                drawPath(Path().apply { moveTo(right - cornerLen, top); lineTo(right, top); lineTo(right, top + cornerLen) }, bracketBrush, style = stroke)
                // Bottom-Left
                drawPath(Path().apply { moveTo(left, bottom - cornerLen); lineTo(left, bottom); lineTo(left + cornerLen, bottom) }, bracketBrush, style = stroke)
                // Bottom-Right
                drawPath(Path().apply { moveTo(right - cornerLen, bottom); lineTo(right, bottom); lineTo(right, bottom - cornerLen) }, bracketBrush, style = stroke)

                // Animated Glowing Laser Sweep Line
                val laserY = top + frameH * laserPos
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF34D399).copy(alpha = 0.32f), Color.Transparent),
                        startY = laserY - 26f,
                        endY = laserY + 26f
                    ),
                    topLeft = Offset(left + 12f, laserY - 26f),
                    size = Size(frameW - 24f, 52f)
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xFF2AD39B), Color(0xFFF0B44A), Color.Transparent)
                    ),
                    start = Offset(left + 14f, laserY),
                    end = Offset(right - 14f, laserY),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CredCircleBadge(
                    icon = Icons.Default.QrCodeScanner,
                    tint = Color(0xFF2AD39B),
                    containerColor = Color(0xFF142928),
                    size = 72.dp
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Camera Permission Needed",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Allow Camera access to scan EAN/UPC product barcodes automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF9FB0C4)
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF058C65), contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Allow Camera", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Top Floating Glass HUD Bar (Back • Title • Torch Toggle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 42.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                color = Color(0xCC131A2E),
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.minimumInteractiveComponentSize().size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }

            Surface(
                color = Color(0xCC131A2E),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
            ) {
                Text(
                    text = title.uppercase(),
                    style = CredOverlineStyle,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Surface(
                onClick = { torchEnabled = !torchEnabled },
                color = if (torchEnabled) Color(0xFFF59E0B) else Color(0xCC131A2E),
                shape = CircleShape,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier.minimumInteractiveComponentSize().size(44.dp).testTag("scanner_torch_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Toggle Flashlight",
                        tint = if (torchEnabled) Color.Black else Color.White
                    )
                }
            }
        }

        // Bottom Floating Control Dock (Status + Manual Entry Sheet)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color(0xCC131A2E),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Align EAN / UPC / QR barcode inside glowing frame",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA7F3D0),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }

            if (showManualInput) {
                Surface(
                    color = Color(0xF0131A2E),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Manual Barcode Entry",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            IconButton(
                                onClick = { showManualInput = false },
                                modifier = Modifier.minimumInteractiveComponentSize().size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                            }
                        }
                        OutlinedTextField(
                            value = manualBarcode,
                            onValueChange = { manualBarcode = it },
                            placeholder = { Text("Type or paste barcode number", color = Color(0xFF94A3B8)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFA78BFA),
                                unfocusedBorderColor = Color(0xFF334155)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                if (manualBarcode.isNotBlank()) {
                                    onBarcodeDetected(manualBarcode.trim())
                                }
                            },
                            enabled = manualBarcode.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Apply Barcode", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                Surface(
                    onClick = { showManualInput = true },
                    color = Color(0xE01B2440),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier.testTag("scanner_manual_entry_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Keyboard, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Enter Barcode Manually",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// Shimmer Skeleton Loading System (Smooth Animated Placeholders)
// =====================================================================

@Composable
fun rememberShimmerBrush(): Brush {
    val palette = LocalIbmsPalette.current
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    return Brush.linearGradient(
        colors = listOf(
            palette.cardMuted,
            palette.card,
            palette.border.copy(alpha = 0.7f),
            palette.cardMuted
        ),
        start = Offset(progress - 320f, 0f),
        end = Offset(progress, 260f)
    )
}

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(10.dp),
    brush: Brush = rememberShimmerBrush()
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun DashboardSkeletonView(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Executive KPI Hero Skeleton
        CredObsidianCard(elevation = 10.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        SkeletonBox(
                            modifier = Modifier.weight(1f).height(34.dp),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonBox(modifier = Modifier.width(100.dp).height(14.dp), brush = shimmer)
                        SkeletonBox(modifier = Modifier.width(170.dp).height(34.dp), brush = shimmer)
                    }
                    SkeletonBox(modifier = Modifier.width(116.dp).height(58.dp), shape = RoundedCornerShape(14.dp), brush = shimmer)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBox(modifier = Modifier.weight(1f).height(64.dp), shape = RoundedCornerShape(12.dp), brush = shimmer)
                    SkeletonBox(modifier = Modifier.weight(1f).height(64.dp), shape = RoundedCornerShape(12.dp), brush = shimmer)
                }
            }
        }

        // Quick Action Metric Skeletons
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CredElevatedCard(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBox(Modifier.width(90.dp).height(12.dp), brush = shimmer)
                    SkeletonBox(Modifier.width(120.dp).height(24.dp), brush = shimmer)
                    SkeletonBox(Modifier.fillMaxWidth(0.8f).height(12.dp), brush = shimmer)
                }
            }
            CredElevatedCard(modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBox(Modifier.width(90.dp).height(12.dp), brush = shimmer)
                    SkeletonBox(Modifier.width(120.dp).height(24.dp), brush = shimmer)
                    SkeletonBox(Modifier.fillMaxWidth(0.8f).height(12.dp), brush = shimmer)
                }
            }
        }

        // Chart Deck Skeleton
        CredElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) {
                        SkeletonBox(Modifier.weight(1f).height(32.dp), shape = RoundedCornerShape(8.dp), brush = shimmer)
                    }
                }
                SkeletonBox(Modifier.fillMaxWidth().height(190.dp), shape = RoundedCornerShape(12.dp), brush = shimmer)
            }
        }
    }
}

@Composable
fun ListSkeletonView(
    rows: Int = 5,
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(rows) {
            CredElevatedCard(elevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkeletonBox(Modifier.size(40.dp), shape = RoundedCornerShape(20.dp), brush = shimmer)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        SkeletonBox(Modifier.fillMaxWidth(0.65f).height(16.dp), brush = shimmer)
                        SkeletonBox(Modifier.fillMaxWidth(0.42f).height(12.dp), brush = shimmer)
                    }
                    SkeletonBox(Modifier.width(68.dp).height(22.dp), brush = shimmer)
                }
            }
        }
    }
}
