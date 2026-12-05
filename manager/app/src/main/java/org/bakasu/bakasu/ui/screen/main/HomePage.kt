package org.bakasu.bakasu.ui.screen.main

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.system.Os
import android.widget.Toast
import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeveloperBoard
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.bakasu.bakasu.BuildConfig
import org.bakasu.bakasu.Natives.KernelPatchImplementation
import org.bakasu.bakasu.R
import org.bakasu.bakasu.domain.model.HomeSystemInfo
import org.bakasu.bakasu.domain.model.KernelStatus
import org.bakasu.bakasu.domain.model.ManagerUpdateChannel
import org.bakasu.bakasu.domain.model.ManagerUpdateInfo
import org.bakasu.bakasu.domain.usecase.EnqueueManagerUpdateUseCase
import org.bakasu.bakasu.magica.MagicaService
import org.bakasu.bakasu.ui.component.KsuIsValid
import org.bakasu.bakasu.ui.component.SwipeableSnackbarHost
import org.bakasu.bakasu.ui.component.WarningCard
import org.bakasu.bakasu.ui.component.rememberConfirmDialog
import org.bakasu.bakasu.ui.component.rememberLoadingDialog
import org.bakasu.bakasu.ui.navigation.LocalNavigator
import org.bakasu.bakasu.ui.navigation.Route
import org.bakasu.bakasu.ui.screen.BottomBarDestination
import org.bakasu.bakasu.ui.theme.CardConfig
import org.bakasu.bakasu.ui.theme.ThemeConfig
import org.bakasu.bakasu.ui.theme.blurEffect
import org.bakasu.bakasu.ui.theme.blurSource
import org.bakasu.bakasu.ui.theme.isInDarkTheme
import org.bakasu.bakasu.ui.theme.renderBackgroundBlur
import org.bakasu.bakasu.ui.util.LocalHandlePageChange
import org.bakasu.bakasu.ui.util.LocalPermissionRequestInterface
import org.bakasu.bakasu.ui.util.LocalSnackbarHost
import org.bakasu.bakasu.ui.util.adaptiveScaffoldWindowInsets
import org.bakasu.bakasu.ui.util.downloader.downloadManagerUpdate
import org.bakasu.bakasu.ui.viewmodel.HomeUiAction
import org.bakasu.bakasu.ui.viewmodel.HomeUiEvent
import org.bakasu.bakasu.ui.viewmodel.HomeUiState
import org.bakasu.bakasu.ui.viewmodel.HomeViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

