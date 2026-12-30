package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AvailableCpm2Tags
import com.example.data.CurrencyType
import com.example.data.Drivetrain
import com.example.data.ListingType
import com.example.data.PopularCpm2Brands
import com.example.ui.components.CarPhoto
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MintSuccess
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.RacingCrimson
import com.example.ui.viewmodel.CreatePostDraft

private val PresetGarageImages =
  listOf(
    "res:img_car_gt_hero" to "GT-R",
    "res:img_car_drift_jdm" to "JDM Drift",
    "res:img_car_luxury_suv" to "SUV",
    "res:img_car_supercar_amber" to "Supercar",
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreatePostScreen(
  draft: CreatePostDraft,
  onUpdateDraft: ((CreatePostDraft) -> CreatePostDraft) -> Unit,
  onToggleTag: (String) -> Unit,
  onPhotoPicked: (android.net.Uri) -> Unit,
  onPublish: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
      if (uri != null) {
        onPhotoPicked(uri)
      }
    }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
      unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
      focusedBorderColor = RacingCrimson,
      unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    )

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "دابنانی سەیارە و وێنە",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("create_back_button")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
          if (draft.errorMessage != null) {
            Text(
              text = draft.errorMessage,
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }
          Button(
            onClick = onPublish,
            enabled = !draft.isSavingPhoto,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RacingCrimson),
            modifier =
              Modifier.fillMaxWidth().height(54.dp).testTag("publish_car_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Publish,
              contentDescription = null,
              tint = Color.White,
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "بڵاوکردنەوەی پۆست",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
      }
    },
    modifier = modifier.fillMaxSize().imePadding(),
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        contentPadding =
          PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = innerPadding.calculateTopPadding() + 8.dp,
            bottom = innerPadding.calculateBottomPadding() + 24.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      ) {
        // Real Device Photo Picker Card
        item(key = "photo_picker") {
          Column {
            Text(
              text = "وێنەی ئۆتۆمبێل",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(22.dp),
              border = BorderStroke(1.5.dp, RacingCrimson.copy(alpha = 0.6f)),
              color = MaterialTheme.colorScheme.surfaceContainer,
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              modifier =
                Modifier.fillMaxWidth()
                  .aspectRatio(16f / 10f)
                  .clip(RoundedCornerShape(22.dp))
                  .testTag("pick_car_photo_card"),
            ) {
              Box(modifier = Modifier.fillMaxSize()) {
                CarPhoto(
                  imagePath = draft.imagePath,
                  contentDescription = stringResource(R.string.cd_car_photo),
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier =
                    Modifier.fillMaxSize()
                      .background(
                        Brush.verticalGradient(
                          0.25f to Color.Black.copy(alpha = 0.15f),
                          1f to Color.Black.copy(alpha = 0.78f),
                        )
                      )
                )

                if (draft.isSavingPhoto) {
                  CircularProgressIndicator(
                    color = RacingCrimson,
                    modifier = Modifier.align(Alignment.Center),
                  )
                } else {
                  Surface(
                    color = Color(0xCC0B0E14),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.AddAPhoto,
                        contentDescription = null,
                        tint = RacingCrimson,
                        modifier = Modifier.size(20.dp),
                      )
                      Spacer(Modifier.width(8.dp))
                      Text(
                        text =
                          if (draft.isPickedPhoto) "گۆڕینی وێنەی گەلەری"
                          else "هەڵبژاردنی وێنەی سەیارە لە گەلەری",
                        style =
                          MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                      )
                    }
                  }
                }
              }
            }

            Spacer(Modifier.height(10.dp))
            Text(
              text = "یان وێنەیەکی نموونەیی هەڵبژێرە:",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(PresetGarageImages) { (path, label) ->
                val selected = draft.imagePath == path
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  border =
                    BorderStroke(
                      width = if (selected) 2.dp else 1.dp,
                      color =
                        if (selected) RacingCrimson else MaterialTheme.colorScheme.outlineVariant,
                    ),
                  modifier =
                    Modifier.width(92.dp)
                      .height(64.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        onUpdateDraft { it.copy(imagePath = path, isPickedPhoto = false) }
                      },
                ) {
                  Box(modifier = Modifier.fillMaxSize()) {
                    CarPhoto(
                      imagePath = path,
                      contentDescription = label,
                      modifier = Modifier.fillMaxSize(),
                    )
                    if (selected) {
                      Surface(
                        color = RacingCrimson,
                        shape = CircleShape,
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Check,
                          contentDescription = null,
                          tint = Color.White,
                          modifier = Modifier.padding(2.dp),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // Listing Type
        item(key = "listing_type") {
          Column {
            Text(
              text = "جۆری پۆست",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ListingType.entries.forEach { type ->
                val selected = draft.listingType == type
                FilterChip(
                  selected = selected,
                  onClick = { onUpdateDraft { it.copy(listingType = type) } },
                  label = { Text(type.labelKu) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = RacingCrimson,
                      selectedLabelColor = Color.White,
                      containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                  modifier = Modifier.height(48.dp).testTag("draft_type_${type.name}"),
                )
              }
            }
          }
        }

        // Title & Brand
        item(key = "title_brand") {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = draft.title,
              onValueChange = { v -> onUpdateDraft { it.copy(title = v) } },
              label = { Text("ناوی ئۆتۆمبێل (بۆ نموونە: BMW M5 F90)") },
              leadingIcon = {
                Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = RacingCrimson)
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth().testTag("draft_title_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(PopularCpm2Brands) { brand ->
                val selected = draft.brand == brand
                FilterChip(
                  selected = selected,
                  onClick = { onUpdateDraft { it.copy(brand = brand) } },
                  label = { Text(brand) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                      selectedLabelColor = NitroCyan,
                    ),
                  modifier = Modifier.height(48.dp),
                )
              }
            }
          }
        }

        // Price & Currency (hidden for Showcase only)
        if (draft.listingType != ListingType.SHOWCASE) {
          item(key = "price_currency") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = draft.priceInput,
                onValueChange = { v ->
                  onUpdateDraft { it.copy(priceInput = v.filter { ch -> ch.isDigit() }) }
                },
                label = {
                  Text(
                    if (draft.currencyType == CurrencyType.COINS) "نرخ بە کۆین (Coin)"
                    else "نرخ بە پارەی یاری ($)"
                  )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("draft_price_input"),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyType.entries.forEach { currency ->
                  val selected = draft.currencyType == currency
                  FilterChip(
                    selected = selected,
                    onClick = { onUpdateDraft { it.copy(currencyType = currency) } },
                    label = { Text(currency.labelKu) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor =
                          if (currency == CurrencyType.COINS) GoldCoin else MintSuccess,
                        selectedLabelColor = Color.Black,
                      ),
                    modifier = Modifier.height(48.dp),
                  )
                }
              }
            }
          }
        }

        // Specs: HP, NM, Drivetrain
        item(key = "specs") {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "زانیاری بزوێنەر (CPM2 Specs)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedTextField(
                value = draft.horsepowerInput,
                onValueChange = { v ->
                  onUpdateDraft { it.copy(horsepowerInput = v.filter { ch -> ch.isDigit() }) }
                },
                label = { Text("هێز (HP)") },
                leadingIcon = {
                  Icon(Icons.Rounded.Speed, contentDescription = null, tint = GoldCoin)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = draft.torqueInput,
                onValueChange = { v ->
                  onUpdateDraft { it.copy(torqueInput = v.filter { ch -> ch.isDigit() }) }
                },
                label = { Text("تۆرک (NM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Drivetrain.entries.forEach { drive ->
                val selected = draft.drivetrain == drive
                FilterChip(
                  selected = selected,
                  onClick = { onUpdateDraft { it.copy(drivetrain = drive) } },
                  label = { Text(drive.label) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                      selectedLabelColor = NitroCyan,
                    ),
                  modifier = Modifier.height(48.dp),
                )
              }
            }
          }
        }

        // CPM2 Tags
        item(key = "tags") {
          Column {
            Text(
              text = "تایبەتمەندییەکان",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AvailableCpm2Tags.forEach { tag ->
                val selected = tag in draft.selectedTags
                FilterChip(
                  selected = selected,
                  onClick = { onToggleTag(tag) },
                  label = { Text(tag) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = Color.White,
                    ),
                  modifier = Modifier.height(48.dp),
                )
              }
            }
          }
        }

        // Seller Info: Name, CPM2 ID, Phone Number, TikTok!
        item(key = "contact_info") {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.padding(14.dp),
            ) {
              Text(
                text = "زانیاری پەیوەندی (ناسنامە، ڕەقەم، تیکتۆک)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NitroCyan,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                  value = draft.sellerName,
                  onValueChange = { v -> onUpdateDraft { it.copy(sellerName = v) } },
                  label = { Text("ناوت") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  colors = fieldColors,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = draft.sellerGameId,
                  onValueChange = { v -> onUpdateDraft { it.copy(sellerGameId = v.uppercase()) } },
                  label = { Text("CPM2 ID") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  colors = fieldColors,
                  modifier = Modifier.weight(1f),
                )
              }
              OutlinedTextField(
                value = draft.phoneNumber,
                onValueChange = { v ->
                  onUpdateDraft {
                    it.copy(phoneNumber = v.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' })
                  }
                },
                label = { Text("ژمارەی تەلەفۆن (ئارەزوومەندانە)") },
                placeholder = { Text("0750 123 4567") },
                leadingIcon = {
                  Icon(Icons.Rounded.Phone, contentDescription = null, tint = MintSuccess)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("draft_phone_input"),
              )
              OutlinedTextField(
                value = draft.tiktokHandle,
                onValueChange = { v -> onUpdateDraft { it.copy(tiktokHandle = v) } },
                label = { Text("ئەکاونتی تیکتۆک (ئارەزوومەندانە)") },
                placeholder = { Text("@username") },
                leadingIcon = {
                  Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = NitroCyan)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth().testTag("draft_tiktok_input"),
              )
            }
          }
        }

        // Description
        item(key = "description") {
          OutlinedTextField(
            value = draft.description,
            onValueChange = { v -> onUpdateDraft { it.copy(description = v) } },
            label = { Text("تێبینی و وردەکاری زیاتر") },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("draft_description_input"),
          )
        }
      }
    }
  }
}
