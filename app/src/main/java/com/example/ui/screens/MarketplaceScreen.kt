package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CarListingEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MarketCarCard
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RacingCrimson
import com.example.ui.viewmodel.MarketFilter
import com.example.ui.viewmodel.MarketSort

@Composable
fun MarketplaceScreen(
  listings: List<CarListingEntity>,
  selectedFilter: MarketFilter,
  selectedSort: MarketSort,
  searchQuery: String,
  onSelectFilter: (MarketFilter) -> Unit,
  onSelectSort: (MarketSort) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onOpenDetail: (CarListingEntity) -> Unit,
  onQuickOffer: (CarListingEntity) -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val columns =
      when {
        maxWidth >= 840.dp -> 3
        maxWidth >= 560.dp -> 2
        else -> 1
      }

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 12.dp,
          bottom = contentPadding.calculateBottomPadding() + 92.dp,
        ),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 1040.dp),
    ) {
      item(key = "market_header", span = { GridItemSpan(maxLineSpan) }) {
        Column {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column {
              Text(
                text = "بازاڕی کڕین و فرۆشتن",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = "ئۆتۆمبێلی CPM2 بدۆزەرەوە، بکڕە یان بیگۆڕەوە",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(
                text = "${listings.size} ئۆتۆمبێل",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = GoldCoin,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
          }

          Spacer(Modifier.height(14.dp))

          // Search Bar
          OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
              Text(
                text = "گەڕان بەدوای مۆدێل، براند یان ID...",
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_clear),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                focusedBorderColor = RacingCrimson,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("market_search_input"),
          )

          Spacer(Modifier.height(12.dp))

          // Listing Type Filter Tabs
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            items(MarketFilter.entries) { filter ->
              val selected = filter == selectedFilter
              FilterChip(
                selected = selected,
                onClick = { onSelectFilter(filter) },
                label = {
                  Text(
                    text = filter.labelKu,
                    style =
                      MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                      ),
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = RacingCrimson,
                    selectedLabelColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                    selectedBorderColor = RacingCrimson,
                  ),
                modifier = Modifier.height(48.dp).testTag("market_filter_${filter.name}"),
              )
            }
          }

          Spacer(Modifier.height(8.dp))

          // Sort chips row
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Sort,
              contentDescription = null,
              tint = NitroCyan,
            )
            Spacer(Modifier.width(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(MarketSort.entries) { sort ->
                val selected = sort == selectedSort
                FilterChip(
                  selected = selected,
                  onClick = { onSelectSort(sort) },
                  label = {
                    Text(
                      text = sort.labelKu,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                      selectedLabelColor = NitroCyan,
                      containerColor = Color.Transparent,
                      labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  border =
                    FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = selected,
                      borderColor = MaterialTheme.colorScheme.outlineVariant,
                      selectedBorderColor = NitroCyan,
                    ),
                  modifier = Modifier.height(48.dp).testTag("market_sort_${sort.name}"),
                )
              }
            }
          }
        }
      }

      if (listings.isEmpty()) {
        item(key = "empty_market", span = { GridItemSpan(maxLineSpan) }) {
          EmptyStateCard(
            icon = Icons.Rounded.DirectionsCar,
            title = "هیچ ئۆتۆمبێلێک نەدۆزرایەوە",
            subtitle = "تکایە وشەی گەڕان یان جۆری فلتەرەکە بگۆڕە.",
          )
        }
      } else {
        items(items = listings, key = { it.id }) { item ->
          MarketCarCard(
            listing = item,
            onClick = { onOpenDetail(item) },
            onActionClick = { onQuickOffer(item) },
          )
        }
      }
    }
  }
}