// Shared metrics for the home screen. Keeping them in one place is what makes
// every card line up with the next one.
private val CardShape = RoundedCornerShape(16.dp)
private val ScreenPadding = 16.dp
private val CardGap = 10.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomePage(
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val viewModel = koinViewModel<HomeViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.dispatch(HomeUiAction.AwaitInitialData)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeUiEvent.Error -> if (event.message.isNotBlank()) {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ReportDrawnWhen { uiState.isInitialDataLoaded }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(
            initialHeightOffset = -154f,
            initialHeightOffsetLimit = -154f,
        ),
    )
    val scrollState = rememberScrollState()
    val navigator = LocalNavigator.current
    val handlePageChange = LocalHandlePageChange.current
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()
    var showPowerSheet by remember { mutableStateOf(false) }

    val pages = remember(uiState.systemStatus.isFullFeatured) {
        BottomBarDestination.getPages(uiState.systemStatus.isFullFeatured)
    }

    Scaffold(
        topBar = {
            TopBar(
                uiState = uiState,
                onOpenPowerMenu = { showPowerSheet = true },
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        contentWindowInsets = adaptiveScaffoldWindowInsets(includeBottom = false),
        snackbarHost = {
            SwipeableSnackbarHost(
                modifier = Modifier.padding(bottom = bottomPadding),
                hostState = LocalSnackbarHost.current,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blurSource(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .verticalScroll(scrollState)
                    .padding(
                        top = innerPadding.calculateTopPadding() + 4.dp,
                        start = ScreenPadding,
                        end = ScreenPadding,
                    ),
            ) {
                if (uiState.isCoreDataLoaded) {
                    val onInstall: () -> Unit = {
                        if (!uiState.systemStatus.isLateLoadMode) {
                            navigator.push(Route.Install(preselectedKernelUri = null))
                        }
                    }

                    if (uiState.systemStatus.isManager && !uiState.systemStatus.isFullFeatured) {
                        val needsNewerManager =
                            (uiState.systemStatus.kernelUAPIVersion ?: 1) > uiState.systemStatus.managerUAPIVersion
                        val requirementMessage = when {
                            needsNewerManager -> stringResource(R.string.require_manager_version)
                            uiState.systemStatus.lkmMode == true -> stringResource(R.string.require_kernel_version)
                            else -> stringResource(R.string.require_kernel_version_gki)
                        }
                        HomeWarning(
                            message = requirementMessage,
                            onClick = onInstall,
                        )
                    }

                    if (BuildConfig.DEBUG) {
                        HomeWarning(message = stringResource(R.string.debug_version_notice))
                    }

                    if (BuildConfig.IS_PR_BUILD || uiState.systemStatus.isPrBuild) {
                        HomeWarning(message = stringResource(R.string.home_pr_build_warning))
                    }

                    if (uiState.systemStatus.kernelPatchImplementation == KernelPatchImplementation.OFFICIAL) {
                        HomeWarning(message = stringResource(R.string.conflict_with_apatch))
                    }

                    if (uiState.systemStatus.ksuVersion != null && !uiState.systemStatus.isRootAvailable) {
                        HomeWarning(message = stringResource(R.string.grant_root_failed))
                    }

                    StatusCard(
                        uiState = uiState,
                        onClickInstall = onInstall,
                        onClickJailbreak = {
                            loadingDialog.showLoading()
                            context.startService(Intent(context, MagicaService::class.java))
                            scope.launch(Dispatchers.IO) {
                                delay(30_000.milliseconds)
                                withContext(Dispatchers.Main) {
                                    loadingDialog.hide()
                                    Toast.makeText(
                                        context,
                                        R.string.jailbreak_timeout,
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        },
                    )
                    Spacer(modifier = Modifier.height(CardGap))
                }

                ManagerUpdateCard(uiState.stableManagerUpdate)
                ManagerUpdateCard(uiState.betaManagerUpdate)
                if (uiState.isBetaManagerUpdateCheckFailed) {
                    HomeWarning(
                        message = stringResource(R.string.beta_update_check_failed),
                        neutral = true,
                    )
                }

                if (uiState.isExtendedDataLoaded) {
                    if (!uiState.isSimpleMode && uiState.systemStatus.ksuVersion != null) {
                        QuickStats(
                            systemStatus = uiState.systemStatus,
                            systemInfo = uiState.systemInfo,
                            onOpenSuperuser = {
                                val idx = pages.indexOf(BottomBarDestination.SuperUser)
                                if (idx >= 0) handlePageChange(idx)
                            },
                            onOpenModules = {
                                val idx = pages.indexOf(BottomBarDestination.Module)
                                if (idx >= 0) handlePageChange(idx)
                            },
                        )
                    }

                    InfoCard(
                        systemStatus = uiState.systemStatus,
                        systemInfo = uiState.systemInfo,
                        isSimpleMode = uiState.isSimpleMode,
                        showHomeCardIcons = uiState.showHomeCardIcons,
                        onOpenSusfs = {
                            if (uiState.systemInfo.susfsVersionSupported) {
                                navigator.push(Route.SuSFSConfig)
                            }
                        },
                    )
                }

                if (!uiState.isSimpleMode) {
                    SectionHeader(text = stringResource(R.string.learn_more))
                    LearnMoreCard(uiState.showHomeCardIcons)
                    Spacer(modifier = Modifier.height(CardGap))
                    DonateCard(uiState.showHomeCardIcons)
                }

                Spacer(Modifier.height(bottomPadding + 24.dp))
            }
        }
    }

    if (showPowerSheet) {
        PowerMenuBottomSheet(
            onDismiss = { showPowerSheet = false },
            onReboot = { reason ->
                showPowerSheet = false
                viewModel.dispatch(HomeUiAction.Reboot(reason))
            },
        )
    }
}

// ---------------------------------------------------------------------------
// Building blocks
// ---------------------------------------------------------------------------

/** Positive / "everything is fine" colour, tuned to sit quietly next to body text. */
@Composable
private fun successColor(): Color {
    val themeConfig: ThemeConfig = koinInject()
    return if (isInDarkTheme(themeConfig.forceDarkMode)) Color(0xFF5BC28C) else Color(0xFF1E7A4C)
}

/** The single card container used on this screen: flat, hairline border, no gradients. */
@Composable
private fun HomeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val themeConfig: ThemeConfig = koinInject()
    val cardConfig: CardConfig = koinInject()

    Surface(
        shape = CardShape,
        color = if (themeConfig.isEnableBlurExp) {
            Color.Transparent
        } else {
            MaterialTheme.colorScheme.surfaceBright.copy(alpha = cardConfig.cardAlpha)
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(CardShape)
            .renderBackgroundBlur()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 8.dp),
    )
}

@Composable
private fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun OutlineTag(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun HomeWarning(
    message: String,
    neutral: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    WarningCard(
        message = message,
        color = if (neutral) MaterialTheme.colorScheme.surfaceContainerHigh else null,
        icon = {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = if (neutral) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onErrorContainer
                },
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = onClick,
    )
    Spacer(modifier = Modifier.height(CardGap))
}

// ---------------------------------------------------------------------------
// Top bar
// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TopBar(
    uiState: HomeUiState,
    onOpenPowerMenu: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    val themeConfig: ThemeConfig = koinInject()
    val cardConfig: CardConfig = koinInject()
    val navigator = LocalNavigator.current
    val archLabel = remember {
        val raw = Os.uname().machine
        if (raw == "aarch64") "arm64" else raw
    }
    val barColor = if (themeConfig.isEnableBlur) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(cardConfig.cardAlpha)
    }

    LargeFlexibleTopAppBar(
        modifier = Modifier.blurEffect(),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = archLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = barColor,
            scrolledContainerColor = barColor,
        ),
        actions = {
            if (uiState.isCoreDataLoaded) {
                if (uiState.systemInfo.susfsVersionSupported) {
                    IconButton(onClick = { navigator.push(Route.SuSFSConfig) }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.susfs_config_setting_title),
                        )
                    }
                }

                KsuIsValid(uiState.systemStatus) {
                    if (uiState.systemStatus.isRootAvailable) {
                        IconButton(onClick = onOpenPowerMenu) {
                            Icon(
                                imageVector = Icons.Outlined.PowerSettingsNew,
                                contentDescription = stringResource(id = R.string.reboot),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(4.dp))
            }
        },
        windowInsets = TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp)),
        scrollBehavior = scrollBehavior,
    )
}

// ---------------------------------------------------------------------------
// Status
// ---------------------------------------------------------------------------

@Composable
private fun StatusCard(
    uiState: HomeUiState,
    onClickInstall: () -> Unit = {},
    onClickJailbreak: () -> Unit = {},
) {
    val systemStatus = uiState.systemStatus
    val canClick = systemStatus.isRootAvailable || systemStatus.kernelVersion.isGKI()

    when {
        systemStatus.ksuVersion != null -> {
            val dotColor = if (systemStatus.isSafeMode) {
                MaterialTheme.colorScheme.tertiary
            } else {
                successColor()
            }
            val statusText = if (systemStatus.isSafeMode) {
                stringResource(id = R.string.safe_mode)
            } else {
                stringResource(id = R.string.home_working)
            }
            val modeText = if (systemStatus.lkmMode == true) "LKM" else "Built-in"
            val kernelVersionText = if (systemStatus.isManager && !systemStatus.ksuFullVersion.isNullOrBlank()) {
                systemStatus.ksuFullVersion.orEmpty()
            } else {
                systemStatus.ksuVersion?.toString() ?: "-"
            }

            HomeCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = if (canClick) onClickInstall else null,
            ) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusDot(color = dotColor)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (systemStatus.isLateLoadMode) {
                                OutlineTag(text = stringResource(id = R.string.jailbreak_mode))
                            }
                            OutlineTag(text = modeText)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (uiState.isSimpleMode) {
                        Text(
                            text = stringResource(
                                R.string.home_short_info,
                                uiState.systemInfo.superuserCount,
                                uiState.systemInfo.moduleCount,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            VersionBlock(
                                label = stringResource(R.string.home_kernel_version),
                                value = kernelVersionText,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(16.dp))
                            VersionBlock(
                                label = stringResource(R.string.home_manager_version),
                                value = uiState.systemInfo.managerVersion.first,
                                alignEnd = true,
                            )
                        }
                    }
                }
            }
        }

        systemStatus.kernelVersion.isGKI() -> {
            ProblemCard(
                title = stringResource(R.string.home_not_installed),
                body = stringResource(R.string.home_click_to_install),
                onClick = if (canClick) onClickInstall else null,
                actionText = if (systemStatus.isSELinuxPermissive) stringResource(R.string.home_jailbreak) else null,
                onAction = onClickJailbreak,
            )
        }

        else -> {
            ProblemCard(
                title = stringResource(R.string.home_unsupported),
                body = stringResource(R.string.home_unsupported_reason),
            )
        }
    }
}

