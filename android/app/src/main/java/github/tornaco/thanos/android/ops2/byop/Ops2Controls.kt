package github.tornaco.thanos.android.ops2.byop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import github.tornaco.android.thanos.core.ops.PermState
import github.tornaco.android.thanos.module.compose.common.widget.SearchBarState
import github.tornaco.android.thanos.res.R

enum class Ops2SortMode {
    DEFAULT,
    NAME,
    STATE
}

enum class Ops2StateFilter {
    ALL,
    ALLOWED,
    ASK,
    DENIED,
    IGNORED
}

fun PermState.matchesOps2Filter(filter: Ops2StateFilter): Boolean {
    return when (filter) {
        Ops2StateFilter.ALL -> true
        Ops2StateFilter.ALLOWED ->
            this == PermState.ALLOW_ALWAYS || this == PermState.ALLOW_FOREGROUND_ONLY

        Ops2StateFilter.ASK ->
            this == PermState.ASK || this == PermState.NOT_SET ||
                this == PermState.DEFAULT || this == PermState.UNKNOWN

        Ops2StateFilter.DENIED -> this == PermState.DENY
        Ops2StateFilter.IGNORED -> this == PermState.IGNORE
    }
}

@Composable
fun Ops2StateFilter.displayLabel(): String {
    return when (this) {
        Ops2StateFilter.ALL -> stringResource(R.string.ops2_filter_all)
        Ops2StateFilter.ALLOWED -> stringResource(R.string.ops2_filter_allowed)
        Ops2StateFilter.ASK -> stringResource(R.string.ops2_filter_ask)
        Ops2StateFilter.DENIED -> stringResource(R.string.ops2_filter_denied)
        Ops2StateFilter.IGNORED -> stringResource(R.string.ops2_filter_ignored)
    }
}

@Composable
fun Ops2SortMode.displayLabel(): String {
    return when (this) {
        Ops2SortMode.DEFAULT -> stringResource(R.string.ops2_sort_default)
        Ops2SortMode.NAME -> stringResource(R.string.ops2_sort_name)
        Ops2SortMode.STATE -> stringResource(R.string.ops2_sort_state)
    }
}

private data class Ops2DropdownOption(val id: String, val label: String)

@Composable
private fun Ops2DropdownButton(
    label: String,
    options: List<Ops2DropdownOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    leadingIcon: ImageVector = Icons.Filled.FilterAlt,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        FilledTonalButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                maxLines = 1,
                style = MaterialTheme.typography.labelLarge
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option.label) },
                    leadingIcon = {
                        if (option.id == selectedId) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option.id)
                    }
                )
            }
        }
    }
}

@Composable
fun Ops2StateFilterDropdown(
    selected: Ops2StateFilter,
    onSelect: (Ops2StateFilter) -> Unit
) {
    Ops2DropdownButton(
        label = selected.displayLabel(),
        options = Ops2StateFilter.entries.map { Ops2DropdownOption(it.name, it.displayLabel()) },
        selectedId = selected.name,
        onSelect = { onSelect(Ops2StateFilter.valueOf(it)) }
    )
}

@Composable
fun Ops2SortDropdown(
    sortMode: Ops2SortMode,
    sortReversed: Boolean,
    includeStateSort: Boolean = true,
    onChangeMode: (Ops2SortMode) -> Unit,
    onToggleReverse: () -> Unit
) {
    val options = buildList {
        add(Ops2DropdownOption(Ops2SortMode.DEFAULT.name, Ops2SortMode.DEFAULT.displayLabel()))
        add(Ops2DropdownOption(Ops2SortMode.NAME.name, Ops2SortMode.NAME.displayLabel()))
        if (includeStateSort) {
            add(Ops2DropdownOption(Ops2SortMode.STATE.name, Ops2SortMode.STATE.displayLabel()))
        }
        add(Ops2DropdownOption("REVERSE", stringResource(R.string.ops2_sort_reverse)))
    }
    Ops2DropdownButton(
        label = sortMode.displayLabel() + if (sortReversed) " ↓" else "",
        options = options,
        selectedId = sortMode.name,
        onSelect = { id ->
            if (id == "REVERSE") {
                onToggleReverse()
            } else {
                onChangeMode(Ops2SortMode.valueOf(id))
            }
        },
        leadingIcon = Icons.Filled.Sort
    )
}

@Composable
fun Ops2SearchAction(searchBarState: SearchBarState) {
    if (!searchBarState.showSearchBar) {
        IconButton(onClick = { searchBarState.showSearchBar() }) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = stringResource(R.string.ops2_search)
            )
        }
    }
}
