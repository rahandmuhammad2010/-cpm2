package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

enum class ListingType(val labelKu: String, val badgeKu: String) {
  SHOWCASE("پێشانگا و ڕسم", "پێشانگا"),
  FOR_SALE("بۆ فرۆشتن", "فرۆشتن"),
  TRADE("گۆڕینەوە", "گۆڕینەوە"),
  WANTED("داواکاری کڕین", "داواکراو"),
}

enum class CurrencyType(val labelKu: String, val symbolShort: String) {
  GAME_CASH("پارەی یاری ($)", "$"),
  COINS("کۆین (Coin)", "کۆین"),
}

enum class Drivetrain(val label: String) {
  AWD("AWD"),
  RWD("RWD"),
  FWD("FWD"),
}

val AvailableCpm2Tags =
  listOf(
    "W16",
    "بۆدیکیت",
    "دریفت تون",
    "ڕەنگی کرۆم",
    "ڤینیل/لۆگۆ",
    "فوول مەکینە",
    "پۆلیس",
    "کۆین کار",
  )

val PopularCpm2Brands =
  listOf(
    "Nissan",
    "BMW",
    "Mercedes",
    "Porsche",
    "Toyota",
    "Lamborghini",
    "McLaren",
    "Range Rover",
    "Audi",
    "Dodge",
    "Ferrari",
    "Ford",
  )

@Entity(tableName = "car_listings")
data class CarListingEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val brand: String,
  val listingType: String,
  val priceAmount: Long,
  val currencyType: String,
  val horsepower: Int,
  val torqueNm: Int,
  val drivetrain: String,
  val tagsCsv: String,
  val description: String,
  val sellerName: String,
  val sellerGameId: String,
  val phoneNumber: String = "",
  val tiktokHandle: String = "",
  val imagePath: String,
  val likesCount: Int = 0,
  val isLiked: Boolean = false,
  val isBookmarked: Boolean = false,
  val isSold: Boolean = false,
  val isOwnedByUser: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val typeEnum: ListingType
    get() = ListingType.entries.firstOrNull { it.name == listingType } ?: ListingType.SHOWCASE

  val currencyEnum: CurrencyType
    get() = CurrencyType.entries.firstOrNull { it.name == currencyType } ?: CurrencyType.GAME_CASH

  val drivetrainEnum: Drivetrain
    get() = Drivetrain.entries.firstOrNull { it.name == drivetrain } ?: Drivetrain.AWD

  val tags: List<String>
    get() = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

  val cleanTiktok: String
    get() = tiktokHandle.trim().removePrefix("@").trim()

  val formattedPrice: String
    get() {
      if (typeEnum == ListingType.SHOWCASE) return "بۆ نمایش"
      if (priceAmount <= 0L) {
        return when (typeEnum) {
          ListingType.TRADE -> "گۆڕینەوە"
          ListingType.WANTED -> "ڕێککەوتن"
          else -> "ڕێککەوتن"
        }
      }
      val nf = NumberFormat.getNumberInstance(Locale.US)
      return when (currencyEnum) {
        CurrencyType.GAME_CASH -> "$${nf.format(priceAmount)}"
        CurrencyType.COINS -> "${nf.format(priceAmount)} کۆین"
      }
    }
}

@Entity(tableName = "car_offers")
data class CarOfferEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val listingId: Long,
  val carTitle: String,
  val buyerName: String,
  val buyerGameId: String,
  val buyerPhone: String = "",
  val buyerTiktok: String = "",
  val offeredAmount: Long,
  val currencyType: String,
  val note: String,
  val isTrade: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val formattedOffer: String
    get() {
      if (offeredAmount <= 0L) return if (isTrade) "پێشنیاری گۆڕینەوە" else "داواکاری پەیوەندی"
      val nf = NumberFormat.getNumberInstance(Locale.US)
      val c = CurrencyType.entries.firstOrNull { it.name == currencyType } ?: CurrencyType.GAME_CASH
      return if (c == CurrencyType.GAME_CASH) "$${nf.format(offeredAmount)}"
      else "${nf.format(offeredAmount)} کۆین"
    }
}

@Entity(tableName = "car_comments")
data class CarCommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val listingId: Long,
  val authorName: String,
  val text: String,
  val createdAt: Long = System.currentTimeMillis(),
)
