package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface Cpm2Dao {
  @Query("SELECT * FROM car_listings ORDER BY createdAt DESC")
  fun observeAllListings(): Flow<List<CarListingEntity>>

  @Query("SELECT * FROM car_listings WHERE id = :id LIMIT 1")
  fun observeListingById(id: Long): Flow<CarListingEntity?>

  @Query("SELECT COUNT(*) FROM car_listings")
  suspend fun countListings(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertListing(listing: CarListingEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertListings(listings: List<CarListingEntity>)

  @Query(
    "UPDATE car_listings SET isLiked = :liked, likesCount = CASE WHEN :liked THEN likesCount + 1 ELSE MAX(0, likesCount - 1) END WHERE id = :id"
  )
  suspend fun setLiked(id: Long, liked: Boolean)

  @Query("UPDATE car_listings SET isBookmarked = :bookmarked WHERE id = :id")
  suspend fun setBookmarked(id: Long, bookmarked: Boolean)

  @Query("UPDATE car_listings SET isSold = :sold WHERE id = :id")
  suspend fun setSold(id: Long, sold: Boolean)

  @Query("DELETE FROM car_listings WHERE id = :id")
  suspend fun deleteListingById(id: Long)

  @Query("SELECT * FROM car_offers ORDER BY createdAt DESC")
  fun observeAllOffers(): Flow<List<CarOfferEntity>>

  @Query("SELECT * FROM car_offers WHERE listingId = :listingId ORDER BY createdAt DESC")
  fun observeOffersForListing(listingId: Long): Flow<List<CarOfferEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOffer(offer: CarOfferEntity): Long

  @Query("DELETE FROM car_offers WHERE id = :id")
  suspend fun deleteOfferById(id: Long)

  @Query("SELECT * FROM car_comments WHERE listingId = :listingId ORDER BY createdAt ASC")
  fun observeCommentsForListing(listingId: Long): Flow<List<CarCommentEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertComment(comment: CarCommentEntity): Long

  @Query("SELECT listingId, COUNT(*) as cnt FROM car_comments GROUP BY listingId")
  fun observeCommentCounts(): Flow<List<CommentCountRow>>
}

data class CommentCountRow(
  val listingId: Long,
  val cnt: Int,
)
