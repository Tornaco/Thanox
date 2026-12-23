/*
 * (C) Copyright 2022 Thanox
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */


@file:OptIn(ExperimentalMaterial3Api::class)

package now.fortuitous.thanos.main

import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import github.tornaco.android.thanos.R
import github.tornaco.android.thanos.main.launchSubscribeActivity
import github.tornaco.android.thanos.module.compose.common.infra.Pref
import github.tornaco.android.thanos.module.compose.common.requireActivity
import github.tornaco.android.thanos.module.compose.common.theme.LocalThanoxColorSchema
import github.tornaco.android.thanos.module.compose.common.theme.ThemeSettings
import github.tornaco.android.thanos.module.compose.common.theme.cardCornerSize
import github.tornaco.android.thanos.module.compose.common.widget.AnimatedTextContainer
import github.tornaco.android.thanos.module.compose.common.widget.AutoResizeText
import github.tornaco.android.thanos.module.compose.common.widget.ClickableBadge
import github.tornaco.android.thanos.module.compose.common.widget.FontSizeRange
import github.tornaco.android.thanos.module.compose.common.widget.Md3ExpPullRefreshIndicator
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxAlertDialog
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxMediumAppBarScaffold
import github.tornaco.android.thanos.module.compose.common.widget.TinySpacer
import github.tornaco.android.thanos.module.compose.common.widget.rememberThanoxBottomSheetState
import github.tornaco.android.thanos.module.compose.common.widget.toAnnotatedString
import github.tornaco.android.thanos.support.FeatureAccessDialog
import github.tornaco.android.thanos.support.FeatureGrid
import github.tornaco.android.thanos.support.clickableWithRippleBorderless
import github.tornaco.android.thanos.support.main.NavCpuMemCard
import github.tornaco.android.thanos.support.main.NavRunningAppsCard
import github.tornaco.android.thanos.support.subscribe.LVLStateHolder
import kotlinx.coroutines.delay
import now.fortuitous.thanos.main.navbar.FloatingBottomBar
import now.fortuitous.thanos.main.navbar.FloatingBottomBarItem
import now.fortuitous.thanos.settings.v2.SettingsScreen
import org.orbitmvi.orbit.compose.collectAsState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import util.AssetUtils

@Composable
@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
fun NavScreen() {
    val viewModel = hiltViewModel<NavViewModel2>(LocalContext.current.requireActivity())
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    viewModel.bindLifecycle(lifecycle)
    val state by viewModel.state.collectAsState()
    val activity = LocalContext.current.requireActivity()

    LaunchedEffect(state) {
        if (state.activeStatus == ActiveStatus.RebootNeeded && NeedToRestartActivity.Starter.FORCE_RESTART) {
            NeedToRestartActivity.Starter.start(activity)
        }
    }

    var isShowRebootConfirmationDialog by remember {
        mutableStateOf(false)
    }
    var isShowActiveDialog by remember {
        mutableStateOf(false)
    }
    var isShowFrameworkErrorDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(viewModel) {
        viewModel.loadCoreStatus()
        viewModel.loadFeatures()
        viewModel.loadAppStatus()
        viewModel.loadHeaderStatus()
        viewModel.autoRefresh()
    }

    val subState by LVLStateHolder.collectAsState()

    // 底部导航：0=首页，1=设置。
    var selectedTab by remember { mutableIntStateOf(0) }

    // liquid glass 底栏需要采样其后方的内容层；不支持 RuntimeShader 时降级为纯色。
    val blurEnabled = isRuntimeShaderSupported()
    val backdrop = rememberLayerBackdrop(backgroundColor = MaterialTheme.colorScheme.surface)

    Box(modifier = Modifier.fillMaxSize()) {
        // 内容层：首页与设置均保活，切换 tab 时只改显隐、不销毁重建，避免卡顿。
        // 该层同时作为毛玻璃底栏的采样源。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (blurEnabled) Modifier.layerBackdrop(backdrop) else Modifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (selectedTab == 0) 1f else 0f)
                    .alpha(if (selectedTab == 0) 1f else 0f)
            ) {
                HomeTab(
                    state = state,
                    subState = subState,
                    activity = activity,
                    viewModel = viewModel,
                    isShowRebootConfirmationDialog = isShowRebootConfirmationDialog,
                    onShowRebootConfirmation = { isShowRebootConfirmationDialog = it },
                    isShowActiveDialog = isShowActiveDialog,
                    onShowActive = { isShowActiveDialog = it },
                    isShowFrameworkErrorDialog = isShowFrameworkErrorDialog,
                    onShowFrameworkError = { isShowFrameworkErrorDialog = it }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(if (selectedTab == 1) 1f else 0f)
                    .alpha(if (selectedTab == 1) 1f else 0f)
            ) {
                SettingsScreen(bottomContentPadding = 88.dp)
            }
        }

        // 悬浮毛玻璃底栏。
        FloatingBottomNavBar(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            selectedIndex = selectedTab,
            onSelected = { selectedTab = it },
            backdrop = backdrop,
            blurEnabled = blurEnabled
        )
    }
}

