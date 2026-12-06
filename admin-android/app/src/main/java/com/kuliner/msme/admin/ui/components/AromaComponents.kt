package com.kuliner.msme.admin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kuliner.msme.admin.R
import com.kuliner.msme.admin.ui.theme.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun formatRupiah(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

fun formatTableDisplay(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val trimmed = raw.trim()
    return if (trimmed.lowercase(Locale.ROOT).startsWith("meja")) {
        trimmed.replaceFirstChar { it.uppercase() }
    } else {
        "Meja $trimmed"
    }
}

fun computeElapsedMinutes(isoDate: String?): Long? {
    if (isoDate.isNullOrBlank()) return null
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX"
    )
    for (p in patterns) {
        try {
            val sdf = SimpleDateFormat(p, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(isoDate)
            if (parsed != null) {
                val diffMs = System.currentTimeMillis() - parsed.time
                return (diffMs / 60_000L).coerceAtLeast(0L)
            }
        } catch (_: Exception) {
        }
    }
    return null
}

/** Compute sensible Indonesian cash quick-nominals above a given bill total. */
fun buildSmartCashNominals(total: Int): List<Pair<String, Int>> {
    val options = mutableListOf("Uang pas" to total)
    val candidates = listOf(20_000, 50_000, 100_000, 150_000, 200_000)
    for (amt in candidates) {
        if (amt > total && options.size < 4) {
            val label = "${amt / 1000}rb"
            options.add(label to amt)
        }
    }
    return options
}

data class StatusVisual(
    val label: String,
    val bg: Color,
    val text: Color,
    val border: Color,
    val spine: Color = text
)

fun orderStatusVisual(orderStatus: String): StatusVisual = when (orderStatus) {
    "MENUNGGU_PEMBAYARAN" -> StatusVisual(
        label = "Belum bayar",
        bg = Kremes100,
        text = Kremes700,
        border = Kremes200,
        spine = Kremes400
    )
    "MENUNGGU_DIPROSES" -> StatusVisual(
        label = "Antre",
        bg = Blirik100,
        text = Blirik600,
        border = Blirik200,
        spine = Blirik600
    )
    "DIPROSES" -> StatusVisual(
        label = "Digoreng",
        bg = Sambal50,
        text = Sambal700,
        border = Sambal200,
        spine = Sambal600
    )
    "SIAP_DISAJIKAN" -> StatusVisual(
        label = "Siap saji",
        bg = Daun100,
        text = Daun700,
        border = Daun200,
        spine = Daun600
    )
    "SELESAI" -> StatusVisual(
        label = "Selesai",
        bg = Nasi100,
        text = Arang700,
        border = Nasi200,
        spine = Arang400
    )
    "DIBATALKAN" -> StatusVisual(
        label = "Batal",
        bg = Cabai100,
        text = Cabai800,
        border = Cabai200,
        spine = Cabai800
    )
    else -> StatusVisual(
        label = orderStatus,
        bg = Nasi100,
        text = Arang700,
        border = Nasi200,
        spine = Arang400
    )
}

fun paymentStatusVisual(paymentStatus: String): StatusVisual = when (paymentStatus) {
    "PAID" -> StatusVisual(
        label = "Lunas",
        bg = Daun100,
        text = Daun700,
        border = Daun200,
        spine = Daun600
    )
    "CANCELLED" -> StatusVisual(
        label = "Batal",
        bg = Cabai100,
        text = Cabai800,
        border = Cabai200,
        spine = Cabai800
    )
    else -> StatusVisual(
        label = "Belum bayar",
        bg = Kremes100,
        text = Kremes700,
        border = Kremes200,
        spine = Kremes400
    )
}

enum class BrandVariant { DARK, LIGHT, MONO }

@Composable
fun AromaBrandMark(
    variant: BrandVariant = BrandVariant.LIGHT,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val resId = when (variant) {
        BrandVariant.DARK -> R.drawable.ic_aroma_mark_dark
        BrandVariant.LIGHT -> R.drawable.ic_aroma_mark_light
        BrandVariant.MONO -> R.drawable.ic_aroma_mark_mono
    }
    Image(
        painter = painterResource(id = resId),
        contentDescription = "Logo Aroma Ayam Goreng Lengkuas",
        modifier = modifier.size(size)
    )
}

@Composable
fun AromaBrandLockup(
    variant: BrandVariant = BrandVariant.LIGHT,
    markSize: Dp = 34.dp,
    showSubtitle: Boolean = true,
    subtitle: String = "AYAM GORENG LENGKUAS",
    modifier: Modifier = Modifier
) {
    val titleColor = if (variant == BrandVariant.DARK) PlateWhite else Arang900
    val subColor = if (variant == BrandVariant.DARK) Kremes400 else Arang500
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AromaBrandMark(variant = variant, size = markSize)
        Column {
            Text(
                text = "Aroma",
                style = AromaBrandSerifStyle,
                fontSize = (markSize.value * 0.68f).sp,
                lineHeight = (markSize.value * 0.74f).sp,
                color = titleColor
            )
            if (showSubtitle) {
                Text(
                    text = subtitle.uppercase(),
                    fontFamily = PlusJakartaFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Circular TAMPAH Plate image component for dishes across POS, Menu, and Orders.
 */
@Composable
fun PlateImage(
    imageUrl: String?,
    contentDescription: String,
    size: Dp = 64.dp,
    available: Boolean = true,
    modifier: Modifier = Modifier
) {
    val grayscale = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PlateWhite)
            .border(2.dp, PlateWhite, CircleShape)
            .border(1.dp, Nasi200, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                colorFilter = if (available) null else grayscale,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Nasi50),
                        contentAlignment = Alignment.Center
                    ) {
                        AromaBrandMark(variant = BrandVariant.LIGHT, size = size * 0.44f)
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Nasi50),
                        contentAlignment = Alignment.Center
                    ) {
                        AromaBrandMark(variant = BrandVariant.LIGHT, size = size * 0.46f)
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Nasi50),
                contentAlignment = Alignment.Center
            ) {
                AromaBrandMark(variant = BrandVariant.LIGHT, size = size * 0.46f)
            }
        }
    }
}

