package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Garage
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Garage
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CarListingEntity
import com.example.data.ListingType
import com.example.ui.screens.CarDetailScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.OfferDialog
import com.example.ui.theme.RacingCrimson
import com.example.ui.viewmodel.Cpm2ViewModel

enum class MainTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  GALLERY(R.string.nav_gallery, Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
  MARKET(R.string.nav_market, Icons.Rounded.DirectionsCar, Icons.Outlined.DirectionsCar),
  GARAGE(R.string.nav_garage, Icons.Rounded.Garage, Icons.Outlined.Garage),
}

@Composable
fun Cpm2App(viewModel: Cpm2ViewModel) {
  val snackbarHostState = remember { SnackbarHostState() }

  var currentTab by remember { mutableStateOf(MainTab.GALLERY) }
  var selectedListingId by remember { mutableStateOf<Long?>(null) }
  var showCreatePost by remember { mutableStateOf(false) }
  var quickOfferListing by remember { mutableStateOf<CarListingEntity?>(null) }

  val allListings by viewModel.allListings.collectAsStateWithLifecycle()
  val galleryListings by viewModel.filteredGalleryListings.collectAsStateWithLifecycle()
  val marketListings by viewModel.filteredMarketListings.collectAsStateWithLifecycle()
  val galleryFilter by viewModel.galleryFilter.collectAsStateWithLifecycle()
  val marketFilter by viewModel.marketFilter.collectAsStateWithLifecycle()
  val marketSort by viewModel.marketSort.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val commentCounts by viewModel.commentCounts.collectAsStateWithLifecycle()
  val allOffers by viewModel.allOffers.collectAsStateWithLifecycle()
  val profile by viewModel.profile.collectAsStateWithLifecycle()
  val draft by viewModel.draft.collectAsStateWithLifecycle()

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  // Secondary screen routing
  if (showCreatePost) {
    CreatePostScreen(
      draft = draft,
      onUpdateDraft = viewModel::updateDraft,
      onToggleTag = viewModel::toggleDraftTag,
      onPhotoPicked = viewModel::onPhotoPicked,
      onPublish = {
        viewModel.publishDraft { newId ->
          showCreatePost = false
          selectedListingId = newId
        }
      },
      onBack = { showCreatePost = false },
    )
    return
  }

  val activeListingId = selectedListingId
  if (activeListingId != null) {
    val liveListing by
      remember(activeListingId) { viewModel.observeListing(activeListingId) }
        .collectAsStateWithLifecycle(initialValue = allListings.find { it.id == activeListingId })
    val comments by
      remember(activeListingId) { viewModel.observeComments(activeListingId) }
        .collectAsStateWithLifecycle()
    val listingOffers by
      remember(activeListingId) { viewModel.observeOffersForListing(activeListingId) }
        .collectAsStateWithLifecycle()

    val listing = liveListing
    if (listing != null) {
      CarDetailScreen(
        listing = listing,
        comments = comments,
        offers = listingOffers,
        profile = profile,
        onBack = { selectedListingId = null },
        onToggleLike = { viewModel.toggleLike(listing) },
        onToggleBookmark = { viewModel.toggleBookmark(listing) },
        onToggleSold = { viewModel.toggleSold(listing) },
        onDeleteListing = {
          viewModel.deleteListing(listing) { selectedListingId = null }
        },
        onSubmitOffer = { name, gameId, phone, tiktok, amount, currency, note, isTrade ->
          viewModel.submitOffer(
            listing,
            name,
            gameId,
            phone,
            tiktok,
            amount,
            currency,
            note,
            isTrade,
          )
        },
        onAddComment = { text -> viewModel.addComment(activeListingId, text) },
        onNotify = viewModel::notifyMessage,
      )
      return
    }
  }

  // Handle back press on non-home tabs
  BackHandler(enabled = currentTab != MainTab.GALLERY) {
    currentTab = MainTab.GALLERY
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 680.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      floatingActionButton = {
        FloatingActionButton(
          onClick = {
            viewModel.resetDraftForNewPost(
              if (currentTab == MainTab.GALLERY) ListingType.SHOWCASE else ListingType.FOR_SALE
            )
            showCreatePost = true
          },
          containerColor = RacingCrimson,
          contentColor = Color.White,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.testTag("main_fab_add_post"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_add_post),
          )
        }
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.navigationBarsPadding(),
          ) {
            MainTab.entries.forEach { tab ->
              val selected = tab == currentTab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = { Text(stringResource(tab.labelRes)) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = RacingCrimson,
                    indicatorColor = RacingCrimson,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag("nav_tab_${tab.name}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize()) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainTab.entries.forEach { tab ->
              val selected = tab == currentTab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = { Text(stringResource(tab.labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = RacingCrimson,
                    indicatorColor = RacingCrimson,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
              )
            }
          }
        }

        val tabPadding =
          if (useRail) PaddingValues(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding())
          else innerPadding

        when (currentTab) {
          MainTab.GALLERY ->
            GalleryScreen(
              listings = galleryListings,
              commentCounts = commentCounts,
              selectedFilter = galleryFilter,
              onSelectFilter = viewModel::setGalleryFilter,
              onOpenDetail = { selectedListingId = it.id },
              onToggleLike = viewModel::toggleLike,
              onToggleBookmark = viewModel::toggleBookmark,
              onQuickUpload = {
                viewModel.resetDraftForNewPost(ListingType.SHOWCASE)
                showCreatePost = true
              },
              contentPadding = tabPadding,
              modifier = Modifier.weight(1f),
            )
          MainTab.MARKET ->
            MarketplaceScreen(
              listings = marketListings,
              selectedFilter = marketFilter,
              selectedSort = marketSort,
              searchQuery = searchQuery,
              onSelectFilter = viewModel::setMarketFilter,
              onSelectSort = viewModel::setMarketSort,
              onSearchQueryChange = viewModel::setSearchQuery,
              onOpenDetail = { selectedListingId = it.id },
              onQuickOffer = { quickOfferListing = it },
              contentPadding = tabPadding,
              modifier = Modifier.weight(1f),
            )
          MainTab.GARAGE ->
            GarageScreen(
              profile = profile,
              allListings = allListings,
              offers = allOffers,
              commentCounts = commentCounts,
              onUpdateProfile = viewModel::updateProfile,
              onOpenDetail = { selectedListingId = it.id },
              onToggleLike = viewModel::toggleLike,
              onToggleBookmark = viewModel::toggleBookmark,
              onDeleteOffer = viewModel::deleteOffer,
              onAddCar = {
                viewModel.resetDraftForNewPost(ListingType.FOR_SALE)
                showCreatePost = true
              },
              contentPadding = tabPadding,
              modifier = Modifier.weight(1f),
            )
        }
      }
    }
  }

  quickOfferListing?.let { target ->
    OfferDialog(
      listing = target,
      profile = profile,
      onDismiss = { quickOfferListing = null },
      onConfirm = { name, gameId, phone, tiktok, amount, currency, note, isTrade ->
        viewModel.submitOffer(target, name, gameId, phone, tiktok, amount, currency, note, isTrade)
        quickOfferListing = null
      },
    )
  }
}
