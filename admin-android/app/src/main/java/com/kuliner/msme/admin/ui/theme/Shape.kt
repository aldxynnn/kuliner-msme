package com.kuliner.msme.admin.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object AromaShapes {
    val Ticket = RoundedCornerShape(10.dp)
    val Panel = RoundedCornerShape(16.dp)
    val SheetTop = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val Pill = RoundedCornerShape(50)
    val Plate = CircleShape
}

object AromaDimens {
    val SpaceXs = 4.dp
    val SpaceSm = 8.dp
    val SpaceMd = 12.dp
    val SpaceLg = 16.dp
    val SpaceXl = 24.dp

    val TouchMin = 48.dp
    val PrimaryCtaHeight = 52.dp
    val PosRowHeight = 64.dp
    val TabletBreakpoint = 640.dp
}
