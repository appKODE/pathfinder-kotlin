package ru.kode.pathfinder.android.ui.compose

import androidx.compose.runtime.Composable
import ru.kode.pathfinder.Store
import ru.kode.pathfinder.android.ui.compose.screen.urllist.UrlListUi

class ConfigurationPanelController(private val store: Store) {
  @Composable
  fun Content() {
    UrlListUi(store)
  }
}