@Composable
private fun VersionBlock(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProblemCard(
    title: String,
    body: String,
    onClick: (() -> Unit)? = null,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    HomeCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (onClick != null && actionText == null) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 18.dp),
            )
            if (actionText != null) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                    ) {
                        Text(actionText)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Quick stats
// ---------------------------------------------------------------------------

@Composable
private fun QuickStats(
    systemStatus: KernelStatus,
    systemInfo: HomeSystemInfo,
    onOpenSuperuser: () -> Unit,
    onOpenModules: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CardGap),
    ) {
        StatTile(
            title = stringResource(R.string.superuser),
            value = systemInfo.superuserCount.toString(),
            icon = Icons.Outlined.AdminPanelSettings,
            onClick = if (systemStatus.isFullFeatured) onOpenSuperuser else null,
            modifier = Modifier.weight(1f),
        )
        StatTile(
            title = stringResource(R.string.module),
            value = systemInfo.moduleCount.toString(),
            icon = Icons.Outlined.Extension,
            onClick = if (systemStatus.isFullFeatured) onOpenModules else null,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatTile(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    HomeCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (onClick != null) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Info sections
// ---------------------------------------------------------------------------

@Composable
private fun InfoSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    SectionHeader(text = title)
    HomeCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            content = content,
        )
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
}

@Composable
private fun InfoRow(
    title: String,
    value: String,
    icon: ImageVector?,
    statusColor: Color? = null,
    mono: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(14.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(16.dp))
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (statusColor != null) {
                StatusDot(color = statusColor)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onClick != null) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun InfoCard(
    systemStatus: KernelStatus,
    systemInfo: HomeSystemInfo,
    isSimpleMode: Boolean,
    showHomeCardIcons: Boolean,
    onOpenSusfs: () -> Unit,
) {
    val managersList = systemInfo.managersList
    val showHeroKernelInfo = systemStatus.ksuVersion != null && !isSimpleMode
    val isSusfsFlashed = systemInfo.susfsEnabled &&
        systemInfo.susfsVersion.isNotEmpty() &&
        systemInfo.susfsVersion != "None" &&
        systemInfo.susfsVersion != "-"
    val selinuxColor = if (systemInfo.selinuxStatus.equals("Enforcing", ignoreCase = true)) {
        successColor()
    } else {
        MaterialTheme.colorScheme.error
    }

    InfoSection(title = stringResource(R.string.home_version_info)) {
        InfoRow(
            title = stringResource(R.string.home_device_model),
            value = systemInfo.deviceModel,
            icon = Icons.Outlined.Smartphone.takeIf { showHomeCardIcons },
        )
        RowDivider()
        InfoRow(
            title = stringResource(R.string.home_kernel),
            value = systemInfo.kernelRelease,
            icon = Icons.Outlined.DeveloperBoard.takeIf { showHomeCardIcons },
            mono = true,
        )
        if (!isSimpleMode) {
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_android_version),
                value = systemInfo.androidVersion,
                icon = Icons.Outlined.Android.takeIf { showHomeCardIcons },
            )
        }
        if (!showHeroKernelInfo) {
            if (systemStatus.isManager) {
                RowDivider()
                InfoRow(
                    title = stringResource(R.string.home_kernel_version),
                    value = systemStatus.ksuFullVersion.orEmpty(),
                    icon = Icons.Outlined.Memory.takeIf { showHomeCardIcons },
                    mono = true,
                )
            }
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_manager_version),
                value = "${systemInfo.managerVersion.first} (${systemInfo.managerVersion.second}/${systemInfo.managerVersion.third})",
                icon = Icons.Outlined.Tag.takeIf { showHomeCardIcons },
                mono = true,
            )
        }
        if (!isSimpleMode && isSusfsFlashed) {
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_susfs_version),
                value = systemInfo.susfsVersion,
                icon = Icons.Outlined.Settings.takeIf { showHomeCardIcons },
                mono = true,
                onClick = if (systemInfo.susfsVersionSupported) onOpenSusfs else null,
            )
        }
    }

    InfoSection(title = stringResource(R.string.home_status_info)) {
        InfoRow(
            title = stringResource(R.string.home_selinux_status),
            value = systemInfo.selinuxStatus,
            icon = Icons.Outlined.Security.takeIf { showHomeCardIcons },
            statusColor = selinuxColor,
        )

        val seccompDisplay = when (systemInfo.seccompStatus) {
            -1 -> stringResource(R.string.seccomp_status_not_supported)
            0 -> stringResource(R.string.seccomp_status_disabled)
            1 -> stringResource(R.string.seccomp_status_strict)
            2 -> stringResource(R.string.seccomp_status_filter)
            else -> stringResource(R.string.seccomp_status_unknown)
        }
        RowDivider()
        InfoRow(
            title = stringResource(R.string.home_seccomp_status),
            value = seccompDisplay,
            icon = Icons.Outlined.FilterList.takeIf { showHomeCardIcons },
        )

        if (!isSimpleMode && managersList != null) {
            val signatureMap = managersList.managers.groupBy { it.signatureIndex }
            val managersText = buildString {
                signatureMap.toSortedMap().forEach { (signatureIndex, managers) ->
                    append(managers.joinToString(", ") { "UID: ${it.uid}" })
                    append(" ")
                    append(
                        when (signatureIndex) {
                            0 -> "(${stringResource(R.string.app_name)})"
                            255 -> "(${stringResource(R.string.dynamic_managerature)})"
                            else -> if (signatureIndex >= 1) {
                                "(${stringResource(R.string.signature_index, signatureIndex)})"
                            } else {
                                "(${stringResource(R.string.unknown_signature)})"
                            }
                        },
                    )
                    append(" | ")
                }
            }.trimEnd(' ', '|')

            RowDivider()
            InfoRow(
                title = stringResource(R.string.multi_manager_list),
                value = managersText.ifEmpty { stringResource(R.string.no_active_manager) },
                icon = Icons.Outlined.Group.takeIf { showHomeCardIcons },
            )
        }

        if (!isSimpleMode && systemStatus.isFullFeatured) {
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_hook_type),
                value = systemStatus.hookType,
                icon = Icons.Outlined.Tune.takeIf { showHomeCardIcons },
            )
        }

        if (!isSimpleMode && systemInfo.zygiskImplement.isNotEmpty() && systemInfo.zygiskImplement != "None") {
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_zygisk_implement),
                value = systemInfo.zygiskImplement,
                icon = Icons.Outlined.Extension.takeIf { showHomeCardIcons },
            )
        }

        if (!isSimpleMode && systemInfo.metaModuleImplement.isNotEmpty() && systemInfo.metaModuleImplement != "None") {
            RowDivider()
            InfoRow(
                title = stringResource(R.string.home_meta_module_implement),
                value = systemInfo.metaModuleImplement,
                icon = Icons.Outlined.Extension.takeIf { showHomeCardIcons },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Links
// ---------------------------------------------------------------------------

@Composable
private fun LinkCard(
    title: String,
    subtitle: String,
    icon: ImageVector?,
    onClick: () -> Unit,
) {
    HomeCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(16.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun LearnMoreCard(showIcon: Boolean) {
    val uriHandler = LocalUriHandler.current
    val url = stringResource(R.string.home_learn_kernelsu_url)
    LinkCard(
        title = stringResource(R.string.home_learn_kernelsu),
        subtitle = stringResource(R.string.home_click_to_learn_kernelsu),
        icon = Icons.AutoMirrored.Outlined.MenuBook.takeIf { showIcon },
        onClick = { uriHandler.openUri(url) },
    )
}

@Composable
fun DonateCard(showIcon: Boolean) {
    val uriHandler = LocalUriHandler.current
    LinkCard(
        title = stringResource(R.string.home_support_title),
        subtitle = stringResource(R.string.home_support_content),
        icon = Icons.Outlined.VolunteerActivism.takeIf { showIcon },
        onClick = { uriHandler.openUri("https://patreon.com/weishu") },
    )
}

// ---------------------------------------------------------------------------
// Manager updates
// ---------------------------------------------------------------------------

@Composable
private fun ManagerUpdateCard(update: ManagerUpdateInfo?) {
    val visibilityState = remember { MutableTransitionState(false) }
    var displayedUpdate by remember { mutableStateOf<ManagerUpdateInfo?>(null) }

    LaunchedEffect(update) {
        if (update != null) displayedUpdate = update
        visibilityState.targetState = update != null
    }

    AnimatedVisibility(
        visibleState = visibilityState,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        displayedUpdate?.let { updateInfo ->
            ManagerUpdateCardContent(updateInfo)
        }
    }
}

@Composable
private fun ManagerUpdateCardContent(updateInfo: ManagerUpdateInfo) {
    val context = LocalContext.current
    val permissionRequestInterface = LocalPermissionRequestInterface.current
    val enqueueManagerUpdate = koinInject<EnqueueManagerUpdateUseCase>()
    val channelTitle = stringResource(
        if (updateInfo.channel == ManagerUpdateChannel.STABLE) {
            R.string.manager_update_stable
        } else {
            R.string.manager_update_beta
        },
    )
    val message = if (updateInfo.channel == ManagerUpdateChannel.STABLE) {
        stringResource(R.string.new_version_available, updateInfo.versionCode)
    } else {
        stringResource(R.string.beta_version_available, updateInfo.versionCode)
    }
    val updateText = stringResource(R.string.module_update)
    val details = stringResource(
        R.string.manager_update_details,
        updateInfo.versionName,
        updateInfo.versionCode,
        updateInfo.abi,
    )
    val dialogContent = if (updateInfo.changelog.isBlank()) {
        details
    } else {
        "$details\n\n${updateInfo.changelog}"
    }
    val updateDialog = rememberConfirmDialog(
        onConfirm = {
            downloadManagerUpdate(
                context,
                permissionRequestInterface,
                updateInfo,
                enqueueManagerUpdate,
            )
        },
    )

    WarningCard(
        message = message,
        color = MaterialTheme.colorScheme.secondaryContainer,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
        },
        onClick = {
            updateDialog.showConfirm(
                title = channelTitle,
                content = dialogContent,
                markdown = updateInfo.changelog.isNotBlank(),
                confirm = updateText,
            )
        },
    )

    Spacer(modifier = Modifier.height(CardGap))
}

// ---------------------------------------------------------------------------
// Power menu
// ---------------------------------------------------------------------------

private data class PowerActionOption(
    val titleRes: Int,
    val reason: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PowerMenuBottomSheet(
    onDismiss: () -> Unit,
    onReboot: (String) -> Unit,
) {
    val context = LocalContext.current
    val pm = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as PowerManager?
    }

    @Suppress("DEPRECATION")
    val supportsUserspace = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
        pm?.isRebootingUserspaceSupported == true

    val advancedActions = buildList {
        add(PowerActionOption(R.string.reboot_soft, "soft_reboot", Icons.Outlined.Bolt))
        if (supportsUserspace) {
            add(PowerActionOption(R.string.reboot_userspace, "userspace", Icons.Outlined.Refresh))
        }
        add(PowerActionOption(R.string.reboot_recovery, "recovery", Icons.Outlined.Build))
        add(PowerActionOption(R.string.reboot_bootloader, "bootloader", Icons.Outlined.DeveloperBoard))
        add(PowerActionOption(R.string.reboot_download, "download", Icons.Outlined.Download))
        add(PowerActionOption(R.string.reboot_edl, "edl", Icons.Outlined.Memory, isDestructive = true))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.reboot),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
            )

            PowerActionRow(
                option = PowerActionOption(R.string.reboot, "", Icons.Outlined.RestartAlt),
                onClick = { onReboot("") },
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            )

            advancedActions.forEach { option ->
                PowerActionRow(
                    option = option,
                    onClick = { onReboot(option.reason) },
                )
            }
        }
    }
}

@Composable
private fun PowerActionRow(
    option: PowerActionOption,
    onClick: () -> Unit,
) {
    val contentColor = if (option.isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = null,
            tint = if (option.isDestructive) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(20.dp))
        Text(
            text = stringResource(option.titleRes),
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RebootDropdownItems(
    items: Map<Int, String>,
    onReboot: (String) -> Unit,
) {
    items.onEachIndexed { index, (id, reason) ->
        DropdownMenuItem(
            shape = MenuDefaults.itemShape(index, items.size).shape,
            text = { Text(stringResource(id)) },
            onClick = { onReboot(reason) },
        )
    }
}
