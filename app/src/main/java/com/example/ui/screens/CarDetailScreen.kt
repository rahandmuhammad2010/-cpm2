package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CarCommentEntity
import com.example.data.CarListingEntity
import com.example.data.CarOfferEntity
import com.example.data.CurrencyType
import com.example.data.DriverProfile
import com.example.data.ListingType
import com.example.ui.components.CarPhoto
import com.example.ui.components.ListingTypeBadge
import com.example.ui.components.NumericHudText
import com.example.ui.components.formatRelativeTimeKu
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessContainer
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.NitroCyanContainer
import com.example.ui.theme.RacingCrimson

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CarDetailScreen(
  listing: CarListingEntity,
  comments: List<CarCommentEntity>,
  offers: List<CarOfferEntity>,
  profile: DriverProfile,
  onBack: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleBookmark: () -> Unit,
  onToggleSold: () -> Unit,
  onDeleteListing: () -> Unit,
  onSubmitOffer: (String, String, String, String, String, CurrencyType, String, Boolean) -> Unit,
  onAddComment: (String) -> Unit,
  onNotify: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val context = LocalContext.current
  var commentInput by remember { mutableStateOf("") }
  var showOfferDialog by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }

  fun copyText(label: String, text: String, successMsg: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    onNotify(successMsg)
  }

  fun dialPhone(phone: String) {
    runCatching {
      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
      context.startActivity(intent)
    }.onFailure { copyText("phone", phone, "ژمارەی تەلەفۆن کۆپی کرا") }
  }

  fun openTiktok(handle: String) {
    val clean = handle.trim().removePrefix("@")
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.tiktok.com/@$clean"))
      context.startActivity(intent)
    }.onFailure { copyText("tiktok", "@$clean", "تیکتۆک کۆپی کرا: @$clean") }
  }

  fun shareListing() {
    val text = buildString {
      appendLine("🚗 ${listing.title} (CPM2)")
      appendLine("💰 نرخ: ${listing.formattedPrice}")
      if (listing.horsepower > 0) appendLine("⚡ هێز: ${listing.horsepower} HP • ${listing.drivetrain}")
      appendLine("🎮 CPM2 ID: ${listing.sellerGameId}")
      if (listing.phoneNumber.isNotBlank()) appendLine("📞 تەلەفۆن: ${listing.phoneNumber}")
      if (listing.cleanTiktok.isNotBlank()) appendLine("🎵 TikTok: @${listing.cleanTiktok}")
    }
    runCatching {
      val send =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, text)
        }
      context.startActivity(Intent.createChooser(send, "هاوبەشکردنی ئۆتۆمبێل"))
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          IconButton(onClick = onToggleLike) {
            Icon(
              imageVector =
                if (listing.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(R.string.cd_like),
              tint = if (listing.isLiked) RacingCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (listing.isOwnedByUser) {
            OutlinedButton(
              onClick = onToggleSold,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(50.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (listing.isSold) "دووبارە بڵاوی بکەرەوە" else "وەک فرۆشراو")
            }
            IconButton(onClick = { showDeleteConfirm = true }) {
              Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = stringResource(R.string.cd_delete),
                tint = MaterialTheme.colorScheme.error,
              )
            }
          } else if (listing.typeEnum != ListingType.SHOWCASE && !listing.isSold) {
            Button(
              onClick = { showOfferDialog = true },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor =
                    if (listing.typeEnum == ListingType.TRADE) NitroCyan else RacingCrimson,
                  contentColor =
                    if (listing.typeEnum == ListingType.TRADE) Color.Black else Color.White,
                ),
              modifier = Modifier.weight(1f).height(52.dp).testTag("detail_send_offer_btn"),
            ) {
              Icon(
                imageVector =
                  if (listing.typeEnum == ListingType.TRADE) Icons.Rounded.SwapHoriz
                  else Icons.Rounded.Phone,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text =
                  when (listing.typeEnum) {
                    ListingType.TRADE -> "پێشنیاری گۆڕینەوە"
                    ListingType.WANTED -> "پێشنیاری فرۆشتن"
                    else -> "ناردنی داواکاری کڕین"
                  },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
          } else {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = if (listing.isSold) "ئەم ئۆتۆمبێلە فرۆشراوە" else "تەنها بۆ پێشانگا و بینین",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    },
    modifier = modifier.fillMaxSize().imePadding(),
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        contentPadding =
          PaddingValues(
            top = 0.dp,
            bottom = innerPadding.calculateBottomPadding() + 24.dp,
          ),
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
      ) {
        // Full-bleed Hero Image + floating nav buttons
        item(key = "hero") {
          Box(modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)) {
            CarPhoto(
              imagePath = listing.imagePath,
              contentDescription = listing.title,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      0f to Color.Black.copy(alpha = 0.5f),
                      0.35f to Color.Transparent,
                      1f to MaterialTheme.colorScheme.background,
                    )
                  )
            )
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
              modifier =
                Modifier.fillMaxWidth()
                  .padding(top = innerPadding.calculateTopPadding() + 8.dp, start = 8.dp, end = 8.dp),
            ) {
              Surface(color = Color(0x990B0E14), shape = CircleShape) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = Color(0x990B0E14), shape = CircleShape) {
                  IconButton(onClick = ::shareListing) {
                    Icon(
                      imageVector = Icons.Rounded.Share,
                      contentDescription = stringResource(R.string.cd_share),
                      tint = Color.White,
                    )
                  }
                }
                Surface(color = Color(0x990B0E14), shape = CircleShape) {
                  IconButton(onClick = onToggleBookmark) {
                    Icon(
                      imageVector =
                        if (listing.isBookmarked) Icons.Rounded.Bookmark
                        else Icons.Outlined.BookmarkBorder,
                      contentDescription = stringResource(R.string.cd_bookmark),
                      tint = if (listing.isBookmarked) GoldCoin else Color.White,
                    )
                  }
                }
              }
            }
          }
        }

        // Main Details Body
        item(key = "info") {
          Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              ListingTypeBadge(type = listing.typeEnum, isSold = listing.isSold)
              NumericHudText(
                text = listing.formattedPrice,
                color =
                  if (listing.currencyEnum == CurrencyType.COINS) GoldCoin else MintSuccess,
                fontSizeSp = 20,
              )
            }

            Column {
              Text(
                text = listing.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "${listing.brand} • ${formatRelativeTimeKu(listing.createdAt)} • ${listing.likesCount} بەدڵبوون",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            // Telemetry Dashboard
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              TelemetryTile(
                label = "هێز",
                value = if (listing.horsepower > 0) "${listing.horsepower} HP" else "—",
                accent = GoldCoin,
                modifier = Modifier.weight(1f),
              )
              TelemetryTile(
                label = "تۆرک",
                value = if (listing.torqueNm > 0) "${listing.torqueNm} NM" else "—",
                accent = NitroCyan,
                modifier = Modifier.weight(1f),
              )
              TelemetryTile(
                label = "درایڤ",
                value = listing.drivetrainEnum.label,
                accent = RacingCrimson,
                modifier = Modifier.weight(1f),
              )
            }

            // Description
            Card(
              shape = RoundedCornerShape(18.dp),
              colors =
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                  text = "وردەکاری",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  text = listing.description,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (listing.tags.isNotEmpty()) {
                  Spacer(Modifier.height(12.dp))
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    listing.tags.forEach { tag ->
                      Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp),
                      ) {
                        Text(
                          text = "#$tag",
                          style = MaterialTheme.typography.labelMedium,
                          color = NitroCyan,
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            // Seller Contact Card (CPM2 ID + Phone + TikTok!)
            Card(
              shape = RoundedCornerShape(18.dp),
              colors =
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            ) {
              Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = listing.sellerName.take(1).ifEmpty { "C" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                      )
                    }
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = listing.sellerName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "خاوەنی ئۆتۆمبێل",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                // CPM2 Game ID row
                ContactActionRow(
                  icon = Icons.Rounded.Speed,
                  iconTint = GoldCoin,
                  label = "ناسنامەی یاری (CPM2 ID)",
                  value = listing.sellerGameId,
                  containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                  actionIcon = Icons.Rounded.ContentCopy,
                  onRowClick = {
                    copyText("cpm2_id", listing.sellerGameId, "ناسنامەی یاری (ID) کۆپی کرا")
                  },
                  onActionClick = {
                    copyText("cpm2_id", listing.sellerGameId, "ناسنامەی یاری (ID) کۆپی کرا")
                  },
                )

                // Phone Number row
                if (listing.phoneNumber.isNotBlank()) {
                  ContactActionRow(
                    icon = Icons.Rounded.Call,
                    iconTint = MintSuccess,
                    label = "ژمارەی تەلەفۆن",
                    value = listing.phoneNumber,
                    containerColor = MintSuccessContainer.copy(alpha = 0.45f),
                    actionIcon = Icons.Rounded.ContentCopy,
                    onRowClick = { dialPhone(listing.phoneNumber) },
                    onActionClick = {
                      copyText("phone", listing.phoneNumber, "ژمارەی تەلەفۆن کۆپی کرا")
                    },
                  )
                }

                // TikTok row
                if (listing.cleanTiktok.isNotBlank()) {
                  ContactActionRow(
                    icon = Icons.Rounded.AlternateEmail,
                    iconTint = NitroCyan,
                    label = "تیکتۆک (TikTok)",
                    value = "@${listing.cleanTiktok}",
                    containerColor = NitroCyanContainer.copy(alpha = 0.55f),
                    actionIcon = Icons.Rounded.OpenInNew,
                    onRowClick = { openTiktok(listing.cleanTiktok) },
                    onActionClick = { openTiktok(listing.cleanTiktok) },
                  )
                }
              }
            }

            // Received Offers preview (if any)
            if (offers.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "داواکارییەکان (${offers.size})",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                offers.forEach { offer ->
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                      Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Text(
                          text = "${offer.buyerName} • ${offer.buyerGameId}",
                          style = MaterialTheme.typography.labelLarge,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                        NumericHudText(
                          text = offer.formattedOffer,
                          color = GoldCoin,
                          fontSizeSp = 13,
                        )
                      }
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
                    }
                  }
                }
              }
            }

            // Comments Header & Input
            Text(
              text = "سەرنجەکان (${comments.size})",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              OutlinedTextField(
                value = commentInput,
                onValueChange = { commentInput = it },
                placeholder = { Text("سەرنجێک بنووسە...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                  ),
                modifier = Modifier.weight(1f).testTag("detail_comment_input"),
              )
              Surface(
                color = RacingCrimson,
                shape = RoundedCornerShape(14.dp),
                onClick = {
                  if (commentInput.isNotBlank()) {
                    onAddComment(commentInput)
                    commentInput = ""
                  }
                },
                modifier = Modifier.size(52.dp).testTag("detail_send_comment_btn"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.cd_send_comment),
                    tint = Color.White,
                  )
                }
              }
            }
          }
        }

        // Comments list
        items(items = comments, key = { it.id }) { comment ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = comment.authorName,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = formatRelativeTimeKu(comment.createdAt),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  if (showOfferDialog) {
    OfferDialog(
      listing = listing,
      profile = profile,
      onDismiss = { showOfferDialog = false },
      onConfirm = { name, gameId, phone, tiktok, amount, currency, note, isTrade ->
        onSubmitOffer(name, gameId, phone, tiktok, amount, currency, note, isTrade)
        showOfferDialog = false
      },
    )
  }

  if (showDeleteConfirm) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      title = { Text("سڕینەوەی پۆست") },
      text = { Text("دڵنیایت لە سڕینەوەی ئەم ئۆتۆمبێلە؟") },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDeleteListing()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("بەڵێ، بیسڕەوە", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }) { Text("پاشگەزبوونەوە") }
      },
    )
  }
}

