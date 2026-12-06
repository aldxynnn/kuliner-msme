package com.kuliner.msme.admin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kuliner.msme.admin.ui.theme.*

/** Badge angka kecil di pojok ikon notifikasi / navigasi. */
@Composable
fun CountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Sambal600,
    textColor: Color = PlateWhite,
    borderColor: Color? = PlateWhite
) {
    if (count <= 0) return
    val label = if (count > 99) "99+" else count.toString()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = borderColor?.let { BorderStroke(1.5.dp, it) }
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = AromaType.qty,
                color = textColor,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
    }
}

/** Tombol lonceng terang dengan badge jumlah notifikasi belum dibaca. */
@Composable
fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PlateWhite,
    iconTint: Color = Arang900,
    borderColor: Color = Nasi200,
    badgeBorderColor: Color = PlateWhite,
    icon: ImageVector = Icons.Outlined.Notifications
) {
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = containerColor,
            shadowElevation = 0.dp,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Notifikasi",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        CountBadge(
            count = unreadCount,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 3.dp, y = (-3).dp),
            backgroundColor = Sambal600,
            textColor = PlateWhite,
            borderColor = badgeBorderColor
        )
    }
}
