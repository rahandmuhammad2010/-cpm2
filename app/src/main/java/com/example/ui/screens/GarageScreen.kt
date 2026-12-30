package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CarListingEntity
import com.example.data.CarOfferEntity
import com.example.data.DriverProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GalleryPostCard
import com.example.ui.components.NumericHudText
import com.example.ui.components.formatRelativeTimeKu
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RacingCrimson

@Composable
fun GarageScreen(
  profile: DriverProfile,
  allListings: List<CarListingEntity>,
  offers: List<CarOfferEntity>,
  commentCounts: Map<Long, Int>,
  onUpdateProfile: (String, String, String, String) -> Unit,
  onOpenDetail: (CarListingEntity) -> Unit,
  onToggleLike: (CarListingEntity) -> Unit,
  onToggleBookmark: (CarListingEntity) -> Unit,
  onDeleteOffer: (Long) -> Unit,
  onAddCar: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val myPosts = remember(allListings) { allListings.filter { it.isOwnedByUser } }
  val savedPosts = remember(allListings) { allListings.filter { it.isBookmarked } }
  var selectedTab by remember { mutableIntStateOf(0) }
  var showEditDialog by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 12.dp,
          bottom = contentPadding.calculateBottomPadding() + 92.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
    ) {
      // Profile Card
      item(key = "profile") {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(2.dp, RacingCrimson),
                modifier = Modifier.size(58.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = profile.displayName.take(1).ifEmpty { "C" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                  )
                }
              }
              Spacer(Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = profile.displayName,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                NumericHudText(
                  text = "ID: ${profile.gameId}",
                  color = GoldCoin,
                  fontSizeSp = 13,
                )
              }
              IconButton(
                onClick = { showEditDialog = true },
                modifier = Modifier.testTag("edit_profile_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = stringResource(R.string.cd_edit_profile),
                  tint = NitroCyan,
                )
              }
            }

            // Phone & TikTok display on profile
            Spacer(Modifier.height(12.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    tint = MintSuccess,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                      text = profile.phoneNumber.ifBlank { "ڕەقەم دابنێ" },
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (profile.phoneNumber.isNotBlank()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                    )
                  }
                }
              }
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AlternateEmail,
                    contentDescription = null,
                    tint = NitroCyan,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                      text =
                        if (profile.tiktokHandle.isNotBlank()) "@${profile.tiktokHandle}"
                        else "تیکتۆک دابنێ",
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (profile.tiktokHandle.isNotBlank()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            Spacer(Modifier.height(14.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              StatTile("پۆستەکانم", "${myPosts.size}", RacingCrimson, Modifier.weight(1f))
              StatTile("پاشەکەوت", "${savedPosts.size}", GoldCoin, Modifier.weight(1f))
              StatTile("داواکاری", "${offers.size}", NitroCyan, Modifier.weight(1f))
            }

            Spacer(Modifier.height(14.dp))
            Button(
              onClick = onAddCar,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = RacingCrimson),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("garage_add_car_btn"),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
              Spacer(Modifier.width(6.dp))
              Text(
                text = "زیادکردنی سەیارەی نوێ",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
            }
          }
        }
      }

      // Local Storage Info Strip
      item(key = "local_notice") {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = NitroCyan,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.local_mode_notice),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Inner Tabs
      item(key = "tabs") {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          listOf("پۆستەکانم", "پاشەکەوتکراو", "داواکارییەکان").forEachIndexed { idx, label ->
            val selected = selectedTab == idx
            FilterChip(
              selected = selected,
              onClick = { selectedTab = idx },
              label = { Text(label) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = RacingCrimson,
                  selectedLabelColor = Color.White,
                  containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
              modifier = Modifier.weight(1f).height(48.dp).testTag("garage_tab_$idx"),
            )
          }
        }
      }

      when (selectedTab) {
        0 -> {
          if (myPosts.isEmpty()) {
            item(key = "empty_mine") {
              EmptyStateCard(
                icon = Icons.Rounded.DirectionsCar,
                title = "هێشتا هیچ سەیارەیەکت دانەناوە",
                subtitle = "کلیک لە «زیادکردنی سەیارەی نوێ» بکە تاوەکو وێنە، ڕەقەم و تیکتۆکی خۆت دابنێیت.",
              )
            }
          } else {
            items(items = myPosts, key = { "mine_${it.id}" }) { listing ->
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
        1 -> {
          if (savedPosts.isEmpty()) {
            item(key = "empty_saved") {
              EmptyStateCard(
                icon = Icons.Rounded.Bookmark,
                title = "هیچ ئۆتۆمبێلێک پاشەکەوت نەکراوە",
                subtitle = "ئەو سەیارانەی بەدڵتن پاشەکەوت بکە تاوەکو لێرە بیانبینیتەوە.",
              )
            }
          } else {
            items(items = savedPosts, key = { "saved_${it.id}" }) { listing ->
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
        else -> {
          if (offers.isEmpty()) {
            item(key = "empty_offers") {
              EmptyStateCard(
                icon = Icons.Rounded.LocalOffer,
                title = "هیچ داواکارییەکت نەناردووە",
                subtitle = "لە بەشی بازاڕ داواکاری کڕین یان گۆڕینەوە بنێرە.",
              )
            }
          } else {
            items(items = offers, key = { "offer_${it.id}" }) { offer ->
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(14.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = offer.carTitle,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    NumericHudText(
                      text = offer.formattedOffer,
                      color = GoldCoin,
                      fontSizeSp = 14,
                    )
                    if (offer.buyerPhone.isNotBlank() || offer.buyerTiktok.isNotBlank()) {
                      Spacer(Modifier.height(4.dp))
                      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                          text =
                            listOfNotNull(
                              offer.buyerPhone.takeIf { it.isNotBlank() }?.let { "📞 $it" },
                              offer.buyerTiktok.takeIf { it.isNotBlank() }?.let { "TikTok: @$it" },
                            )
                              .joinToString("  •  "),
                          style = MaterialTheme.typography.labelSmall,
                          color = NitroCyan,
                        )
                      }
                    }
                    if (offer.note.isNotBlank()) {
                      Spacer(Modifier.height(4.dp))
                      Text(
                        text = offer.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                      text = formatRelativeTimeKu(offer.createdAt),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  IconButton(onClick = { onDeleteOffer(offer.id) }) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = stringResource(R.string.cd_delete),
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showEditDialog) {
    var name by remember { mutableStateOf(profile.displayName) }
    var gameId by remember { mutableStateOf(profile.gameId) }
    var phone by remember { mutableStateOf(profile.phoneNumber) }
    var tiktok by remember { mutableStateOf(profile.tiktokHandle) }
    AlertDialog(
      onDismissRequest = { showEditDialog = false },
      title = { Text("دەستکاریکردنی پرۆفایل") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("ناوی یاریزان") },
            singleLine = true,
          )
          OutlinedTextField(
            value = gameId,
            onValueChange = { gameId = it.uppercase() },
            label = { Text("ناسنامەی CPM2 (ID)") },
            singleLine = true,
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' } },
            label = { Text("ژمارەی تەلەفۆن") },
            placeholder = { Text("0750 123 4567") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
          )
          OutlinedTextField(
            value = tiktok,
            onValueChange = { tiktok = it },
            label = { Text("تیکتۆک (TikTok)") },
            placeholder = { Text("@username") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateProfile(name, gameId, phone, tiktok)
            showEditDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = RacingCrimson),
        ) {
          Text("پاشەکەوتکردن", color = Color.White)
        }
      },
      dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("داخستن") } },
    )
  }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 10.dp),
    ) {
      NumericHudText(text = value, color = color, fontSizeSp = 18)
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
