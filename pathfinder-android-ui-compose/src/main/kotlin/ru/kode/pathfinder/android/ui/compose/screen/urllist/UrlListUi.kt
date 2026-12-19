package ru.kode.pathfinder.android.ui.compose.screen.urllist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.RadioButton
import androidx.compose.material.Text
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ru.kode.pathfinder.Environment
import ru.kode.pathfinder.EnvironmentFallbackConfiguration
import ru.kode.pathfinder.EnvironmentId
import ru.kode.pathfinder.Store
import ru.kode.pathfinder.UrlConfiguration
import ru.kode.pathfinder.android.ui.compose.screen.urllist.component.PathVariableEditor
import ru.kode.pathfinder.android.ui.compose.screen.urllist.component.QueryParameterEditor
import ru.kode.pathfinder.android.ui.compose.screen.urllist.component.UrlListItem
import ru.kode.pathfinder.ui.PathVariableEditorProps
import ru.kode.pathfinder.ui.QueryParameterEditorProps
import ru.kode.pathfinder.ui.Texts
import ru.kode.pathfinder.ui.UrlListModel
import ru.kode.pathfinder.ui.ViewState

@Composable
internal fun UrlListUi(store: Store) {
  val scope = rememberCoroutineScope()
  val model = remember(store) { UrlListModel(store, scope) }
  val state by model.state.collectAsState()
  val content = state.content ?: return
  ModalBottomSheetScaffold(contentState = content, model) {
    Column(
      modifier = Modifier
        .navigationBarsPadding()
        .imePadding(),
    ) {
      Spacer(modifier = Modifier.height(16.dp))
      ActiveEnvironmentHeader(content, model)
      Spacer(modifier = Modifier.height(16.dp))
      Divider()
      UrlList(content.urls, content.activeEnvironment.additionalBaseUrls, content.fallbacks, model)
      content.showPathVariableEditor?.let { PathVariableEditorDialog(props = it, model) }
      content.showQueryParameterEditor?.let { QueryParameterEditorDialog(props = it, model) }
    }
  }
}

@Composable
private fun PathVariableEditorDialog(props: PathVariableEditorProps, model: UrlListModel) {
  val editorState = remember { props.variables.toMutableStateList() }
  Dialog(onDismissRequest = model::dismissPathVariableEditor) {
    PathVariableEditor(
      props = props.copy(variables = editorState),
      onValueChange = { index, value ->
        editorState[index] = editorState[index].copy(value = value)
      },
      onConfirm = { model.savePathVariables(editorState) },
      onDismiss = model::dismissPathVariableEditor,
    )
  }
}

@Composable
private fun QueryParameterEditorDialog(props: QueryParameterEditorProps, model: UrlListModel) {
  val editorState = remember { props.parameters.toMutableStateList() }
  Dialog(onDismissRequest = model::dismissQueryParameterEditor) {
    QueryParameterEditor(
      props = props.copy(parameters = editorState),
      onValueChange = { index, value ->
        editorState[index] = editorState[index].copy(value = value)
      },
      onConfirm = { model.saveQueryParameters(editorState) },
      onDismiss = model::dismissQueryParameterEditor,
    )
  }
}

@Composable
private fun ActiveEnvironmentHeader(state: ViewState.Content, model: UrlListModel) {
  Column(
    modifier = Modifier
  ) {
    Text(
      modifier = Modifier.padding(horizontal = 24.dp),
      style = MaterialTheme.typography.subtitle1,
      text = Texts.ACTIVE_ENVIRONMENT,
    )
    Row(
      modifier = Modifier
        .padding(start = 24.dp, end = 24.dp)
        .fillMaxWidth(),
      verticalAlignment = CenterVertically,
    ) {
      Text(
        modifier = Modifier.weight(1f),
        style = MaterialTheme.typography.h4,
        text = state.activeEnvironment.name,
      )
      Spacer(modifier = Modifier.width(16.dp))
      Button(onClick = model::changeEnvironment) {
        Text(
          modifier = Modifier,
          style = MaterialTheme.typography.button,
          text = Texts.CHANGE,
        )
      }
    }
  }
}

