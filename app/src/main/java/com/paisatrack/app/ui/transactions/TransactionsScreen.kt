package com.paisatrack.app.ui.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paisatrack.app.core.i18n.RomanUrduHelper
import com.paisatrack.app.domain.model.TransactionItem
import com.paisatrack.app.domain.model.TransactionType
import com.paisatrack.app.ui.MainUiState
import com.paisatrack.app.ui.dashboard.SwipeableTransactionRow

@Composable
fun TransactionsScreen(
    state: MainUiState,
    onEditTransaction: (TransactionItem) -> Unit,
    onDeleteTransaction: (TransactionItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    var selectedWalletId by remember { mutableStateOf<Long?>(null) }
    val romanUrdu = state.preferences.romanUrduEnabled

    val filtered = remember(state.allTransactions, query, selectedType, selectedWalletId) {
        state.allTransactions.filter { tx ->
            val matchesType = selectedType == null || tx.type == selectedType
            val matchesWallet = selectedWalletId == null || tx.walletId == selectedWalletId || tx.toWalletId == selectedWalletId
            val matchesQuery = query.isBlank() ||
                RomanUrduHelper.matchesQuery(tx.categoryName, query) ||
                tx.note.contains(query, ignoreCase = true) ||
                tx.walletName.contains(query, ignoreCase = true)
            matchesType && matchesWallet && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("All Transactions", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search kiraya, bijli, petrol, chai, note...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("All") }
                )
            }
            items(TransactionType.entries) { type ->
                FilterChip(
                    selected = selectedType == type,
                    onClick = { selectedType = if (selectedType == type) null else type },
                    label = { Text(type.label) }
                )
            }
        }

        if (state.wallets.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    AssistChip(
                        onClick = { selectedWalletId = null },
                        label = { Text(if (selectedWalletId == null) "All Wallets" else "Clear Wallet") }
                    )
                }
                items(state.wallets, key = { it.id }) { wallet ->
                    FilterChip(
                        selected = selectedWalletId == wallet.id,
                        onClick = { selectedWalletId = if (selectedWalletId == wallet.id) null else wallet.id },
                        label = { Text(wallet.name) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 84.dp)
        ) {
            items(filtered, key = { it.id }) { tx ->
                val displayTx = if (romanUrdu) {
                    tx.copy(categoryName = RomanUrduHelper.displayName(tx.categoryName, true))
                } else tx
                SwipeableTransactionRow(
                    item = displayTx,
                    currencyCode = state.preferences.currencyCode,
                    onClick = { onEditTransaction(tx) },
                    onDelete = { onDeleteTransaction(tx) }
                )
            }
        }
    }
}
