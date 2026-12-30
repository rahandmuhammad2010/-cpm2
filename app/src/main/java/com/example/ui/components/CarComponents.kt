package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CarListingEntity
import com.example.data.CurrencyType
import com.example.data.ListingType
import com.example.ui.theme.ChakraPetchFontFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldCoinContainer
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.MintSuccessContainer
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.NitroCyanContainer
import com.example.ui.theme.RacingCrimson
import com.example.ui.theme.RacingCrimsonContainer
import java.io.File

fun resolveBundledCarRes(imagePath: String): Int? =
  when (imagePath) {
    "res:img_car_gt_hero" -> R.drawable.img_car_gt_hero
    "res:img_car_drift_jdm" -> R.drawable.img_car_drift_jdm
    "res:img_car_luxury_suv" -> R.drawable.img_car_luxury_suv
    "res:img_car_supercar_amber" -> R.drawable.img_car_supercar_amber
    else -> null
  }

fun formatRelativeTimeKu(timestamp: Long): String {
  val diffMin = ((System.currentTimeMillis() - timestamp) / 60_000L).coerceAtLeast(0L)
  return when {
    diffMin < 2 -> "ئێستا"
    diffMin < 60 -> "$diffMin خولەک پێش"
    diffMin < 1440 -> "${diffMin / 60} کاتژمێر پێش"
    else -> "${diffMin / 1440} ڕۆژ پێش"
  }
}

@Composable
fun CarPhoto(
  imagePath: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val resId = resolveBundledCarRes(imagePath)
  val model: Any =
    if (resId != null) resId
    else if (imagePath.startsWith("/")) File(imagePath)
    else R.drawable.img_car_gt_hero

  val previewPainter =
    if (LocalInspectionMode.current && resId != null) painterResource(resId) else null

  AsyncImage(
    model = model,
    contentDescription = contentDescription,
    placeholder = previewPainter,
    error = previewPainter ?: painterResource(R.drawable.img_car_gt_hero),
    contentScale = contentScale,
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
  )
}

