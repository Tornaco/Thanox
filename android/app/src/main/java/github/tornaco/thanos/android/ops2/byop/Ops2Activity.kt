@file:OptIn(ExperimentalFoundationApi::class)

package github.tornaco.thanos.android.ops2.byop

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import github.tornaco.android.thanos.module.compose.common.ComposeThemeActivity
import github.tornaco.android.thanos.module.compose.common.theme.TypographyDefaults
import github.tornaco.android.thanos.module.compose.common.widget.StandardSpacer
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxCard
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxMediumAppBarScaffold
import github.tornaco.android.thanos.module.compose.common.widget.TipBody
import github.tornaco.android.thanos.module.compose.common.widget.clickableWithRipple
import github.tornaco.android.thanos.module.compose.common.widget.rememberSearchBarState
import kotlinx.coroutines.flow.distinctUntilChanged


@AndroidEntryPoint
class Ops2Activity : ComposeThemeActivity() {
    companion object {
        @JvmStatic
        fun start(context: Context) {
            val starter = Intent(context, Ops2Activity::class.java)
            context.startActivity(starter)
        }
    }

    @Composable
    override fun Content() {
        val viewModel = hiltViewModel<OpsViewModel>()
        val state by viewModel.state.collectAsState()
        val searchBarState = rememberSearchBarState()

        LaunchedEffect(searchBarState) {
            snapshotFlow { searchBarState.keyword }
                .distinctUntilChanged()
                .collect { viewModel.search(it) }
        }

        BackHandler(searchBarState.showSearchBar) {
            searchBarState.closeSearchBar()
        }

        ThanoxMediumAppBarScaffold(
            title = {
                androidx.compose.material3.Text(
                    text = stringResource(id = github.tornaco.android.thanos.res.R.string.module_ops2_ops_list_title),
                    style = TypographyDefaults.appBarTitleTextStyle()
                )
            },
            onBackPressed = {
                finish()
            },
            searchBarState = searchBarState,
            actions = {
                Ops2SearchAction(searchBarState)
            }
        ) { paddings ->
            LaunchedEffect(viewModel) {
                viewModel.refresh()
            }
            val context = LocalContext.current
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddings)
            ) {
                stickyHeader {
                    ThanoxCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Box(
                                Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                TipBody(stringResource(github.tornaco.android.thanos.res.R.string.new_ops_feature_summary))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Ops2SortDropdown(
                                    sortMode = state.sortMode,
                                    sortReversed = state.sortReversed,
                                    includeStateSort = false,
                                    onChangeMode = { viewModel.setSortMode(it) },
                                    onToggleReverse = { viewModel.toggleSortReverse() }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                androidx.compose.material3.Text(
                                    text = stringResource(
                                        github.tornaco.android.thanos.res.R.string.ops2_result_count,
                                        state.opsItems.size
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (state.opsItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Text(
                                text = stringResource(github.tornaco.android.thanos.res.R.string.ops2_no_result),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                items(state.opsItems) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp)
                            .clickableWithRipple {
                                AppListActivity.start(context, it.code)
                            }
                            .padding(horizontal = 16.dp)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = it.iconRes),
                                contentDescription = it.label,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.66f)
                            )
                            StandardSpacer()
                            Column(verticalArrangement = Arrangement.Center) {
                                androidx.compose.material3.Text(
                                    it.label,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (it.description.isNotBlank()) {
                                    androidx.compose.material3.Text(
                                        it.description,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


    }
}