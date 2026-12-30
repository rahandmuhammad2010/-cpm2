package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CarCommentEntity
import com.example.data.CarListingEntity
import com.example.data.CarOfferEntity
import com.example.data.CarRepository
import com.example.data.CurrencyType
import com.example.data.DriverProfile
import com.example.data.Drivetrain
import com.example.data.ListingType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GalleryFilter(val labelKu: String) {
  ALL("هەمووی"),
  FOR_SALE("فرۆشتن"),
  TRADE("گۆڕینەوە"),
  SHOWCASE("پێشانگا"),
  DRIFT("دریفت"),
  COINS("کۆین"),
}

enum class MarketFilter(val labelKu: String) {
  ALL("هەمووی"),
  FOR_SALE("بۆ فرۆشتن"),
  TRADE("گۆڕینەوە"),
  WANTED("داواکراو"),
}

enum class MarketSort(val labelKu: String) {
  NEWEST("نوێترین"),
  CHEAPEST("هەرزانترین"),
  HIGHEST_HP("زۆرترین HP"),
}

data class CreatePostDraft(
  val title: String = "",
  val brand: String = "Nissan",
  val listingType: ListingType = ListingType.FOR_SALE,
  val priceInput: String = "",
  val currencyType: CurrencyType = CurrencyType.GAME_CASH,
  val horsepowerInput: String = "925",
  val torqueInput: String = "1280",
  val drivetrain: Drivetrain = Drivetrain.AWD,
  val selectedTags: Set<String> = setOf("بۆدیکیت"),
  val description: String = "",
  val sellerName: String = "",
  val sellerGameId: String = "",
  val phoneNumber: String = "",
  val tiktokHandle: String = "",
  val imagePath: String = "res:img_car_gt_hero",
  val isPickedPhoto: Boolean = false,
  val isSavingPhoto: Boolean = false,
  val errorMessage: String? = null,
)

class Cpm2ViewModel(private val repository: CarRepository) : ViewModel() {

