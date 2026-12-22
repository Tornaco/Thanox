@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterialApi::class,
    ExperimentalLayoutApi::class,
    FlowPreview::class, ExperimentalMaterial3ExpressiveApi::class
)

package now.fortuitous.thanos.sf

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.AppBarRow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anggrayudi.storage.SimpleStorageHelper
import com.elvishew.xlog.XLog
import dagger.hilt.android.AndroidEntryPoint
import github.tornaco.android.thanos.R
import github.tornaco.android.thanos.core.app.ThanosManager
import github.tornaco.android.thanos.core.pm.AppInfo
import github.tornaco.android.thanos.core.pm.PackageSet
import github.tornaco.android.thanos.core.pm.Pkg
import github.tornaco.android.thanos.core.pm.PrebuiltPkgSets.isPrebuiltId
import github.tornaco.android.thanos.module.compose.common.ComposeThemeActivity
import github.tornaco.android.thanos.module.compose.common.LocalSimpleStorageHelper
import github.tornaco.android.thanos.module.compose.common.REQUEST_CODE_EXPORT_SF_APPS
import github.tornaco.android.thanos.module.compose.common.REQUEST_CODE_IMPORT_SF_APPS
import github.tornaco.android.thanos.module.compose.common.widget.AppIcon
import github.tornaco.android.thanos.module.compose.common.widget.CommonSortDialog
import github.tornaco.android.thanos.module.compose.common.widget.DropdownPopUpMenu
import github.tornaco.android.thanos.module.compose.common.widget.Md3ExpPullRefreshIndicator
import github.tornaco.android.thanos.module.compose.common.widget.MenuDialog
import github.tornaco.android.thanos.module.compose.common.widget.MenuDialogItem
import github.tornaco.android.thanos.module.compose.common.widget.MenuItem
import github.tornaco.android.thanos.module.compose.common.widget.SortItem
import github.tornaco.android.thanos.module.compose.common.widget.TextInputDialog
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxAlertDialog
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxMediumAppBarScaffold
import github.tornaco.android.thanos.module.compose.common.widget.TinySpacer
import github.tornaco.android.thanos.module.compose.common.widget.rememberCommonSortState
import github.tornaco.android.thanos.module.compose.common.widget.rememberMenuDialogState
import github.tornaco.android.thanos.module.compose.common.widget.rememberTextInputState
import github.tornaco.android.thanos.module.compose.common.widget.thenIf
import github.tornaco.android.thanos.picker.AppPickerActivity
import github.tornaco.android.thanos.support.subscribe.LVLStateEffects
import github.tornaco.android.thanos.support.subscribe.LVLStateHolder
import github.tornaco.android.thanos.util.ShortcutUtil
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import now.fortuitous.thanos.apps.PackageSetListActivity
import now.fortuitous.thanos.power.ShortcutStubActivity
import now.fortuitous.thanos.power.SmartFreezeSettingsActivity
import now.fortuitous.thanos.pref.AppPreference
import org.orbitmvi.orbit.compose.collectAsState
import java.io.File

@AndroidEntryPoint
class SFActivity : ComposeThemeActivity() {
    private val storageHelper = SimpleStorageHelper(this)

    companion object {
        const val EXTRA_EXPAND_SEARCH = "expand.search"

        @JvmStatic
        fun start(context: Context) {
            val starter = Intent(context, SFActivity::class.java)
            context.startActivity(starter)
        }
    }

    @Composable
    override fun Content() {
        CompositionLocalProvider(LocalSimpleStorageHelper provides storageHelper) {
            SFContent(intent.getBooleanExtra(EXTRA_EXPAND_SEARCH, false)) { finish() }
        }
        FeatureAlert()
        LVLStateEffects()
    }
}

@Composable
private fun SFActivity.FeatureAlert() {
    var showAlert by remember {
        mutableStateOf(
            !AppPreference.isFeatureNoticeAccepted(
                this,
                "sf2"
            )
        )
    }
    var countdown by remember { mutableIntStateOf(10) }
    if (showAlert) {
        ThanoxAlertDialog(onDismissRequest = {}, confirmButton = {
            TextButton(onClick = {
                AppPreference.setFeatureNoticeAccepted(this, "sf2", true)
                showAlert = false
            }, enabled = countdown <= 0) {
                Text("${stringResource(android.R.string.ok)} ${countdown}s")
            }
        }, dismissButton = {
            TextButton(onClick = { finish() }) {
                Text(stringResource(android.R.string.cancel))
            }
        }, title = {
            Text(stringResource(github.tornaco.android.thanos.res.R.string.feature_title_smart_app_freeze))
        }, text = {
            Text(stringResource(github.tornaco.android.thanos.res.R.string.feature_desc_smart_app_freeze))
        })
        LaunchedEffect(Unit) {
            while (countdown > 0) {
                delay(1000)
                countdown--
            }
        }
    }
}

