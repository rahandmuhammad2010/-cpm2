package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [CarListingEntity::class, CarOfferEntity::class, CarCommentEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class Cpm2Database : RoomDatabase() {
  abstract fun cpm2Dao(): Cpm2Dao

  companion object {
    @Volatile private var INSTANCE: Cpm2Database? = null

    fun getInstance(context: Context): Cpm2Database {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                Cpm2Database::class.java,
                "cpm2_market_db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}

object Cpm2SeedData {
  fun defaultListings(): List<CarListingEntity> {
    val now = System.currentTimeMillis()
    return listOf(
      CarListingEntity(
        title = "Nissan GT-R R35 Widebody",
        brand = "Nissan",
        listingType = ListingType.FOR_SALE.name,
        priceAmount = 32_000_000L,
        currencyType = CurrencyType.GAME_CASH.name,
        horsepower = 1695,
        torqueNm = 2354,
        drivetrain = Drivetrain.AWD.name,
        tagsCsv = "W16,بۆدیکیت,فوول مەکینە",
        description =
          "سەیارەیەکی زۆر پاک و تایبەت بە رەنگی ڕەشی مات و ڕینگی برۆنزی. W16ی تەواوی لەسەرە، بێ هیچ کێشەیەک، ئامادەیە بۆ دڕاگ و پێشبڕکێ لە CPM2.",
        sellerName = "ئارام هەولێری",
        sellerGameId = "KQ482910",
        phoneNumber = "07504128890",
        tiktokHandle = "aram.cpm2",
        imagePath = "res:img_car_gt_hero",
        likesCount = 148,
        createdAt = now - 1000L * 60 * 25,
      ),
      CarListingEntity(
        title = "Nissan Silvia S15 Drift Spec",
        brand = "Nissan",
        listingType = ListingType.TRADE.name,
        priceAmount = 2_500L,
        currencyType = CurrencyType.COINS.name,
        horsepower = 925,
        torqueNm = 1280,
        drivetrain = Drivetrain.RWD.name,
        tagsCsv = "دریفت تون,بۆدیکیت,کۆین کار",
        description =
          "تونی تایبەت بۆ دریفت کراوە بە زاویەیەکی بەرز و تایەی بەلانسکراو. گۆڕینەوە دەکەم بە BMW M4 یان Supra MK4 لە هەمان ئاست.",
        sellerName = "کارزان سلێمانی",
        sellerGameId = "SM719344",
        phoneNumber = "07703945521",
        tiktokHandle = "karzan.drift",
        imagePath = "res:img_car_drift_jdm",
        likesCount = 96,
        createdAt = now - 1000L * 60 * 95,
      ),
      CarListingEntity(
        title = "Range Rover SVR Satin Pearl",
        brand = "Range Rover",
        listingType = ListingType.FOR_SALE.name,
        priceAmount = 4_200L,
        currencyType = CurrencyType.COINS.name,
        horsepower = 1420,
        torqueNm = 1910,
        drivetrain = Drivetrain.AWD.name,
        tagsCsv = "کۆین کار,فوول مەکینە,ڕەنگی کرۆم",
        description =
          "ڕەنج ڕۆڤەری سپی پێرڵ بێ ڕووشان، کالیپەری زێڕین و جامی ڕەش. گونجاوە بۆ کۆبوونەوەی کار میت و گەشت لە نەخشە نوێیەکەدا.",
        sellerName = "دانیار دهۆکی",
        sellerGameId = "DH309855",
        phoneNumber = "07507712304",
        tiktokHandle = "danyar.garage",
        imagePath = "res:img_car_luxury_suv",
        likesCount = 112,
        createdAt = now - 1000L * 60 * 180,
      ),
      CarListingEntity(
        title = "McLaren 720S Sunset V12",
        brand = "McLaren",
        listingType = ListingType.SHOWCASE.name,
        priceAmount = 0L,
        currencyType = CurrencyType.COINS.name,
        horsepower = 1695,
        torqueNm = 2354,
        drivetrain = Drivetrain.RWD.name,
        tagsCsv = "W16,ڤینیل/لۆگۆ,فوول مەکینە",
        description =
          "وێنەیەکی نوێ لەسەر بانی پارکی شارەکە لە کاتی شەودا. ئەم بڵدە تەنها بۆ پێشانگا دانراوە، دەتوانن سەرنجی خۆتان بنووسن!",
        sellerName = "ڕەنجە کەرکووکی",
        sellerGameId = "KK550128",
        phoneNumber = "",
        tiktokHandle = "ranja.cpm2",
        imagePath = "res:img_car_supercar_amber",
        likesCount = 204,
        createdAt = now - 1000L * 60 * 320,
      ),
      CarListingEntity(
        title = "GT-R R35 Track Edition (داواکراو)",
        brand = "Nissan",
        listingType = ListingType.WANTED.name,
        priceAmount = 40_000_000L,
        currencyType = CurrencyType.GAME_CASH.name,
        horsepower = 1600,
        torqueNm = 2100,
        drivetrain = Drivetrain.AWD.name,
        tagsCsv = "W16,بۆدیکیت",
        description =
          "داوای GT-R R35 دەکەم کە W16ی لەسەر بێت و دیزاینەکەی جوان بێت. پارەکەم ئامادەیە بۆ یەکسەر کڕین، تکایە ID خۆتان بنێرن.",
        sellerName = "شێرکۆ هەڵەبجە",
        sellerGameId = "HL884210",
        phoneNumber = "07718824410",
        tiktokHandle = "sherko.cpm",
        imagePath = "res:img_car_gt_hero",
        likesCount = 41,
        createdAt = now - 1000L * 60 * 480,
      ),
      CarListingEntity(
        title = "S15 Street Meet Clean Build",
        brand = "Nissan",
        listingType = ListingType.FOR_SALE.name,
        priceAmount = 14_500_000L,
        currencyType = CurrencyType.GAME_CASH.name,
        horsepower = 780,
        torqueNm = 980,
        drivetrain = Drivetrain.RWD.name,
        tagsCsv = "دریفت تون,بۆدیکیت",
        description =
          "سیلڤیایەکی نایاب بە هەندڵێکی نەرمی دریفت و باڵی کاربۆن فایبەر. نرخی زۆر گونجاوە بۆ کڕیارانی جددی.",
        sellerName = "هێمن زاخۆ",
        sellerGameId = "ZX102938",
        phoneNumber = "07509981122",
        tiktokHandle = "hemin.zaxo.cpm2",
        imagePath = "res:img_car_drift_jdm",
        likesCount = 67,
        createdAt = now - 1000L * 60 * 640,
      ),
    )
  }

  fun defaultComments(firstListingId: Long, secondListingId: Long): List<CarCommentEntity> {
    val now = System.currentTimeMillis()
    return listOf(
      CarCommentEntity(
        listingId = firstListingId,
        authorName = "محەمەد CPM",
        text = "دەستخۆش زۆر جوانە ڕەنگەکەی و ڕینگەکانی بێ وێنەن!",
        createdAt = now - 1000L * 60 * 15,
      ),
      CarCommentEntity(
        listingId = firstListingId,
        authorName = "لاوێن",
        text = "ئایا بە گۆڕینەوە دەیدەی بە Supra MK5ی W16؟",
        createdAt = now - 1000L * 60 * 8,
      ),
      CarCommentEntity(
        listingId = secondListingId,
        authorName = "ژیار دریفتەر",
        text = "تونی دریفتەکەی چۆنە لەسەر نەخشەی چیاکە؟",
        createdAt = now - 1000L * 60 * 40,
      ),
    )
  }
}
