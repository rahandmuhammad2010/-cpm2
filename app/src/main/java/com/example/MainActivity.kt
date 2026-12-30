package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CarRepository
import com.example.data.Cpm2Database
import com.example.ui.Cpm2App
import com.example.ui.theme.Cpm2Theme
import com.example.ui.viewmodel.Cpm2ViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    val database = Cpm2Database.getInstance(applicationContext)
    val repository = CarRepository(database.cpm2Dao(), applicationContext)

    setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Cpm2Theme(darkTheme = true) {
          val viewModel: Cpm2ViewModel = viewModel(factory = Cpm2ViewModel.factory(repository))
          Cpm2App(viewModel = viewModel)
        }
      }
    }
  }
}