@Composable
fun ListingTypeBadge(
  type: ListingType,
  isSold: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val (bg, fg, label) =
    if (isSold) {
      Triple(Color(0xFF3E1818), Color(0xFFFF8A80), "فرۆشرا")
    } else {
      when (type) {
        ListingType.FOR_SALE -> Triple(RacingCrimsonContainer, Color(0xFFFF9B95), type.badgeKu)
        ListingType.TRADE -> Triple(NitroCyanContainer, NitroCyan, type.badgeKu)
        ListingType.SHOWCASE -> Triple(MintSuccessContainer, MintSuccess, type.badgeKu)
        ListingType.WANTED -> Triple(GoldCoinContainer, GoldCoin, type.badgeKu)
      }
    }

  Surface(
    color = bg.copy(alpha = 0.92f),
    shape = RoundedCornerShape(999.dp),
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Text(
      text = label,
      color = fg,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun NumericHudText(
  text: String,
  color: Color = MaterialTheme.colorScheme.onSurface,
  fontSizeSp: Int = 14,
  fontWeight: FontWeight = FontWeight.Bold,
  modifier: Modifier = Modifier,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Text(
      text = text,
      color = color,
      fontFamily = ChakraPetchFontFamily,
      fontWeight = fontWeight,
      fontSize = fontSizeSp.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = modifier,
    )
  }
}

@Composable
fun SpecPill(
  text: String,
  icon: ImageVector? = null,
  tint: Color = NitroCyan,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp),
          )
          Spacer(Modifier.width(4.dp))
        }
        Text(
          text = text,
          color = MaterialTheme.colorScheme.onSurface,
          fontFamily = ChakraPetchFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 11.sp,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun HeroCarBanner(
  listing: CarListingEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier =
      modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9.5f)
        .clip(RoundedCornerShape(24.dp))
        .clickable(onClick = onClick)
        .testTag("hero_banner_card"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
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
                0f to Color.Transparent,
                0.35f to Color.Black.copy(alpha = 0.15f),
                1f to Color(0xEE090C12),
              )
            )
      )

      // Top overlay badges
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(14.dp).align(Alignment.TopCenter),
      ) {
        Surface(
          color = RacingCrimson,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = "ئۆتۆمبێلی تایبەتی ڕۆژ",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        ListingTypeBadge(type = listing.typeEnum, isSold = listing.isSold)
      }

      // Bottom overlay title + telemetry
      Column(
        modifier = Modifier.fillMaxWidth().align(Alignment.BottomStart).padding(16.dp),
      ) {
        Text(
          text = listing.title,
          style = MaterialTheme.typography.headlineSmall,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (listing.horsepower > 0) {
            SpecPill(
              text = "${listing.horsepower} HP",
              icon = Icons.Rounded.Speed,
              tint = GoldCoin,
            )
          }
          SpecPill(
            text = listing.drivetrainEnum.label,
            icon = Icons.Rounded.LocalGasStation,
            tint = NitroCyan,
          )
          Spacer(Modifier.weight(1f))
          NumericHudText(
            text = listing.formattedPrice,
            color =
              if (listing.currencyEnum == CurrencyType.COINS) GoldCoin else Color(0xFF6EF594),
            fontSizeSp = 15,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalleryPostCard(
  listing: CarListingEntity,
  commentCount: Int,
  onClick: () -> Unit,
  onToggleLike: () -> Unit,
  onToggleBookmark: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val likeScale by
    animateFloatAsState(
      targetValue = if (listing.isLiked) 1.18f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "like_scale",
    )
  val likeTint by
    animateColorAsState(
      targetValue = if (listing.isLiked) RacingCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
      label = "like_tint",
    )

  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .clickable(onClick = onClick)
        .testTag("gallery_card_${listing.id}"),
  ) {
    Column {
      // Header row: driver avatar + name + time + badge
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          border = BorderStroke(1.dp, RacingCrimson.copy(alpha = 0.5f)),
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = listing.sellerName.take(1).ifEmpty { "C" },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = listing.sellerName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "ID: ${listing.sellerGameId} • ${formatRelativeTimeKu(listing.createdAt)}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
          )
        }
        ListingTypeBadge(type = listing.typeEnum, isSold = listing.isSold)
      }

      // Car image slot
      Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
      ) {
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
                  0.6f to Color.Transparent,
                  1f to Color.Black.copy(alpha = 0.65f),
                )
              )
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
        ) {
          if (listing.horsepower > 0) {
            SpecPill(
              text = "${listing.horsepower} HP",
              icon = Icons.Rounded.Speed,
              tint = GoldCoin,
            )
          }
          SpecPill(text = listing.drivetrainEnum.label, tint = NitroCyan)
        }
        if (listing.typeEnum != ListingType.SHOWCASE) {
          Surface(
            color = Color(0xD90B0E14),
            shape = RoundedCornerShape(10.dp),
            border =
              BorderStroke(
                1.dp,
                (if (listing.currencyEnum == CurrencyType.COINS) GoldCoin else MintSuccess)
                  .copy(alpha = 0.5f),
              ),
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
          ) {
            NumericHudText(
              text = listing.formattedPrice,
              color =
                if (listing.currencyEnum == CurrencyType.COINS) GoldCoin else MintSuccess,
              fontSizeSp = 13,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      // Car title, caption, tags
      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
        Text(
          text = listing.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
          text = listing.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (listing.phoneNumber.isNotBlank() || listing.cleanTiktok.isNotBlank()) {
          Spacer(Modifier.height(8.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (listing.phoneNumber.isNotBlank()) {
              Surface(
                color = MintSuccessContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
              ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(
                    text = "📞 ${listing.phoneNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MintSuccess,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
            if (listing.cleanTiktok.isNotBlank()) {
              Surface(
                color = NitroCyanContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp),
              ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                  Text(
                    text = "TikTok: @${listing.cleanTiktok}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NitroCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
            }
          }
        }
        if (listing.tags.isNotEmpty()) {
          Spacer(Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listing.tags.take(4).forEach { tag ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(8.dp),
              ) {
                Text(
                  text = "#$tag",
                  style = MaterialTheme.typography.labelSmall,
                  color = NitroCyan,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }

      // Action bar: Like, Comments, Bookmark (48dp touch targets)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 4.dp),
      ) {
        IconButton(
          onClick = onToggleLike,
          modifier = Modifier.testTag("like_button_${listing.id}"),
        ) {
          Icon(
            imageVector =
              if (listing.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = stringResource(R.string.cd_like),
            tint = likeTint,
            modifier = Modifier.size(22.dp).scale(likeScale),
          )
        }
        NumericHudText(
          text = "${listing.likesCount}",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSizeSp = 13,
          fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(14.dp))
        Icon(
          imageVector = Icons.Outlined.ChatBubbleOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.width(6.dp))
        NumericHudText(
          text = "$commentCount",
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSizeSp = 13,
          fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.weight(1f))
        IconButton(
          onClick = onToggleBookmark,
          modifier = Modifier.testTag("bookmark_button_${listing.id}"),
        ) {
          Icon(
            imageVector =
              if (listing.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = stringResource(R.string.cd_bookmark),
            tint =
              if (listing.isBookmarked) GoldCoin else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
fun MarketCarCard(
  listing: CarListingEntity,
  onClick: () -> Unit,
  onActionClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    border =
      BorderStroke(
        1.dp,
        if (listing.isSold) MaterialTheme.colorScheme.outlineVariant
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("market_card_${listing.id}"),
  ) {
    Column {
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
                  0.5f to Color.Transparent,
                  1f to Color.Black.copy(alpha = 0.72f),
                )
              )
        )
        ListingTypeBadge(
          type = listing.typeEnum,
          isSold = listing.isSold,
          modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
        )
        if (listing.horsepower > 0) {
          SpecPill(
            text = "${listing.horsepower} HP",
            icon = Icons.Rounded.Speed,
            tint = GoldCoin,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
          )
        }
        Surface(
          color = Color(0xCC0B0E14),
          shape = RoundedCornerShape(6.dp),
          modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
        ) {
          NumericHudText(
            text = listing.drivetrainEnum.label,
            color = NitroCyan,
            fontSizeSp = 10,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
          )
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = listing.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = listing.sellerName,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          NumericHudText(
            text = listing.formattedPrice,
            color =
              when {
                listing.isSold -> MaterialTheme.colorScheme.onSurfaceVariant
                listing.currencyEnum == CurrencyType.COINS -> GoldCoin
                else -> MintSuccess
              },
            fontSizeSp = 14,
            modifier = Modifier.weight(1f),
          )
          if (!listing.isSold) {
            Surface(
              color =
                if (listing.typeEnum == ListingType.TRADE) NitroCyanContainer
                else RacingCrimson,
              shape = RoundedCornerShape(10.dp),
              modifier =
                Modifier.height(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(onClick = onActionClick),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp),
              ) {
                Icon(
                  imageVector =
                    if (listing.typeEnum == ListingType.TRADE) Icons.Rounded.SwapHoriz
                    else Icons.Rounded.DirectionsCar,
                  contentDescription = null,
                  tint =
                    if (listing.typeEnum == ListingType.TRADE) NitroCyan else Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text =
                    when (listing.typeEnum) {
                      ListingType.TRADE -> "گۆڕین"
                      ListingType.WANTED -> "پێشنیار"
                      else -> "بیکڕە"
                    },
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color =
                    if (listing.typeEnum == ListingType.TRADE) NitroCyan else Color.White,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth().padding(vertical = 20.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(30.dp),
          )
        }
      }
      Spacer(Modifier.height(14.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
