package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CarListingEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GalleryPostCard
import com.example.ui.components.HeroCarBanner
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.RacingCrimson
import com.example.ui.viewmodel.GalleryFilter

@Composable
fun GalleryScreen(
  listings: List<CarListingEntity>,
  commentCounts: Map<Long, Int>,
  selectedFilter: GalleryFilter,
  onSelectFilter: (GalleryFilter) -> Unit,
  onOpenDetail: (CarListingEntity) -> Unit,
  onToggleLike: (CarListingEntity) -> Unit,
  onToggleBookmark: (CarListingEntity) -> Unit,
  onQuickUpload: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val heroCar = listings.maxByOrNull { it.likesCount }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 12.dp,
          bottom = contentPadding.calculateBottomPadding() + 92.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
    ) {
      // Brand Header
      item(key = "header") {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(R.drawable.ic_cpm2_logo),
              contentDescription = "CPM2 Logo",
              modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "بازاڕی",
                  style = MaterialTheme.typography.headlineMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "CPM2",
                  fontFamily = ChakraPetchFontFamily,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.headlineMedium,
                  color = RacingCrimson,
                )
              }
              Text(
                text = "گەلەری ڕسم و کڕین و فرۆشتنی ئۆتۆمبێل",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            color = RacingCrimson,
            shape = CircleShape,
            onClick = onQuickUpload,
            modifier = Modifier.size(48.dp).testTag("gallery_quick_upload_btn"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.AddAPhoto,
                contentDescription = "دابنانی وێنەی ئۆتۆمبێل",
                tint = Color.White,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }

      // Spotlight Hero Card
      if (heroCar != null && selectedFilter == GalleryFilter.ALL) {
        item(key = "hero_${heroCar.id}") {
          HeroCarBanner(
            listing = heroCar,
            onClick = { onOpenDetail(heroCar) },
          )
        }
      }

      // Quick Upload Banner Strip
      item(key = "upload_banner") {
        Surface(
          onClick = onQuickUpload,
          shape = RoundedCornerShape(18.dp),
          color = Color.Transparent,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(
                Brush.horizontalGradient(
                  listOf(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                  )
                )
              )
              .testTag("gallery_upload_prompt_card"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          ) {
            Surface(
              color = RacingCrimson.copy(alpha = 0.22f),
              shape = CircleShape,
              modifier = Modifier.size(42.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.AddAPhoto,
                  contentDescription = null,
                  tint = RacingCrimson,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "وێنەی سەیارەکەت دابنێ!",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "بۆ پێشانگا یان فرۆشتن و گۆڕینەوە لە CPM2",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "بڵاوکردنەوە",
              style = MaterialTheme.typography.labelLarge,
              color = RacingCrimson,
            )
          }
        }
      }

      // Category Filter Chips
      item(key = "filters") {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(GalleryFilter.entries) { filter ->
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
              modifier = Modifier.height(48.dp).testTag("gallery_filter_${filter.name}"),
            )
          }
        }
      }

      // Posts
      if (listings.isEmpty()) {
        item(key = "empty") {
          EmptyStateCard(
            icon = Icons.Rounded.PhotoLibrary,
            title = "هیچ وێنەیەک نەدۆزرایەوە",
            subtitle = "فلتەرەکە بگۆڕە یان یەکەم وێنەی سەیارەی CPM2 دابنێ.",
          )
        }
      } else {
        items(items = listings, key = { it.id }) { listing ->
          GalleryPostCard(
            listing = listing,
            commentCount = commentCounts[listing.id] ?: 0,
            onClick = { onOpenDetail(listing) },
            onToggleLike = { onToggleLike(listing) },
            onToggleBookmark = { onToggleBookmark(listing) },
          )
        }
      }
    }
  }
}