@Composable
private fun UrlList(
  urls: List<UrlConfiguration>,
  additionalBaseUrls: Map<String, String>,
  fallbacks: List<EnvironmentFallbackConfiguration>,
  model: UrlListModel,
) {
  val expandedIds = remember { mutableStateListOf<UrlConfiguration.Id>() }
  LazyColumn {
    if (fallbacks.isNotEmpty()) {
      item { Fallbacks(fallbacks) }
    }
    itemsIndexed(urls, key = { _, item -> item.id.value }) { index, item ->
      if (index != 0) {
        Divider()
      }
      UrlListItem(
        props = item,
        host = Texts.host(item, additionalBaseUrls),
        isExpanded = expandedIds.contains(item.id),
        onClick = {
          if (expandedIds.contains(item.id)) {
            expandedIds.remove(item.id)
          } else {
            expandedIds.add(item.id)
          }
        },
        onEditPathVariablesClick = {
          model.editPathVariables(item.id)
        },
        onEditQueryParametersClick = {
          model.editQueryParameters(item.id)
        }
      )
    }
  }
}

@Composable
private fun Fallbacks(fallbacks: List<EnvironmentFallbackConfiguration>) {
  Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
    Text(
      style = MaterialTheme.typography.subtitle1,
      text = Texts.FALLBACKS,
    )
    fallbacks.forEach { fallback ->
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        style = MaterialTheme.typography.body2,
        text = Texts.fallbackTitle(fallback),
      )
      Text(style = MaterialTheme.typography.caption, text = Texts.fallbackBaseUrls(fallback))
    }
  }
  Divider()
}

@ExperimentalMaterialApi
@Composable
private fun ModalBottomSheetScaffold(
  contentState: ViewState.Content,
  model: UrlListModel,
  content: @Composable () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(
    initialValue = ModalBottomSheetValue.Hidden,
    skipHalfExpanded = true,
    confirmValueChange = { sheetValue ->
      if (sheetValue == ModalBottomSheetValue.Hidden) {
        model.dismissActiveEnvSelector()
      }
      false
    }
  )
  LaunchedEffect(contentState.showActiveEnvSelector) {
    if (contentState.showActiveEnvSelector != null) {
      sheetState.show()
    } else {
      sheetState.hide()
    }
  }
  ModalBottomSheetLayout(
    sheetState = sheetState,
    sheetContent = { ModalSheetContent(contentState, model) },
    content = content
  )
}

@Composable
private fun ModalSheetContent(state: ViewState.Content, model: UrlListModel) {
  val environments = state.showActiveEnvSelector
  if (environments != null) {
    ActiveEnvSelector(
      environments,
      selectedEnvironmentId = state.activeEnvironment.id,
      model
    )
  } else {
    Spacer(modifier = Modifier.height(48.dp))
  }
}

@Composable
private fun ActiveEnvSelector(
  environments: List<Environment>,
  selectedEnvironmentId: EnvironmentId,
  model: UrlListModel,
) {
  Column(
    modifier = Modifier
      .navigationBarsPadding()
      .imePadding()
  ) {
    Text(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
      style = MaterialTheme.typography.h6,
      text = Texts.SELECT_ENVIRONMENT_TITLE,
    )
    environments.forEach { item ->
      Row(
        modifier = Modifier
          .clickable(onClick = { model.setActiveEnvironment(item.id) })
          .heightIn(min = 48.dp)
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        verticalAlignment = CenterVertically
      ) {
        RadioButton(selected = item.id == selectedEnvironmentId, onClick = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          style = MaterialTheme.typography.body1,
          text = item.name,
        )
      }
    }
    Spacer(modifier = Modifier.height(24.dp))
  }
}