@Composable
private fun TelemetryTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(4.dp))
      NumericHudText(text = value, color = accent, fontSizeSp = 15)
    }
  }
}

@Composable
private fun ContactActionRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: Color,
  label: String,
  value: String,
  containerColor: Color,
  actionIcon: androidx.compose.ui.graphics.vector.ImageVector,
  onRowClick: () -> Unit,
  onActionClick: () -> Unit,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(14.dp),
    modifier =
      Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onRowClick),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        NumericHudText(text = value, color = MaterialTheme.colorScheme.onSurface, fontSizeSp = 14)
      }
      IconButton(onClick = onActionClick) {
        Icon(
          imageVector = actionIcon,
          contentDescription = stringResource(R.string.cd_copy_id),
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun OfferDialog(
  listing: CarListingEntity,
  profile: DriverProfile,
  onDismiss: () -> Unit,
  onConfirm: (String, String, String, String, String, CurrencyType, String, Boolean) -> Unit,
) {
  var buyerName by remember { mutableStateOf(profile.displayName) }
  var buyerId by remember { mutableStateOf(profile.gameId) }
  var buyerPhone by remember { mutableStateOf(profile.phoneNumber) }
  var buyerTiktok by remember { mutableStateOf(profile.tiktokHandle) }
  var amount by remember { mutableStateOf(if (listing.priceAmount > 0) listing.priceAmount.toString() else "") }
  var currency by remember { mutableStateOf(listing.currencyEnum) }
  var note by remember { mutableStateOf("") }
  var isTrade by remember { mutableStateOf(listing.typeEnum == ListingType.TRADE) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isTrade) "پێشنیاری گۆڕینەوە" else "داواکاری کڕین",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = listing.title,
          style = MaterialTheme.typography.bodyMedium,
          color = NitroCyan,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = !isTrade,
            onClick = { isTrade = false },
            label = { Text("کڕین") },
            modifier = Modifier.height(48.dp),
          )
          FilterChip(
            selected = isTrade,
            onClick = { isTrade = true },
            label = { Text("گۆڕینەوە") },
            modifier = Modifier.height(48.dp),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = buyerName,
            onValueChange = { buyerName = it },
            label = { Text("ناوت") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = buyerId,
            onValueChange = { buyerId = it.uppercase() },
            label = { Text("CPM2 ID") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = buyerPhone,
            onValueChange = { buyerPhone = it },
            label = { Text("ڕەقەم") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = buyerTiktok,
            onValueChange = { buyerTiktok = it },
            label = { Text("تیکتۆک") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        if (!isTrade) {
          OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.filter(Char::isDigit) },
            label = { Text("نرخی پێشنیارکراو (${currency.symbolShort})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(if (isTrade) "بە چ سەیارەیەک دەیگۆڕیتەوە؟" else "تێبینی") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onConfirm(buyerName, buyerId, buyerPhone, buyerTiktok, amount, currency, note, isTrade)
        },
        colors = ButtonDefaults.buttonColors(containerColor = RacingCrimson),
      ) {
        Text("ناردن", color = Color.White)
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("داخستن") } },
  )
}