@Composable
fun SFContent(expandSearch: Boolean, back: () -> Unit) {
    val subState by LVLStateHolder.collectAsState()
    val context = LocalContext.current
    val sfVM = hiltViewModel<SFVM>()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(key1 = sfVM) {
        sfVM.bindLifecycle(lifecycle)
    }

    val storageHelper = LocalSimpleStorageHelper.current
    SideEffect {
        storageHelper.onFileCreated = { code, file ->
            if (code == REQUEST_CODE_EXPORT_SF_APPS) {
                sfVM.export(file)
            }
        }

        storageHelper.onFileSelected = { code, files ->
            XLog.d("storageHelper onFileSelected- $files")
            val file = files.firstOrNull()
            file?.let {
                sfVM.import(file)
            } ?: Toast.makeText(context, "Canceled.", Toast.LENGTH_SHORT).show()
        }

    }

    val allSFPkgs by sfVM.allSFPkgs.collectAsState()
    val sfPkgMapping by sfVM.sfPkgMapping.collectAsState()
    val state by sfVM.state.collectAsState()

    val pickPkgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val list =
                    result.data?.getParcelableArrayListExtra<AppInfo>("apps")
                list?.let { sfVM.addApps(it) }
            }
        }
    )

    val searchBarState =
        github.tornaco.android.thanos.module.compose.common.widget.rememberSearchBarState()
    LaunchedEffect(searchBarState) {
        snapshotFlow { searchBarState.keyword }
            .distinctUntilChanged()
            .collect {
                sfVM.search(it)
            }
    }
    LaunchedEffect(Unit) {
        if (expandSearch) {
            delay(500)
            searchBarState.showSearchBar()
        }
    }

    val installTitle =
        stringResource(github.tornaco.android.thanos.res.R.string.menu_title_create_shortcut_apk)
    val installStubApkDialog = rememberMenuDialogState<File>(
        title = { installTitle },
        message = null,
        menuItems = listOf(
            MenuDialogItem(id = "install", title = "Install"),
            MenuDialogItem(id = "silent_install", title = "Silent Install"),
        )
    ) { file, id ->
        file?.let { sfVM.requestInstallStubApk(it, id == "silent_install") }
    }
    MenuDialog(installStubApkDialog)


    LaunchedEffect(Unit) {
        sfVM.stubApkEffect.collectLatest {
            when (it) {
                is StubApkEffect.ApkCreated -> {
                    installStubApkDialog.show(it.path)
                }
            }
        }
    }

    BackHandler(searchBarState.showSearchBar) {
        searchBarState.closeSearchBar()
    }

    val pkgSets by sfVM.pkgSets.collectAsState()
    val selectedPkgSet by sfVM.selectedPkgSetId.collectAsState()

    val apps = sfPkgMapping

    ThanoxMediumAppBarScaffold(
        title = {
            AnimatedVisibility(state.isEditingMode) {
                Text(
                    text = stringResource(
                        id = github.tornaco.android.thanos.res.R.string.apps_count,
                        state.selectedApps.size.toString()
                    )
                )
            }
        },
        onBackPressed = {
            if (state.isEditingMode) {
                sfVM.finishEdit()
            } else back()
        },
        searchBarState = searchBarState,
        floatingActionButton = {
            FloatingActionButton(onClick = {
                sfVM.freeze()
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_snowflake_line),
                    contentDescription = "Freeze"
                )
            }
        },
        bottomBar = {
            BottomToolbar(
                state = state,
                subState = subState,
                pkgSets = pkgSets,
                sfVM = sfVM,
                selectedPkgSet = selectedPkgSet.orEmpty(),
            )
        },
        actions = {
            AnimatedVisibility(visible = !state.isEditingMode) {
                val maxItemCount = 3
                val settingsLabel =
                    stringResource(github.tornaco.android.thanos.res.R.string.nav_title_settings)
                val importLabel =
                    stringResource(github.tornaco.android.thanos.res.R.string.menu_title_smart_app_freeze_import_package_list)

                AppBarRow(maxItemCount = maxItemCount, overflowIndicator = {
                    IconButton(onClick = { it.show() }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More"
                        )
                    }
                }) {
                    clickableItem(onClick = {
                        searchBarState.showSearchBar()
                        sfVM.finishEdit()
                    }, icon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search"
                        )
                    }, label = "Search")

                    clickableItem(onClick = {
                        if (allSFPkgs.size > 3 && !subState.isSubscribed) {
                            LVLStateHolder.fab()
                        } else {
                            val exclude: ArrayList<Pkg> =
                                ArrayList(allSFPkgs.map { Pkg.fromAppInfo(it) })
                            pickPkgLauncher.launch(AppPickerActivity.getIntent(context, exclude))
                        }
                    }, icon = {
                        Icon(
                            painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_add_fill),
                            contentDescription = "Add"
                        )
                    }, label = "Add")

                    clickableItem(
                        onClick = {
                            if (subState.isSubscribed) {
                                storageHelper.openFilePicker(
                                    requestCode = REQUEST_CODE_IMPORT_SF_APPS,
                                    allowMultiple = false,
                                    initialPath = null,
                                    "application/json"
                                )
                            } else {
                                LVLStateHolder.fab()
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_file_download_fill),
                                contentDescription = "Import"
                            )
                        },
                        label = importLabel
                    )

                    clickableItem(
                        onClick = {
                            SmartFreezeSettingsActivity.start(context)
                        },
                        icon = {
                            Icon(
                                painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_settings_2_line),
                                contentDescription = "Settings"
                            )
                        },
                        label = settingsLabel
                    )
                }
            }
        }) { paddingValues ->
        val refreshing = state.isSFLoading
        val refreshState = rememberPullRefreshState(refreshing, onRefresh = {
            sfVM.refresh()
        })
        Box(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(refreshState)
        ) {
            BackHandler(state.isEditingMode) {
                sfVM.finishEdit()
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(80.dp),
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 64.dp)
            ) {
                items(apps, key = {
                    it.pkgName + it.versionName + it.state + it.userId
                }) {
                    val isSelected = state.selectedApps.contains(Pkg.fromAppInfo(it))
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .thenIf(
                                Modifier.background(MaterialTheme.colorScheme.secondaryContainer),
                                isSelected
                            )
                            .combinedClickable(
                                onClick = {
                                    if (state.isEditingMode) {
                                        sfVM.toggleSelectApp(it)
                                    } else {
                                        sfVM.launchApp(
                                            Pkg.newPkg(it.pkgName, it.userId)
                                        )
                                    }
                                }, onLongClick = {
                                    if (state.isEditingMode) {
                                        sfVM.finishEdit()
                                    } else {
                                        sfVM.startEdit()
                                        sfVM.toggleSelectApp(it)
                                    }
                                })
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AppIcon(modifier = Modifier.size(50.dp), appInfo = it)
                        Text(
                            text = it.appLabel,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }

            Md3ExpPullRefreshIndicator(
                refreshing = refreshing,
                state = refreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun BottomToolbar(
    state: SFState,
    subState: LVLStateHolder.State,
    pkgSets: List<PackageSet>,
    sfVM: SFVM,
    selectedPkgSet: String,
) {
    val context = LocalContext.current
    val inputDialogState = rememberTextInputState(
        title = stringResource(id = github.tornaco.android.thanos.res.R.string.title_package_sets),
        message = null
    ) {
        sfVM.addPkgSet(it)
    }
    TextInputDialog(state = inputDialogState)

    AnimatedContent(state.isEditingMode) { isEdit ->
        if (isEdit) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                IconButton(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    onClick = {
                        sfVM.selectAll()
                    }
                ) {
                    Icon(Icons.Filled.SelectAll, contentDescription = null)
                }
                IconButton(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    onClick = {
                        sfVM.unselectAll()
                    }
                ) {
                    Icon(Icons.Filled.ClearAll, contentDescription = null)
                }


                if (state.selectedApps.size == 1) {
                    val appInfo =
                        ThanosManager.from(context).pkgManager.getAppInfo(state.selectedApps.first())
                    CreateShortcutButtons(state, subState, appInfo, sfVM)
                    TinySpacer()
                }

                Button(onClick = {
                    sfVM.removeSelectedAppsFromSF()
                }) {
                    Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.remove_from_sf))
                }
                if (!selectedPkgSet.isPrebuiltId()) {
                    TinySpacer()
                    Button(onClick = {
                        sfVM.removeSelectedAppsFromPkgSet()
                    }) {
                        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.remove_from_pkg_set))
                    }
                }
                TinySpacer()
                Box(modifier = Modifier) {
                    val pkgSetMenu = remember {
                        mutableStateOf(false)
                    }
                    DropdownPopUpMenu(
                        pkgSetMenu,
                        items = pkgSets.filterNot { it.isPrebuilt }.map {
                            MenuItem(
                                it.id,
                                it.label,
                                github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_folder_line
                            )
                        }
                    ) {
                        sfVM.addSelectedAppsToPkgSet(it.id)
                    }
                    Button(onClick = {
                        pkgSetMenu.value = true
                    }) {
                        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.add_to_pkg_set))
                    }
                }
                TinySpacer()

                Button(onClick = {
                    sfVM.freezeSelectedApps()
                }) {
                    Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.freeze))
                }
                TinySpacer()
                Button(onClick = {
                    sfVM.tempUnFreezeSelectedApps()
                }) {
                    Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.temp_unfreeze))
                }

                val storageHelper = LocalSimpleStorageHelper.current
                Button(onClick = {
                    if (subState.isSubscribed) {
                        storageHelper.createFile(
                            mimeType = "application/json",
                            fileName = autoGenExportJsonFileName() + ".json",
                            requestCode = REQUEST_CODE_EXPORT_SF_APPS
                        )
                    } else {
                        LVLStateHolder.fab()
                    }
                }) {
                    Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.menu_title_smart_app_freeze_export_package_list))
                }
            }
        } else {
            val updatedSets by rememberUpdatedState(pkgSets)
            val sortDialogState = rememberCommonSortState {
                sfVM.applySort(it)
            }
            CommonSortDialog(
                state = sortDialogState,
                items = updatedSets.mapIndexed { i, x ->
                    SortItem(index = i, title = x.label)
                })

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                updatedSets.forEachIndexed { index, pkgSet ->
                    val updatedSet by rememberUpdatedState(pkgSet)
                    OutlinedToggleButton(
                        checked = selectedPkgSet == updatedSet.id,
                        onCheckedChange = {
                            if (it) {
                                sfVM.selectPkgSet(pkgSet)
                            }
                        },
                        modifier = Modifier
                            .padding(start = 2.dp),
                        shapes =
                            when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                updatedSets.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            }
                    ) {
                        Text(updatedSet.label)
                    }
                }


                Box(modifier = Modifier) {
                    val bottomToolMenu = remember {
                        mutableStateOf(false)
                    }
                    DropdownPopUpMenu(
                        bottomToolMenu,
                        items = listOf(
                            MenuItem(
                                "pkgSet",
                                stringResource(github.tornaco.android.thanos.res.R.string.title_package_sets),
                                github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_folder_line
                            ),
                            MenuItem(
                                "addSet",
                                stringResource(github.tornaco.android.thanos.res.R.string.title_package_add_set),
                                github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_add_fill
                            ),
                            MenuItem(
                                "sort",
                                stringResource(github.tornaco.android.thanos.res.R.string.sort),
                                github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_sort_asc
                            )
                        )
                    ) {
                        if (it.id == "pkgSet") {
                            PackageSetListActivity.start(context)
                        } else if (it.id == "addSet") {
                            if (subState.isSubscribed) {
                                inputDialogState.show()
                            } else {
                                LVLStateHolder.fab()
                            }
                        } else if (it.id == "sort") {
                            if (subState.isSubscribed) {
                                sortDialogState.show()
                            } else {
                                LVLStateHolder.fab()
                            }
                        }
                    }
                    IconButton(onClick = {
                        bottomToolMenu.value = true
                    }) {
                        Icon(
                            painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_more_2_fill),
                            contentDescription = "Sort"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateShortcutButtons(
    state: SFState,
    subState: LVLStateHolder.State,
    appInfo: AppInfo,
    vm: SFVM
) {
    val context = LocalContext.current
    Button(onClick = {
        ShortcutUtil.addShortcut(context, appInfo) {
            ShortcutStubActivity.createIntent(
                context,
                appInfo.pkgName,
                appInfo.userId
            )
        }
    }) {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.create_shortcut))
    }
    TinySpacer()

    // APK
    val stubApkCreateInfoDialog =
        rememberTextInputState(title = stringResource(github.tornaco.android.thanos.res.R.string.menu_title_create_shortcut_apk)) {
            vm.createShortcutStubApk(appInfo, it, appInfo.versionName, appInfo.versionCode)
        }
    TextInputDialog(stubApkCreateInfoDialog)
    Button(onClick = {
        if (subState.isSubscribed) {
            stubApkCreateInfoDialog.show(initialValue = appInfo.appLabel)
        } else {
            LVLStateHolder.fab()
        }
    }) {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.menu_title_create_shortcut_apk))
    }
}