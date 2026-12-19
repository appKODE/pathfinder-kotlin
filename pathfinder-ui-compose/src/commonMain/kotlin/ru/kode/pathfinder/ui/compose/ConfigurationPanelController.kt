package ru.kode.pathfinder.ui.compose

import androidx.compose.runtime.Composable
import ru.kode.pathfinder.Store
import ru.kode.pathfinder.ui.compose.screen.urllist.UrlListUi

class ConfigurationPanelController(private val store: Store) {
  @Composable
  fun Content() {
    UrlListUi(store)
  }
}