@Composable
private fun FloatingBottomNavBar(
    modifier: Modifier,
    selectedIndex: Int,
    onSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    blurEnabled: Boolean,
) {
    FloatingBottomBar(
        modifier = modifier,
        selectedIndex = selectedIndex,
        onSelected = onSelected,
        backdrop = backdrop,
        tabsCount = 2,
        isBlurEnabled = blurEnabled,
    ) { activateTab ->
        FloatingBottomBarItem(
            selected = selectedIndex == 0,
            onClick = { activateTab(0) },
        ) {
            Icon(
                painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_home_5_fill),
                contentDescription = null
            )
            Text(text = stringResource(id = R.string.nav_tab_home), fontSize = 11.sp, maxLines = 1)
        }
        FloatingBottomBarItem(
            selected = selectedIndex == 1,
            onClick = { activateTab(1) },
        ) {
            Icon(
                painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_settings_6_fill),
                contentDescription = null
            )
            Text(text = stringResource(id = R.string.nav_tab_settings), fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
@OptIn(androidx.compose.material.ExperimentalMaterialApi::class)
private fun HomeTab(
    state: NavState,
    subState: LVLStateHolder.State,
    activity: android.app.Activity,
    viewModel: NavViewModel2,
    isShowRebootConfirmationDialog: Boolean,
    onShowRebootConfirmation: (Boolean) -> Unit,
    isShowActiveDialog: Boolean,
    onShowActive: (Boolean) -> Unit,
    isShowFrameworkErrorDialog: Boolean,
    onShowFrameworkError: (Boolean) -> Unit,
) {
    ThanoxMediumAppBarScaffold(
        title = {
            Row(verticalAlignment = CenterVertically) {
                Text(stringResource(id = R.string.app_name_thanox))
                TinySpacer()
                AppBarBadges(
                    state = state,
                    subState = subState,
                    onInactiveClick = { onShowActive(true) },
                    onNeedRestartClick = { NeedToRestartActivity.Starter.start(activity) },
                    onTryingAppClick = { launchSubscribeActivity(activity) {} },
                    onFrameworkErrorClick = { onShowFrameworkError(true) })
            }
        },
        actions = {
            Row(modifier = Modifier, verticalAlignment = CenterVertically) {
                IconButton(onClick = { onShowRebootConfirmation(true) }) {
                    Icon(
                        painter = painterResource(id = github.tornaco.android.thanos.icon.remix.R.drawable.ic_remix_restart_fill),
                        contentDescription = "Reboot"
                    )
                }
            }
        },
        // 首页顶部栏颜色固定，不随上滑滚动变化。
        fixedTopBarColor = true
    ) { contentPadding ->
        val subscribeDialogState = rememberThanoxBottomSheetState()
        FeatureAccessDialog(subscribeDialogState)

        val pullRefreshState =
            rememberPullRefreshState(state.isLoading, { viewModel.refresh() })
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .pullRefresh(pullRefreshState),
        ) {
            NavContent(
                contentPadding = PaddingValues(0.dp),
                state = state,
                onFeatureItemClick = {
                    PrebuiltFeatureLauncher(activity) {}.launch(it.id)
                },
                onHeaderClick = {
                    viewModel.headerClick(activity)
                },
                createShortcut = {
                    PrebuiltFeatureShortcutActivity.ShortcutHelper.addShortcut(
                        activity,
                        it
                    )
                })

            if (isShowRebootConfirmationDialog) {
                RestartDeviceConfirmationDialog(onRebootConfirmed = {
                    onShowRebootConfirmation(false)
                    viewModel.rebootDevice()
                }, onDismissRequest = { onShowRebootConfirmation(false) })
            }
            if (isShowActiveDialog) {
                ActiveDialog(onDismissRequest = { onShowActive(false) })
            }
            if (isShowFrameworkErrorDialog) {
                FrameworkErrorDialog(onDismissRequest = { onShowFrameworkError(false) })
            }
            if (state.showPrivacyStatement) {
                PrivacyStatementDialog(onDismissRequest = {
                    viewModel.privacyStatementAccepted()
                })
            }
            if (state.showFirstRunTips) {
                FirstRunDialog(
                    onAccept = { viewModel.firstRunTipNoticed() },
                    onDeny = { activity.finish() })
            }
            if (state.patchSources.size > 1) {
                MultiplePatchDialog(patchSources = state.patchSources, onDismissRequest = {
                    activity.finish()
                })
            }

            if (state.isAndroidVersionTooLow) {
                AndroidVersionNotSupportedDialog {
                    viewModel.androidVersionTooLowAccepted()
                }
            }

            Md3ExpPullRefreshIndicator(
                state.isLoading,
                pullRefreshState,
                Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun AppBarBadges(
    state: NavState,
    subState: LVLStateHolder.State,
    onInactiveClick: () -> Unit,
    onNeedRestartClick: () -> Unit,
    onTryingAppClick: () -> Unit,
    onFrameworkErrorClick: () -> Unit,
) {
    if (state.activeStatus == ActiveStatus.InActive) {
        ClickableBadge(text = stringResource(id = github.tornaco.android.thanos.res.R.string.status_not_active)) {
            onInactiveClick()
        }
    }
    if (state.activeStatus == ActiveStatus.RebootNeeded) {
        ClickableBadge(text = stringResource(id = github.tornaco.android.thanos.res.R.string.status_need_reboot)) {
            onNeedRestartClick()
        }
    }
    if (state.hasFrameworkError && false) {
        ClickableBadge(text = stringResource(id = github.tornaco.android.thanos.res.R.string.badge_framework_err)) {
            onFrameworkErrorClick()
        }
    }
    if (!subState.isSubscribed) {
        ClickableBadge(text = stringResource(id = github.tornaco.android.thanos.res.R.string.badge_trying_app)) {
            onTryingAppClick()
        }
    }
}

@Composable
private fun NavContent(
    contentPadding: PaddingValues,
    state: NavState,
    onHeaderClick: () -> Unit,
    onFeatureItemClick: (FeatureItem) -> Unit,
    createShortcut: (FeatureItem) -> Unit,
) {
    val featureMap = state.features.associateBy { it.key }
    Column(
        modifier = Modifier
            .padding(contentPadding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        state.sectionOrder.forEach { sectionKey ->
            when (sectionKey) {
                PrebuiltFeatures.SECTION_KEY_CPU_MEM -> {
                    NavCpuMemCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(top = 16.dp),
                        headerInfo = state.statusHeaderInfo,
                        onHeaderClick = onHeaderClick
                    )
                }
                PrebuiltFeatures.SECTION_KEY_RUNNING -> {
                    NavRunningAppsCard(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(top = 12.dp),
                        headerInfo = state.statusHeaderInfo,
                        onHeaderClick = onHeaderClick
                    )
                }
                else -> {
                    featureMap[sectionKey]?.let { group ->
                        FeatureGroup(group, onFeatureItemClick, createShortcut, true)
                    }
                }
            }
        }

        // 悬浮底栏约占 64dp 高 + 16dp 底部间距，末尾留出对应空间，
        // 保证最后一行功能入口可完整滚动到可见区，又不产生大片空白。
        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
fun Features(
    state: NavState,
    onItemClick: (FeatureItem) -> Unit,
    createShortcut: ((FeatureItem) -> Unit)?,
    showCategory: Boolean = true
) {
    state.features.forEach { group ->
        FeatureGroup(group, onItemClick, createShortcut, showCategory)
    }
}

@Composable
private fun FeatureGroup(
    group: FeatureItemGroup,
    onItemClick: (FeatureItem) -> Unit,
    createShortcut: ((FeatureItem) -> Unit)?,
    showCategory: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(cardCornerSize),
                ambientColor = Color(0x0D000000),
                spotColor = Color(0x1F000000)
            ),
        shape = RoundedCornerShape(cardCornerSize),
        colors = CardDefaults.cardColors(containerColor = LocalThanoxColorSchema.current.cardBgColor)
    ) {
        val activity = LocalContext.current.requireActivity()
        FeatureGrid(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .heightIn(max = 1000.dp),
            horizontalArrangement = Arrangement.Center,
            verticalArrangement = Arrangement.Center
        ) {
            if (showCategory) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = stringResource(id = group.titleRes),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.W500,
                        color = themedTextColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            items(group.items) { item ->
                Box(Modifier.padding(8.dp)) {
                    var isMenuOpen by remember(item) { mutableStateOf(false) }
                    val menuItems = remember(item) { item.menuItems }
                    FeatureItem(item = item, onItemClick = onItemClick, onItemLongClick = {
                        if (createShortcut != null) {
                            isMenuOpen = true
                        }
                    })
                    MaterialTheme(
                        shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(18.dp))
                    ) {
                        DropdownMenu(
                            modifier = Modifier.fillMaxWidth(.68f),
                            expanded = isMenuOpen,
                            onDismissRequest = {
                                isMenuOpen = false
                            },
                        ) {
                            menuItems.forEach {
                                DropdownMenuItem(
                                    text = {
                                        Text(stringResource(id = it.first))
                                    },
                                    onClick = {
                                        isMenuOpen = false
                                        it.second(activity)
                                    }
                                )
                            }

                            DropdownMenuItem(
                                text = {
                                    Text(stringResource(id = github.tornaco.android.thanos.res.R.string.menu_title_create_shortcut))
                                },
                                onClick = {
                                    isMenuOpen = false
                                    createShortcut?.invoke(item)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureItem(
    item: FeatureItem,
    onItemClick: (FeatureItem) -> Unit,
    onItemLongClick: (FeatureItem) -> Unit,
    iconShapeOverride: ThemeSettings.FeatureIconShape? = null,
) {
    Column(
        modifier = Modifier
            .width(64.dp)
            .clickableWithRippleBorderless(
                onLongClick = {
                    onItemLongClick(item)
                }, onClick = {
                    onItemClick(item)
                }),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        val context = LocalContext.current
        val pref = remember(context) { Pref(context) }
        val savedIconShape by pref.uiFeatureIconShape.collectAsStateWithLifecycle(
            ThemeSettings.FeatureIconShape.CIRCLE
        )
        val surfaceShape = when (iconShapeOverride ?: savedIconShape) {
            ThemeSettings.FeatureIconShape.CIRCLE -> CircleShape
            ThemeSettings.FeatureIconShape.ROUNDED_SQUARE -> RoundedCornerShape(14.dp)
        }
        val (backgroundColor, foregroundDrawable) = remember(item.packedIconRes, item.themeColor, context) {
            val layerDrawable = ContextCompat.getDrawable(context, item.packedIconRes) as LayerDrawable
            val bg = (layerDrawable.getDrawable(0) as? GradientDrawable)?.color?.defaultColor
                ?: android.graphics.Color.TRANSPARENT
            val fg = layerDrawable.findDrawableByLayerId(R.id.settings_ic_foreground)?.mutate()
            fg?.setTint(ContextCompat.getColor(context, item.themeColor))
            Color(bg) to fg
        }
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(color = backgroundColor, shape = surfaceShape),
            contentAlignment = Alignment.Center
        ) {
            if (foregroundDrawable != null) {
                Image(
                    painter = remember(foregroundDrawable) { AndroidDrawablePainter(foregroundDrawable) },
                    contentDescription = null
                )
            }
        }
        Spacer(modifier = Modifier.size(6.dp))
        AutoResizeText(
            modifier = Modifier,
            text = stringResource(id = item.titleRes),
            textAlign = TextAlign.Center,
            maxLines = 3,
            fontSizeRange = FontSizeRange(
                min = 11.sp,
                max = 12.sp,
            ),
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
            color = themedTextColor(Color(ContextCompat.getColor(context, item.themeColor))),
            lineHeight = 12.5.sp
        )
    }
}

@Composable
fun RestartDeviceConfirmationDialog(
    onRebootConfirmed: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    ThanoxAlertDialog(title = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.reboot_now))
    }, text = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.common_dialog_message_are_you_sure))
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onRebootConfirmed()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    }, dismissButton = {
        TextButton(onClick = { onDismissRequest() }) {
            Text(text = stringResource(android.R.string.cancel))
        }
    })
}


@Composable
fun ActiveDialog(
    onDismissRequest: () -> Unit,
) {
    ThanoxAlertDialog(title = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.status_not_active))
    }, text = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.message_active_needed))
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onDismissRequest()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    })
}