/** Live elapsed age pill for kitchen orders: subtle neutral <10m, Kremes 10..19m, Cabai >=20m. */
@Composable
fun OrderAgeBadge(
    createdAt: String?,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(createdAt, isActive) {
        if (!isActive) return@LaunchedEffect
        while (true) {
            delay(30_000L)
            tick++
        }
    }
    val mins = remember(createdAt, tick) { computeElapsedMinutes(createdAt) } ?: return
    val (bg, fg, border) = when {
        !isActive -> Triple(Nasi100, Arang500, Nasi200)
        mins >= 20L -> Triple(Cabai100, Cabai800, Cabai200)
        mins >= 10L -> Triple(Kremes100, Kremes700, Kremes200)
        else -> Triple(Nasi50, Arang700, Nasi200)
    }
    val label = when {
        mins < 1L -> "Baru"
        mins < 60L -> "${mins}m"
        mins < 24L * 60L -> "${mins / 60}j ${mins % 60}m"
        else -> {
            val days = mins / (24L * 60L)
            val remHours = (mins % (24L * 60L)) / 60L
            if (remHours > 0L) "${days}h ${remHours}j" else "${days}h"
        }
    }

    Surface(
        modifier = modifier,
        shape = AromaShapes.Pill,
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                fontFamily = IbmPlexMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1
            )
        }
    }
}

/** Clean airy white ticket card with subtle 3dp status edge indicator (never heavy color blocks). */
@Composable
fun AromaTicketCard(
    modifier: Modifier = Modifier,
    spineColor: Color? = null,
    onClick: (() -> Unit)? = null,
    containerColor: Color = PlateWhite,
    borderColor: Color = Nasi200,
    content: @Composable ColumnScope.() -> Unit
) {
    AromaCard(
        modifier = modifier,
        onClick = onClick,
        containerColor = containerColor,
        borderColor = borderColor,
        cornerRadius = 14.dp
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            if (spineColor != null) {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .fillMaxHeight()
                        .background(spineColor)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                content = content
            )
        }
    }
}

