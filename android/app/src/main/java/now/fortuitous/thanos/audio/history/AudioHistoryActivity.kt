@file:OptIn(ExperimentalFoundationApi::class)

package now.fortuitous.thanos.audio.history

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.media.AudioAttributes
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.AndroidEntryPoint
import github.tornaco.android.thanos.core.app.ThanosManager
import github.tornaco.android.thanos.core.audio.AudioRecord
import github.tornaco.android.thanos.core.util.DateUtils
import github.tornaco.android.thanos.module.compose.common.ComposeThemeActivity
import github.tornaco.android.thanos.module.compose.common.theme.TypographyDefaults
import github.tornaco.android.thanos.module.compose.common.widget.SmallSpacer
import github.tornaco.android.thanos.module.compose.common.widget.StandardSpacer
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxCard
import github.tornaco.android.thanos.module.compose.common.widget.ThanoxMediumAppBarScaffold
import github.tornaco.android.thanos.module.compose.common.widget.rememberSearchBarState
import github.tornaco.android.thanos.res.R
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class AudioHistoryActivity : ComposeThemeActivity() {

    companion object {
        @JvmStatic
        fun start(context: Context) {
            context.startActivity(Intent(context, AudioHistoryActivity::class.java))
        }
    }

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val thanox = remember { ThanosManager.from(context.applicationContext) }
        val searchBarState = rememberSearchBarState()
        val coroutineScope = rememberCoroutineScope()

        var records by remember { mutableStateOf<List<AudioRecord>>(emptyList()) }
        var packages by remember { mutableStateOf<List<String>>(emptyList()) }
        var hasMore by remember { mutableStateOf(false) }
        var loadingMore by remember { mutableStateOf(false) }
        var recordEnabled by remember { mutableStateOf(true) }
        var selectedPkg by remember { mutableStateOf("") }
        var usageFilter by remember { mutableStateOf(AudioUsageFilter.ALL) }
        var showClearDialog by remember { mutableStateOf(false) }
        var refreshKey by remember { mutableStateOf(0) }
        val keyword = searchBarState.keyword

        BackHandler(searchBarState.showSearchBar) {
            searchBarState.closeSearchBar()
        }

        LaunchedEffect(refreshKey) {
            withContext(Dispatchers.IO) {
                appDisplayCache.clear()
                val loaded = runCatching { thanox.audioManager.getAudioRecordsByPage(0, PAGE_SIZE) }
                    .getOrDefault(emptyList())
                val pkgs = runCatching { thanox.audioManager.audioRecordPackages }
                    .getOrDefault(emptyList())
                val enabled = runCatching { thanox.audioManager.isAudioRecordEnabled }
                    .getOrDefault(true)
                (loaded.map { it.pkgName } + pkgs).distinct().forEach { pkg ->
                    if (!appDisplayCache.containsKey(pkg)) {
                        appDisplayCache[pkg] = resolveAppDisplay(context, thanox, pkg)
                    }
                }
                records = loaded
                packages = pkgs
                recordEnabled = enabled
                hasMore = loaded.size == PAGE_SIZE
            }
        }

        val appNames = remember(records, packages) {
            (records.map { it.pkgName } + packages).distinct().associateWith { pkg ->
                appDisplayCache[pkg]?.label ?: pkg
            }
        }

        val visibleRecords = remember(records, keyword, selectedPkg, usageFilter, appNames) {
            val kw = keyword.trim()
            records.filter { record ->
                if (selectedPkg.isNotEmpty() && record.pkgName != selectedPkg) return@filter false
                if (!usageFilter.matches(record.usage)) return@filter false
                if (kw.isEmpty()) return@filter true
                val label = appNames[record.pkgName].orEmpty()
                label.contains(kw, true) || record.pkgName.contains(kw, true)
            }
        }

        val grouped = remember(visibleRecords) {
            visibleRecords.groupBy { dateKey(it.startWhen) }
                .mapValues { entry -> entry.value.sortedByDescending { it.startWhen } }
                .toSortedMap(compareByDescending { it })
        }

        ThanoxMediumAppBarScaffold(
            title = {
                Text(
                    text = stringResource(R.string.audio_history_title),
                    style = TypographyDefaults.appBarTitleTextStyle()
                )
            },
            onBackPressed = { finish() },
            searchBarState = searchBarState,
            actions = {
                if (!searchBarState.showSearchBar) {
                    IconButton(onClick = { searchBarState.showSearchBar() }) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.audio_history_search)
                        )
                    }
                }
            }
        ) { paddings ->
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.audio_history_enable),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = recordEnabled,
                                    onCheckedChange = { checked ->
                                        recordEnabled = checked
                                        thanox.audioManager.isAudioRecordEnabled = checked
                                    }
                                )
                                SmallSpacer()
                                IconButton(
                                    onClick = { showClearDialog = true },
                                    enabled = records.isNotEmpty()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = stringResource(R.string.audio_history_clear)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PackageFilterDropdown(
                                    packages = packages,
                                    selectedPkg = selectedPkg,
                                    appNames = appNames,
                                    onSelect = { selectedPkg = it }
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                UsageFilterDropdown(
                                    selected = usageFilter,
                                    onSelect = { usageFilter = it }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = stringResource(R.string.audio_history_count, visibleRecords.size),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (grouped.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.audio_history_empty),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                grouped.forEach { (dayKey, dayRecords) ->
                    stickyHeader {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dayLabel(context, dayKey),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = stringResource(R.string.audio_history_count, dayRecords.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(dayRecords, key = { it.id }) { record ->
                        AudioRecordRow(
                            record = record,
                            appLabel = appNames[record.pkgName].orEmpty()
                        )
                    }
                }

                if (hasMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = {
                                    if (loadingMore) return@TextButton
                                    loadingMore = true
                                    coroutineScope.launch {
                                        val next = withContext(Dispatchers.IO) {
                                            val page = runCatching {
                                                thanox.audioManager.getAudioRecordsByPage(
                                                    records.size,
                                                    PAGE_SIZE
                                                )
                                            }.getOrDefault(emptyList())
                                            (page.map { it.pkgName } + packages).distinct()
                                                .forEach { pkg ->
                                                    if (!appDisplayCache.containsKey(pkg)) {
                                                        appDisplayCache[pkg] =
                                                            resolveAppDisplay(context, thanox, pkg)
                                                    }
                                                }
                                            page
                                        }
                                        records = records + next
                                        hasMore = next.size == PAGE_SIZE
                                        loadingMore = false
                                    }
                                },
                                enabled = !loadingMore
                            ) {
                                Text(
                                    stringResource(
                                        if (loadingMore) R.string.audio_history_loading
                                        else R.string.audio_history_load_more
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text(stringResource(R.string.audio_history_clear)) },
                text = { Text(stringResource(R.string.audio_history_clear_confirm)) },
                confirmButton = {
                    TextButton(onClick = {
                        showClearDialog = false
                        thanox.audioManager.clearAudioRecords()
                        refreshKey++
                    }) {
                        Text(stringResource(android.R.string.ok))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text(stringResource(android.R.string.cancel))
                    }
                }
            )
        }
    }
}

private data class AppDisplay(val label: String, val icon: Drawable?)

private val appDisplayCache = java.util.Collections.synchronizedMap(mutableMapOf<String, AppDisplay>())

private fun resolveAppDisplay(context: Context, thanox: ThanosManager, pkg: String): AppDisplay {
    val pm = context.packageManager
    val label = runCatching {
        thanox.pkgManager.getAppInfo(pkg)?.appLabel?.takeIf { it.isNotBlank() }
    }.getOrNull()
        ?: runCatching {
            pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString().takeIf { it.isNotBlank() }
        }.getOrNull()
        ?: pkg
    val icon = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
    return AppDisplay(label, icon)
}

// Constants added in newer Android API levels, kept here for compatibility with the prebuilt android jar.
private const val USAGE_VIDEO_COMMUNICATION = 26
private const val USAGE_SYSTEM = 15
private const val PAGE_SIZE = 200

private enum class AudioUsageFilter {
    ALL, MEDIA, NOTIFICATION, ALARM, COMMUNICATION, OTHER;

    @Composable
    fun label(): String = stringResource(
        when (this) {
            ALL -> R.string.audio_history_usage_all
            MEDIA -> R.string.audio_history_usage_media
            NOTIFICATION -> R.string.audio_history_usage_notification
            ALARM -> R.string.audio_history_usage_alarm
            COMMUNICATION -> R.string.audio_history_usage_communication
            OTHER -> R.string.audio_history_usage_other
        }
    )

    fun matches(usage: Int): Boolean = when (this) {
        ALL -> true
        MEDIA -> usage == AudioAttributes.USAGE_MEDIA || usage == AudioAttributes.USAGE_GAME
        NOTIFICATION -> usage == AudioAttributes.USAGE_NOTIFICATION ||
            usage == AudioAttributes.USAGE_NOTIFICATION_RINGTONE ||
            usage == AudioAttributes.USAGE_NOTIFICATION_EVENT
        ALARM -> usage == AudioAttributes.USAGE_ALARM
        COMMUNICATION -> usage == AudioAttributes.USAGE_VOICE_COMMUNICATION ||
            usage == USAGE_VIDEO_COMMUNICATION
        OTHER -> usage != AudioAttributes.USAGE_MEDIA && usage != AudioAttributes.USAGE_GAME &&
            usage != AudioAttributes.USAGE_NOTIFICATION &&
            usage != AudioAttributes.USAGE_NOTIFICATION_RINGTONE &&
            usage != AudioAttributes.USAGE_NOTIFICATION_EVENT &&
            usage != AudioAttributes.USAGE_ALARM &&
            usage != AudioAttributes.USAGE_VOICE_COMMUNICATION &&
            usage != USAGE_VIDEO_COMMUNICATION
    }
}

@Composable
private fun usageDisplayLabel(usage: Int): String = stringResource(
    when (usage) {
        AudioAttributes.USAGE_MEDIA -> R.string.audio_history_usage_media
        AudioAttributes.USAGE_GAME -> R.string.audio_history_usage_game
        AudioAttributes.USAGE_NOTIFICATION, AudioAttributes.USAGE_NOTIFICATION_EVENT ->
            R.string.audio_history_usage_notification
        AudioAttributes.USAGE_NOTIFICATION_RINGTONE -> R.string.audio_history_usage_ringtone
        AudioAttributes.USAGE_ALARM -> R.string.audio_history_usage_alarm
        AudioAttributes.USAGE_VOICE_COMMUNICATION, USAGE_VIDEO_COMMUNICATION ->
            R.string.audio_history_usage_communication
        AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE -> R.string.audio_history_usage_navigation
        USAGE_SYSTEM -> R.string.audio_history_usage_system
        else -> R.string.audio_history_usage_other
    }
)

@Composable
private fun DropdownButton(
    label: String,
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilledTonalButton(
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.FilterAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, text) ->
                DropdownMenuItem(
                    text = { Text(text, maxLines = 1) },
                    leadingIcon = {
                        if (id == selectedId) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(id)
                    }
                )
            }
        }
    }
}