@Composable
fun FrameworkErrorDialog(
    onDismissRequest: () -> Unit,
) {
    ThanoxAlertDialog(title = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.title_framework_error))
    }, text = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.message_framework_error))
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onDismissRequest()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    })
}

@Composable
fun PrivacyStatementDialog(
    onDismissRequest: () -> Unit,
) {
    val context = LocalContext.current
    val fileName =
        context.getString(github.tornaco.android.thanos.res.R.string.privacy_agreement_file)
    val privacyAgreement = remember {
        AssetUtils.readFileToStringOrThrow(context, fileName)
    }
    ThanoxAlertDialog(title = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.privacy_agreement_title))
    }, text = {
        Column(
            modifier = Modifier
                .fillMaxHeight(fraction = 0.64f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = HtmlCompat.fromHtml(privacyAgreement, HtmlCompat.FROM_HTML_MODE_COMPACT)
                    .toAnnotatedString()
            )
        }
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onDismissRequest()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    })
}


@Composable
fun FirstRunDialog(
    onAccept: () -> Unit,
    onDeny: () -> Unit,
) {
    var remainingTimeSec by remember { androidx.compose.runtime.mutableIntStateOf(6) }
    LaunchedEffect(true) {
        while (remainingTimeSec > 0) {
            delay(1000L)
            remainingTimeSec -= 1
        }
    }
    ThanoxAlertDialog(
        title = {
            Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.title_app_notice))
        },
        text = {
            Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.message_app_notice))
        },
        onDismissRequest = onDeny,
        confirmButton = {
            TextButton(
                modifier = Modifier.widthIn(min = 64.dp),
                enabled = remainingTimeSec <= 0,
                onClick = {
                    onAccept()
                }) {
                if (remainingTimeSec > 0) {
                    AnimatedTextContainer(text = "${stringResource(android.R.string.ok)} ${remainingTimeSec}s") {
                        Text(text = it)
                    }
                } else {
                    Text(text = stringResource(android.R.string.ok))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onDeny()
            }) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    )
}


