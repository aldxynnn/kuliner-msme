package com.kuliner.msme.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kuliner.msme.admin.ui.components.AromaFilterPill
import com.kuliner.msme.admin.ui.theme.Nasi100
import com.kuliner.msme.admin.ui.theme.Nasi200
import com.kuliner.msme.admin.ui.theme.PlateWhite

enum class ManageTab(val label: String) {
    MENU("Menu"),
    CATEGORIES("Kategori"),
    TABLES("Meja & QR"),
    EXPENSES("Biaya"),
    REPORTS("Laporan Kas")
}

/**
 * Unified Bright Owner Back-Office Hub — lets staff switch smoothly between
 * Menu, Categories, Tables & QR, Expenses, and Cash Reports in one cohesive workspace.
 */
@Composable
fun ManageHubScreen(
    initialTab: ManageTab = ManageTab.MENU
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Nasi100)
    ) {
        Surface(
            color = PlateWhite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ManageTab.entries) { tab ->
                        AromaFilterPill(
                            label = tab.label,
                            selected = activeTab == tab,
                            onClick = { activeTab = tab }
                        )
                    }
                }
                HorizontalDivider(color = Nasi200, thickness = 1.dp)
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                ManageTab.MENU -> ProductsScreen()
                ManageTab.CATEGORIES -> CategoriesScreen()
                ManageTab.TABLES -> TablesScreen()
                ManageTab.EXPENSES -> ExpensesScreen()
                ManageTab.REPORTS -> ReportsScreen()
            }
        }
    }
}