  val allListings: StateFlow<List<CarListingEntity>> =
    repository.allListings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val allOffers: StateFlow<List<CarOfferEntity>> =
    repository.allOffers.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val commentCounts: StateFlow<Map<Long, Int>> =
    repository.commentCounts.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyMap(),
    )

  private val _galleryFilter = MutableStateFlow(GalleryFilter.ALL)
  val galleryFilter: StateFlow<GalleryFilter> = _galleryFilter.asStateFlow()

  private val _marketFilter = MutableStateFlow(MarketFilter.ALL)
  val marketFilter: StateFlow<MarketFilter> = _marketFilter.asStateFlow()

  private val _marketSort = MutableStateFlow(MarketSort.NEWEST)
  val marketSort: StateFlow<MarketSort> = _marketSort.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _profile = MutableStateFlow(repository.loadProfile())
  val profile: StateFlow<DriverProfile> = _profile.asStateFlow()

  private val _draft = MutableStateFlow(
    CreatePostDraft(
      sellerName = _profile.value.displayName,
      sellerGameId = _profile.value.gameId,
      phoneNumber = _profile.value.phoneNumber,
      tiktokHandle = _profile.value.tiktokHandle,
    )
  )
  val draft: StateFlow<CreatePostDraft> = _draft.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>()
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  val filteredGalleryListings: StateFlow<List<CarListingEntity>> =
    combine(allListings, _galleryFilter) { list, filter ->
        when (filter) {
          GalleryFilter.ALL -> list
          GalleryFilter.FOR_SALE -> list.filter { it.typeEnum == ListingType.FOR_SALE }
          GalleryFilter.TRADE -> list.filter { it.typeEnum == ListingType.TRADE }
          GalleryFilter.SHOWCASE -> list.filter { it.typeEnum == ListingType.SHOWCASE }
          GalleryFilter.DRIFT -> list.filter { it.tagsCsv.contains("دریفت") }
          GalleryFilter.COINS -> list.filter { it.currencyEnum == CurrencyType.COINS }
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val filteredMarketListings: StateFlow<List<CarListingEntity>> =
    combine(allListings, _marketFilter, _marketSort, _searchQuery) { list, filter, sort, query ->
        val marketOnly = list.filter { it.typeEnum != ListingType.SHOWCASE }
        val byType =
          when (filter) {
            MarketFilter.ALL -> marketOnly
            MarketFilter.FOR_SALE -> marketOnly.filter { it.typeEnum == ListingType.FOR_SALE }
            MarketFilter.TRADE -> marketOnly.filter { it.typeEnum == ListingType.TRADE }
            MarketFilter.WANTED -> marketOnly.filter { it.typeEnum == ListingType.WANTED }
          }
        val trimmed = query.trim().lowercase()
        val bySearch =
          if (trimmed.isEmpty()) byType
          else
            byType.filter { item ->
              item.title.lowercase().contains(trimmed) ||
                item.brand.lowercase().contains(trimmed) ||
                item.sellerName.lowercase().contains(trimmed) ||
                item.sellerGameId.lowercase().contains(trimmed) ||
                item.phoneNumber.lowercase().contains(trimmed) ||
                item.tiktokHandle.lowercase().contains(trimmed) ||
                item.tagsCsv.lowercase().contains(trimmed)
            }
        when (sort) {
          MarketSort.NEWEST -> bySearch.sortedByDescending { it.createdAt }
          MarketSort.CHEAPEST ->
            bySearch.sortedWith(
              compareBy<CarListingEntity> { it.isSold }
                .thenBy { if (it.priceAmount <= 0L) Long.MAX_VALUE else it.priceAmount }
            )
          MarketSort.HIGHEST_HP -> bySearch.sortedByDescending { it.horsepower }
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  fun setGalleryFilter(filter: GalleryFilter) {
    _galleryFilter.value = filter
  }

  fun setMarketFilter(filter: MarketFilter) {
    _marketFilter.value = filter
  }

  fun setMarketSort(sort: MarketSort) {
    _marketSort.value = sort
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun observeListing(id: Long) = repository.observeListing(id)

  fun observeComments(listingId: Long): StateFlow<List<CarCommentEntity>> =
    repository
      .observeComments(listingId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun observeOffersForListing(listingId: Long): StateFlow<List<CarOfferEntity>> =
    repository
      .observeOffersForListing(listingId)
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun toggleLike(listing: CarListingEntity) {
    viewModelScope.launch { repository.toggleLike(listing.id, listing.isLiked) }
  }

  fun toggleBookmark(listing: CarListingEntity) {
    viewModelScope.launch {
      repository.toggleBookmark(listing.id, listing.isBookmarked)
      _snackbarEvents.emit(
        if (!listing.isBookmarked) "لە گەراجەکەت پاشەکەوت کرا" else "لە پاشەکەوتکراوەکان لابرا"
      )
    }
  }

  fun toggleSold(listing: CarListingEntity) {
    viewModelScope.launch {
      repository.toggleSold(listing.id, listing.isSold)
      _snackbarEvents.emit(
        if (!listing.isSold) "وەک فرۆشراو نیشان کرا" else "دووبارە بۆ فرۆشتن چالاک کرا"
      )
    }
  }

  fun deleteListing(listing: CarListingEntity, onDone: () -> Unit = {}) {
    viewModelScope.launch {
      repository.deleteListing(listing)
      _snackbarEvents.emit("پۆستەکە سڕدرایەوە")
      onDone()
    }
  }

  fun submitOffer(
    listing: CarListingEntity,
    buyerName: String,
    buyerGameId: String,
    buyerPhone: String,
    buyerTiktok: String,
    amountText: String,
    currencyType: CurrencyType,
    note: String,
    isTrade: Boolean,
  ) {
    viewModelScope.launch {
      val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
      repository.submitOffer(
        CarOfferEntity(
          listingId = listing.id,
          carTitle = listing.title,
          buyerName = buyerName.trim().ifEmpty { _profile.value.displayName },
          buyerGameId = buyerGameId.trim().uppercase().ifEmpty { _profile.value.gameId },
          buyerPhone = buyerPhone.trim(),
          buyerTiktok = buyerTiktok.trim().removePrefix("@").trim(),
          offeredAmount = parsedAmount,
          currencyType = currencyType.name,
          note = note.trim(),
          isTrade = isTrade,
        )
      )
      _snackbarEvents.emit("داواکارییەکەت بە سەرکەوتوویی نێردرا")
    }
  }

  fun deleteOffer(offerId: Long) {
    viewModelScope.launch {
      repository.deleteOffer(offerId)
      _snackbarEvents.emit("داواکارییەکە سڕدرایەوە")
    }
  }

  fun addComment(listingId: Long, text: String) {
    if (text.isBlank()) return
    viewModelScope.launch {
      repository.addComment(listingId, _profile.value.displayName, text)
    }
  }

  fun updateProfile(
    displayName: String,
    gameId: String,
    phoneNumber: String,
    tiktokHandle: String,
  ) {
    val updated =
      DriverProfile(
        displayName = displayName.trim().ifEmpty { _profile.value.displayName },
        gameId = gameId.trim().uppercase().ifEmpty { _profile.value.gameId },
        phoneNumber = phoneNumber.trim(),
        tiktokHandle = tiktokHandle.trim().removePrefix("@").trim(),
      )
    repository.saveProfile(updated)
    _profile.value = updated
    _draft.value =
      _draft.value.copy(
        sellerName = updated.displayName,
        sellerGameId = updated.gameId,
        phoneNumber = updated.phoneNumber,
        tiktokHandle = updated.tiktokHandle,
      )
    viewModelScope.launch { _snackbarEvents.emit("پرۆفایلەکەت نوێکرایەوە") }
  }

  fun updateDraft(transform: (CreatePostDraft) -> CreatePostDraft) {
    _draft.value = transform(_draft.value).copy(errorMessage = null)
  }

  fun toggleDraftTag(tag: String) {
    val current = _draft.value.selectedTags
    val next = if (tag in current) current - tag else current + tag
    _draft.value = _draft.value.copy(selectedTags = next)
  }

  fun onPhotoPicked(uri: Uri) {
    viewModelScope.launch {
      _draft.value = _draft.value.copy(isSavingPhoto = true, errorMessage = null)
      val result = repository.persistPickedPhoto(uri)
      result
        .onSuccess { path ->
          _draft.value =
            _draft.value.copy(
              imagePath = path,
              isPickedPhoto = true,
              isSavingPhoto = false,
            )
        }
        .onFailure { err ->
          _draft.value =
            _draft.value.copy(
              isSavingPhoto = false,
              errorMessage = err.message ?: "کێشە لە بارکردنی وێنەکەدا هەیە",
            )
        }
    }
  }

  fun resetDraftForNewPost(defaultType: ListingType = ListingType.FOR_SALE) {
    _draft.value =
      CreatePostDraft(
        listingType = defaultType,
        sellerName = _profile.value.displayName,
        sellerGameId = _profile.value.gameId,
        phoneNumber = _profile.value.phoneNumber,
        tiktokHandle = _profile.value.tiktokHandle,
      )
  }

  fun publishDraft(onSuccess: (Long) -> Unit) {
    val current = _draft.value
    if (current.title.trim().length < 2) {
      _draft.value = current.copy(errorMessage = "تکایە ناوی ئۆتۆمبێلەکە بنووسە")
      return
    }
    if (current.listingType == ListingType.FOR_SALE) {
      val parsedPrice = current.priceInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
      if (parsedPrice <= 0L) {
        _draft.value = current.copy(errorMessage = "تکایە نرخی فرۆشتن بنووسە")
        return
      }
    }
    val hp = current.horsepowerInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val nm = current.torqueInput.filter { it.isDigit() }.toIntOrNull() ?: 0
    val price =
      if (current.listingType == ListingType.SHOWCASE) 0L
      else current.priceInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    viewModelScope.launch {
      val id =
        repository.createListing(
          CarListingEntity(
            title = current.title.trim(),
            brand = current.brand.trim().ifEmpty { "CPM2" },
            listingType = current.listingType.name,
            priceAmount = price,
            currencyType = current.currencyType.name,
            horsepower = hp.coerceIn(0, 5000),
            torqueNm = nm.coerceIn(0, 5000),
            drivetrain = current.drivetrain.name,
            tagsCsv = current.selectedTags.joinToString(","),
            description =
              current.description.trim().ifEmpty {
                "پۆستێکی نوێ لە گەراجی ${current.sellerName.ifEmpty { _profile.value.displayName }}."
              },
            sellerName = current.sellerName.trim().ifEmpty { _profile.value.displayName },
            sellerGameId =
              current.sellerGameId.trim().uppercase().ifEmpty { _profile.value.gameId },
            phoneNumber = current.phoneNumber.trim(),
            tiktokHandle = current.tiktokHandle.trim().removePrefix("@").trim(),
            imagePath = current.imagePath,
            likesCount = 1,
            isLiked = true,
            isOwnedByUser = true,
          )
        )
      resetDraftForNewPost()
      _snackbarEvents.emit("پۆستەکەت بە سەرکەوتوویی بڵاوکرایەوە")
      onSuccess(id)
    }
  }

  fun notifyMessage(msg: String) {
    viewModelScope.launch { _snackbarEvents.emit(msg) }
  }

  companion object {
    fun factory(repository: CarRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return Cpm2ViewModel(repository) as T
        }
      }
  }
}