@Composable
fun AromaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = PlateWhite,
    borderColor: Color = Nasi200,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = 0.dp,
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = 0.dp,
            content = content
        )
    }
}

@Composable
fun AromaStatusBadge(
    visual: StatusVisual,
    modifier: Modifier = Modifier,
    showDot: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = AromaShapes.Pill,
        color = visual.bg,
        border = BorderStroke(1.dp, visual.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(visual.spine, CircleShape)
                )
            }
            Text(
                text = visual.label,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = visual.text,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AromaTag(
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Nasi50,
    textColor: Color = Arang700,
    borderColor: Color? = Nasi200
) {
    Surface(
        modifier = modifier,
        shape = AromaShapes.Pill,
        color = backgroundColor,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

/** Color-disciplined filter pill: single Sambal accent when selected, crisp paper when idle. */
@Composable
fun AromaFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 38.dp),
        shape = AromaShapes.Pill,
        color = if (selected) Sambal600 else PlateWhite,
        border = BorderStroke(1.dp, if (selected) Sambal600 else Nasi200)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                fontFamily = PlusJakartaFontFamily,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) PlateWhite else Arang700,
                maxLines = 1
            )
            if (count != null && count > 0) {
                Text(
                    text = count.toString(),
                    style = AromaType.qty,
                    fontSize = 11.sp,
                    color = if (selected) PlateWhite.copy(alpha = 0.9f) else Sambal600
                )
            }
        }
    }
}

/** Airy light segmented control with white elevated pill knob (zero heavy dark bar). */
@Composable
fun AromaSegmentedControl(
    options: List<Pair<String, ImageVector?>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = AromaShapes.Pill,
        color = Nasi200.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, Nasi200)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, (label, icon) ->
                val isSelected = selectedIndex == index
                Surface(
                    onClick = { onSelect(index) },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp),
                    shape = AromaShapes.Pill,
                    color = if (isSelected) PlateWhite else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, Nasi200) else null,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Sambal600 else Arang500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = label,
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isSelected) Arang900 else Arang500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AromaDashedDivider(
    modifier: Modifier = Modifier,
    color: Color = Nasi200
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
    ) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
fun PerforatedDivider(
    modifier: Modifier = Modifier,
    notchColor: Color = Nasi100,
    lineColor: Color = Nasi300
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .offset(x = (-5).dp)
                .clip(CircleShape)
                .background(notchColor)
        )
        AromaDashedDivider(
            modifier = Modifier.weight(1f),
            color = lineColor
        )
        Box(
            modifier = Modifier
                .size(10.dp)
                .offset(x = 5.dp)
                .clip(CircleShape)
                .background(notchColor)
        )
    }
}

@Composable
fun AromaSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    overline: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!overline.isNullOrBlank()) {
                Text(
                    text = overline.uppercase(),
                    style = AromaType.overline,
                    color = Arang500
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Arang900
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Arang500
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun AromaLoadingState(
    message: String = "Menyiapkan data dapur...",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                color = Sambal600,
                trackColor = Nasi200,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = Arang500
            )
        }
    }
}

@Composable
fun AromaEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconBackground: Color = PlateWhite,
    iconTint: Color = Arang700
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = iconBackground,
                border = BorderStroke(1.dp, Nasi200)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Arang900,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Arang500,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AromaFeedbackBanner(
    message: String,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = if (isError) Cabai100 else Daun100
    val border = if (isError) Cabai200 else Daun200
    val contentColor = if (isError) Cabai800 else Daun700
    val icon = if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AromaShapes.Ticket,
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun aromaTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PlateWhite,
    unfocusedContainerColor = PlateWhite,
    focusedBorderColor = Sambal600,
    unfocusedBorderColor = Nasi200,
    focusedLabelColor = Sambal600,
    unfocusedLabelColor = Arang500,
    focusedTextColor = Arang900,
    unfocusedTextColor = Arang900,
    cursorColor = Sambal600,
    focusedLeadingIconColor = Sambal600,
    unfocusedLeadingIconColor = Arang500
)
