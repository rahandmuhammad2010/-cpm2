package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class DriverProfile(
  val displayName: String,
  val gameId: String,
  val phoneNumber: String = "",
  val tiktokHandle: String = "",
)

class CarRepository(
  private val dao: Cpm2Dao,
  private val context: Context,
) {
  private val prefs = context.getSharedPreferences("cpm2_driver_prefs", Context.MODE_PRIVATE)

  val allListings: Flow<List<CarListingEntity>> = dao.observeAllListings()
  val allOffers: Flow<List<CarOfferEntity>> = dao.observeAllOffers()
  val commentCounts: Flow<Map<Long, Int>> =
    dao.observeCommentCounts().map { rows -> rows.associate { it.listingId to it.cnt } }

  fun observeListing(id: Long): Flow<CarListingEntity?> = dao.observeListingById(id)

  fun observeComments(listingId: Long): Flow<List<CarCommentEntity>> =
    dao.observeCommentsForListing(listingId)

  fun observeOffersForListing(listingId: Long): Flow<List<CarOfferEntity>> =
    dao.observeOffersForListing(listingId)

  suspend fun ensureSeeded() =
    withContext(Dispatchers.IO) {
      if (dao.countListings() == 0) {
        val seed = Cpm2SeedData.defaultListings()
        dao.insertListings(seed)
        val first = seed.getOrNull(0)
        val second = seed.getOrNull(1)
        if (first != null && second != null) {
          // Room auto-generated IDs start at 1 on fresh DB
          Cpm2SeedData.defaultComments(1L, 2L).forEach { dao.insertComment(it) }
        }
      }
    }

  suspend fun createListing(listing: CarListingEntity): Long = dao.insertListing(listing)

  suspend fun toggleLike(id: Long, currentlyLiked: Boolean) = dao.setLiked(id, !currentlyLiked)

  suspend fun toggleBookmark(id: Long, currentlyBookmarked: Boolean) =
    dao.setBookmarked(id, !currentlyBookmarked)

  suspend fun toggleSold(id: Long, currentlySold: Boolean) = dao.setSold(id, !currentlySold)

  suspend fun deleteListing(listing: CarListingEntity) =
    withContext(Dispatchers.IO) {
      dao.deleteListingById(listing.id)
      // Remove stored user image file if it lives in our app files dir
      if (listing.imagePath.startsWith("/")) {
        runCatching {
          val file = File(listing.imagePath)
          if (file.exists() && file.parentFile?.name == PHOTOS_DIR) {
            file.delete()
          }
        }
      }
    }

  suspend fun submitOffer(offer: CarOfferEntity): Long = dao.insertOffer(offer)

  suspend fun deleteOffer(id: Long) = dao.deleteOfferById(id)

  suspend fun addComment(listingId: Long, authorName: String, text: String): Long =
    dao.insertComment(
      CarCommentEntity(
        listingId = listingId,
        authorName = authorName.trim().ifEmpty { "یاریزانی CPM2" },
        text = text.trim(),
      )
    )

  fun loadProfile(): DriverProfile {
    val name = prefs.getString(KEY_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
    val gameId = prefs.getString(KEY_GAME_ID, DEFAULT_ID) ?: DEFAULT_ID
    val phone = prefs.getString(KEY_PHONE, "") ?: ""
    val tiktok = prefs.getString(KEY_TIKTOK, "") ?: ""
    return DriverProfile(
      displayName = name,
      gameId = gameId,
      phoneNumber = phone,
      tiktokHandle = tiktok,
    )
  }

  fun saveProfile(profile: DriverProfile) {
    prefs
      .edit()
      .putString(KEY_NAME, profile.displayName.trim().ifEmpty { DEFAULT_NAME })
      .putString(KEY_GAME_ID, profile.gameId.trim().uppercase().ifEmpty { DEFAULT_ID })
      .putString(KEY_PHONE, profile.phoneNumber.trim())
      .putString(KEY_TIKTOK, profile.tiktokHandle.trim().removePrefix("@").trim())
      .apply()
  }

  /**
   * Copies and compresses a photo chosen via Android Photo Picker into internal storage so it
   * survives restarts without requesting broad storage permissions.
   */
  suspend fun persistPickedPhoto(uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
        val targetFile = File(dir, "car_${UUID.randomUUID()}.jpg")

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: error("نەتوانرا وێنەکە بخوێنرێتەوە")

        val maxDim = 1280
        var sampleSize = 1
        while (
          boundsOpts.outWidth / sampleSize > maxDim ||
            boundsOpts.outHeight / sampleSize > maxDim
        ) {
          sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap =
          context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
          } ?: error("نەتوانرا وێنەکە بکرێتەوە")

        FileOutputStream(targetFile).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
        }
        bitmap.recycle()
        targetFile.absolutePath
      }
    }

  companion object {
    private const val PHOTOS_DIR = "car_photos"
    private const val KEY_NAME = "driver_name"
    private const val KEY_GAME_ID = "driver_game_id"
    private const val KEY_PHONE = "driver_phone"
    private const val KEY_TIKTOK = "driver_tiktok"
    private const val DEFAULT_NAME = "یاریزانی CPM2"
    private const val DEFAULT_ID = "KR102488"
  }
}