@Composable
fun MultiplePatchDialog(
    patchSources: List<String>,
    onDismissRequest: () -> Unit,
) {
    ThanoxAlertDialog(title = {
        Text(text = stringResource(id = github.tornaco.android.thanos.res.R.string.title_multiple_patch_applied_error))
    }, text = {
        Text(
            text = stringResource(
                id = github.tornaco.android.thanos.res.R.string.message_multiple_patch_applied_error,
                patchSources.joinToString(" ")
            )
        )
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onDismissRequest()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    })
}


@Composable
fun AndroidVersionNotSupportedDialog(
    onDismissRequest: () -> Unit
) {
    ThanoxAlertDialog(title = {
        Text(text = "Not Supported")
    }, text = {
        Text(text = "Android version of you device is too low, some features may not work properly.")
    }, onDismissRequest = onDismissRequest, confirmButton = {
        TextButton(onClick = {
            onDismissRequest()
        }) {
            Text(text = stringResource(android.R.string.ok))
        }
    })
}

private class AndroidDrawablePainter(
    private val drawable: Drawable
) : Painter() {
    override val intrinsicSize: Size
        get() = Size(
            drawable.intrinsicWidth.toFloat().coerceAtLeast(1f),
            drawable.intrinsicHeight.toFloat().coerceAtLeast(1f)
        )

    override fun DrawScope.onDraw() {
        drawable.setBounds(0, 0, size.width.toInt(), size.height.toInt())
        drawIntoCanvas { canvas ->
            drawable.draw(canvas.nativeCanvas)
        }
    }
}