@Composable
private fun PackageFilterDropdown(
    packages: List<String>,
    selectedPkg: String,
    appNames: Map<String, String>,
    onSelect: (String) -> Unit
) {
    val options = buildList {
        add("" to stringResource(R.string.audio_history_all_apps))
        packages.forEach { add(it to (appNames[it] ?: it)) }
    }
    DropdownButton(
        label = options.firstOrNull { it.first == selectedPkg }?.second
            ?: stringResource(R.string.audio_history_all_apps),
        options = options,
        selectedId = selectedPkg,
        onSelect = onSelect
    )
}

@Composable
private fun UsageFilterDropdown(
    selected: AudioUsageFilter,
    onSelect: (AudioUsageFilter) -> Unit
) {
    val options = AudioUsageFilter.entries.map { it.name to it.label() }
    DropdownButton(
        label = selected.label(),
        options = options,
        selectedId = selected.name,
        onSelect = { onSelect(AudioUsageFilter.valueOf(it)) }
    )
}

@Composable
private fun AudioRecordRow(record: AudioRecord, appLabel: String) {
    val icon = appDisplayCache[record.pkgName]?.icon
    val iconBitmap = remember(icon) { icon?.toBitmap()?.asImageBitmap() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(
                        github.tornaco.android.thanos.module.common.R.mipmap.ic_fallback_app_icon
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        StandardSpacer()
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appLabel,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = DateUtils.formatShortForMessageTime(record.startWhen),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (record.isOngoing) {
                        stringResource(R.string.audio_history_ongoing)
                    } else {
                        stringResource(
                            R.string.audio_history_duration,
                            formatDuration(record.endWhen - record.startWhen)
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = usageDisplayLabel(record.usage),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun dateKey(timeMillis: Long): String =
    SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timeMillis))

private fun dayLabel(context: Context, key: String): String {
    val date = SimpleDateFormat("yyyyMMdd", Locale.US).parse(key) ?: Date()
    return when {
        DateUtils.isToday(date) -> context.getString(R.string.module_notification_recorder_toady)
        DateUtils.isYesterday(date) -> context.getString(R.string.module_notification_recorder_yesterday)
        DateUtils.isTheDayBeforeYesterday(date) ->
            context.getString(R.string.module_notification_recorder_the_day_before_yesterday)
        else -> DateFormat.getDateFormat(context).format(date)
    }
}

private fun formatDuration(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
