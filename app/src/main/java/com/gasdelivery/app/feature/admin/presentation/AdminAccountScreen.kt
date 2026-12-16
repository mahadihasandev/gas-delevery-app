package com.gasdelivery.app.feature.admin.presentation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.gasdelivery.app.BuildConfig
import com.gasdelivery.app.core.common.util.Validators
import com.gasdelivery.app.core.common.util.asString
import com.gasdelivery.app.core.designsystem.components.AppButton
import com.gasdelivery.app.core.designsystem.components.AppButtonVariant
import com.gasdelivery.app.core.designsystem.components.AppCard
import com.gasdelivery.app.core.designsystem.components.AppearancePreferenceCard
import com.gasdelivery.app.core.designsystem.theme.AppRadius
import com.gasdelivery.app.core.designsystem.theme.AppSpacing
import com.gasdelivery.app.core.designsystem.theme.DeepNavy
import com.gasdelivery.app.core.designsystem.theme.DeepNavyMid
import com.gasdelivery.app.core.designsystem.theme.FlameAmber
import com.gasdelivery.app.core.designsystem.theme.FlameOrange
import com.gasdelivery.app.core.designsystem.theme.InfoBlue
import com.gasdelivery.app.core.designsystem.theme.SuccessGreen
import com.gasdelivery.app.feature.admin.domain.model.AdminSaveAccountInput
import com.gasdelivery.app.feature.admin.domain.model.AdminStaffAccount
import com.gasdelivery.app.feature.admin.domain.model.AdminUpdateProfileInput

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminAccountScreen(
    state: AdminDashboardUiState,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onEvent: (AdminDashboardEvent) -> Unit,
    onLogout: () -> Unit,
    isUploadingAvatar: Boolean = false,
    onUploadAvatarUri: ((Uri) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val admin = state.admin
    val canManageAccounts = state.hasPermission("employees.manage")
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && !isUploadingAvatar) {
            onUploadAvatarUri?.invoke(uri)
        }
    }
    val webDashboardUrl = BuildConfig.BASE_URL
        .trimEnd('/')
        .removeSuffix("/api") + "/admin"

    var showOwnProfileSheet by remember { mutableStateOf(false) }
    var showStaffFormSheet by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AdminStaffAccount?>(null) }
    var deleteTarget by remember { mutableStateOf<AdminStaffAccount?>(null) }
    var showPermissionsCard by remember { mutableStateOf(false) }

    LaunchedEffect(canManageAccounts) {
        if (canManageAccounts && state.accounts.isEmpty() && !state.isLoadingAccounts) {
            onEvent(AdminDashboardEvent.LoadAccounts())
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Signed-In Profile Card + Edit Profile / Change Password trigger
        item(key = "admin_profile_card") {
            AppCard(contentPadding = PaddingValues(0.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DeepNavy, DeepNavyMid)))
                        .padding(AppSpacing.md)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val initial = admin?.name?.trim()?.firstOrNull()?.uppercase() ?: "A"
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .let { base ->
                                        if (onUploadAvatarUri != null && !isUploadingAvatar) {
                                            base.clickable { avatarPicker.launch("image/*") }
                                        } else {
                                            base
                                        }
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .align(Alignment.Center)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(FlameOrange, FlameAmber)))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    if (!admin?.avatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(admin?.avatarUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = admin?.name ?: "Admin",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                        )
                                    }
                                    if (isUploadingAvatar) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.45f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                if (onUploadAvatarUri != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(21.dp)
                                            .align(Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .border(1.dp, DeepNavy, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = "Upload photo",
                                            tint = DeepNavy,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = admin?.name ?: "Admin",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = admin?.email ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                if (!admin?.phone.isNullOrBlank()) {
                                    Text(
                                        text = admin?.phone.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(AppRadius.pill),
                                color = FlameAmber.copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = admin?.roleLabel ?: "Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = { showOwnProfileSheet = true },
                            shape = RoundedCornerShape(AppRadius.md),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Password,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "প্রোফাইল ও পাসওয়ার্ড পরিবর্তন করুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Staff Account Management (Strictly Admin-only: Admin, Manager, Rider accounts)
        if (canManageAccounts) {
            item(key = "account_management_header") {
                AppCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ManageAccounts,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "অ্যাকাউন্ট ম্যানেজমেন্ট (Account Management)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "অ্যাডমিন, ম্যানেজার ও রাইডার তৈরি, পাসওয়ার্ড ও অনুমতি নিয়ন্ত্রণ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onEvent(AdminDashboardEvent.LoadAccounts()) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh accounts")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val roleFilters = listOf(
                            "all" to "সব",
                            "admin" to "অ্যাডমিন",
                            "manager" to "ম্যানেজার",
                            "rider" to "রাইডার"
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(roleFilters) { (key, label) ->
                                FilterChip(
                                    selected = state.accountRoleFilter == key,
                                    onClick = { onEvent(AdminDashboardEvent.LoadAccounts(key)) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        AppButton(
                            text = "যোগ",
                            onClick = {
                                editingAccount = null
                                showStaffFormSheet = true
                            },
                            leadingIcon = Icons.Rounded.Add,
                            fillWidth = false
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when {
                        state.isLoadingAccounts && state.accounts.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            }
                        }

                        state.accountsError != null && state.accounts.isEmpty() -> {
                            Text(
                                text = state.accountsError.asString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        state.accounts.isEmpty() -> {
                            Text(
                                text = "কোনো অ্যাকাউন্ট পাওয়া যায়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        else -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.accounts.forEach { account ->
                                    StaffAccountRow(
                                        account = account,
                                        isBusy = state.busyAccountId == account.id,
                                        onToggleActive = { onEvent(AdminDashboardEvent.ToggleAccount(account.id)) },
                                        onEditClick = {
                                            editingAccount = account
                                            showStaffFormSheet = true
                                        },
                                        onDeleteClick = { deleteTarget = account }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Collapsible Granted Permissions Summary
        item(key = "permissions_card") {
            val permChevron by animateFloatAsState(
                targetValue = if (showPermissionsCard) 180f else 0f,
                label = "perm_chevron"
            )
            AppCard(contentPadding = PaddingValues(0.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPermissionsCard = !showPermissionsCard }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "আপনার অনুমতিসমূহ (${admin?.permissions?.size ?: 0})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.rotate(permChevron)
                    )
                }
                AnimatedVisibility(
                    visible = showPermissionsCard,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    FlowRow(
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (admin?.permissions?.sorted() ?: emptyList()).forEach { perm ->
                            Surface(
                                shape = RoundedCornerShape(AppRadius.pill),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = perm,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Web Dashboard shortcut
        item(key = "web_dashboard_link") {
            AppCard {
                Text(
                    text = "সম্পূর্ণ ওয়েব ড্যাশবোর্ড (Web Admin)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ব্যানার ও পণ্যের ছবি ক্রপ/আপলোড, ব্র্যান্ড ও ক্যাটাগরির জন্য ব্রাউজারে খুলুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                AppButton(
                    text = "ওয়েব ড্যাশবোর্ড খুলুন",
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(webDashboardUrl)))
                        }
                    },
                    variant = AppButtonVariant.Outlined,
                    leadingIcon = Icons.Rounded.OpenInBrowser
                )
            }
        }

        // 5. Appearance & Sign Out
        item(key = "appearance") {
            AppearancePreferenceCard(
                isDarkMode = isDarkMode,
                onToggleDarkMode = onToggleDarkMode
            )
        }

        item(key = "logout") {
            AppButton(
                text = "লগআউট করুন (Sign Out)",
                onClick = onLogout,
                isLoading = state.isLoggingOut,
                variant = AppButtonVariant.Outlined
            )
        }

        item(key = "version_footer") {
            Text(
                text = "গ্যাস ডেলিভারি ড্যাশবোর্ড · v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    // Own Profile & Change Password Bottom Sheet
    if (showOwnProfileSheet && admin != null) {
        OwnProfileBottomSheet(
            initialName = admin.name,
            initialPhone = admin.phone.orEmpty(),
            isSaving = state.isSavingProfile,
            onDismiss = { showOwnProfileSheet = false },
            onSubmit = { input ->
                onEvent(AdminDashboardEvent.UpdateOwnProfile(input))
                showOwnProfileSheet = false
            }
        )
    }

    // Add / Edit Staff Account Bottom Sheet
    if (showStaffFormSheet) {
        StaffAccountFormBottomSheet(
            existing = editingAccount,
            defaultsByRole = state.defaultsByRole,
            allowedByRole = state.allowedByRole,
            permissionLabels = state.permissionLabels,
            isSaving = state.isSavingAccount,
            onDismiss = { showStaffFormSheet = false },
            onSubmit = { input ->
                val target = editingAccount
                if (target == null) {
                    onEvent(AdminDashboardEvent.CreateAccount(input))
                } else {
                    onEvent(AdminDashboardEvent.UpdateAccount(target.id, input))
                }
                showStaffFormSheet = false
            }
        )
    }

    // Delete Confirmation Dialog
    val pendingDelete = deleteTarget
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("অ্যাকাউন্ট মুছে ফেলুন") },
            text = {
                Text("${pendingDelete.name} (${pendingDelete.email}) অ্যাকাউন্টটি স্থায়ীভাবে মুছে ফেলতে চান?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = pendingDelete.id
                        deleteTarget = null
                        onEvent(AdminDashboardEvent.DeleteAccount(id))
                    }
                ) {
                    Text("মুছে ফেলুন (Delete)", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun StaffAccountRow(
    account: AdminStaffAccount,
    isBusy: Boolean,
    onToggleActive: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val roleColor = when (account.role) {
        "admin" -> FlameOrange
        "manager" -> InfoBlue
        else -> SuccessGreen
    }

    Surface(
        shape = RoundedCornerShape(AppRadius.md),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = account.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (account.isSelf) {
                            Text(
                                text = "(আপনি)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = listOfNotNull(account.email, account.phone).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(AppRadius.pill),
                    color = roleColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = account.roleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = roleColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Switch(
                        checked = account.isActive,
                        enabled = !account.isSelf && !isBusy,
                        onCheckedChange = { onToggleActive() }
                    )
                    Text(
                        text = if (account.isActive) "সক্রিয়" else "বন্ধ",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (account.isActive) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onEditClick,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(AppRadius.md),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("এডিট", style = MaterialTheme.typography.labelMedium)
                    }
                    if (!account.isSelf) {
                        IconButton(
                            onClick = onDeleteClick,
                            enabled = !isBusy
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete account",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OwnProfileBottomSheet(
    initialName: String,
    initialPhone: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminUpdateProfileInput) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "প্রোফাইল ও পাসওয়ার্ড আপডেট",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("নাম (Name) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("ফোন নম্বর (Phone)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "পাসওয়ার্ড পরিবর্তন (ঐচ্ছিক — খালি রাখলে আগেরটাই থাকবে)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it; errorMsg = null },
                label = { Text("বর্তমান পাসওয়ার্ড (Current Password)") },
                singleLine = true,
                visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPasswords = !showPasswords }) {
                        Icon(if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it; errorMsg = null },
                label = { Text("নতুন পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)") },
                singleLine = true,
                visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AppButton(
                text = "পরিবর্তন সেভ করুন (Save)",
                isLoading = isSaving,
                onClick = {
                    val trimmedName = name.trim()
                    when {
                        trimmedName.isBlank() -> errorMsg = "নাম লিখুন।"
                        newPassword.isNotBlank() && currentPassword.isBlank() ->
                            errorMsg = "নতুন পাসওয়ার্ড দিতে বর্তমান পাসওয়ার্ড লিখুন।"
                        newPassword.isNotBlank() && newPassword.length < 6 ->
                            errorMsg = "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                        else -> onSubmit(
                            AdminUpdateProfileInput(
                                name = trimmedName,
                                phone = phone.trim().takeIf { it.isNotBlank() },
                                currentPassword = currentPassword.takeIf { newPassword.isNotBlank() },
                                newPassword = newPassword.takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffAccountFormBottomSheet(
    existing: AdminStaffAccount?,
    defaultsByRole: Map<String, List<String>>,
    allowedByRole: Map<String, List<String>>,
    permissionLabels: Map<String, String>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AdminSaveAccountInput) -> Unit
) {
    var role by remember(existing) { mutableStateOf(existing?.role ?: "rider") }
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var email by remember(existing) { mutableStateOf(existing?.email.orEmpty()) }
    var phone by remember(existing) { mutableStateOf(existing?.phone.orEmpty()) }
    var password by remember(existing) { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var selectedPermissions by remember(existing) {
        mutableStateOf(
            existing?.permissions ?: defaultsByRole["rider"]?.toSet() ?: emptySet()
        )
    }
    var showPermsAccordion by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val roleOptions = listOf(
        "rider" to "রাইডার (Rider)",
        "manager" to "ম্যানেজার (Manager)",
        "admin" to "অ্যাডমিন (Admin)"
    )
    val allowedForCurrentRole = allowedByRole[role].orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (existing == null) "নতুন অ্যাকাউন্ট তৈরি করুন" else "অ্যাকাউন্ট এডিট করুন",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(roleOptions) { (key, label) ->
                    FilterChip(
                        selected = role == key,
                        enabled = existing?.isSelf != true,
                        onClick = {
                            role = key
                            selectedPermissions = defaultsByRole[key]?.toSet() ?: emptySet()
                        },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("নাম (Full Name) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null },
                label = { Text("ইমেইল (Email) *") },
                placeholder = { Text("যেমন: rider2@gas.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("ফোন নম্বর (Phone)") },
                placeholder = { Text("017XXXXXXXX") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = null },
                label = {
                    Text(
                        if (existing == null) "পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর) *"
                        else "নতুন পাসওয়ার্ড (পরিবর্তন করতে চাইলে)"
                    )
                },
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Expandable Permission Manager Accordion inside the form
            if (allowedForCurrentRole.isNotEmpty() && role != "admin") {
                val permChevron by animateFloatAsState(
                    targetValue = if (showPermsAccordion) 180f else 0f,
                    label = "staff_perm_chevron"
                )
                Surface(
                    shape = RoundedCornerShape(AppRadius.md),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPermsAccordion = !showPermsAccordion }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "অনুমতি নিয়ন্ত্রণ (${selectedPermissions.count { it in allowedForCurrentRole }}/${allowedForCurrentRole.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.rotate(permChevron)
                            )
                        }
                        AnimatedVisibility(visible = showPermsAccordion) {
                            Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                                allowedForCurrentRole.forEach { permKey ->
                                    val checked = selectedPermissions.contains(permKey)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedPermissions = if (checked) {
                                                    selectedPermissions - permKey
                                                } else {
                                                    selectedPermissions + permKey
                                                }
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { isChecked ->
                                                selectedPermissions = if (isChecked) {
                                                    selectedPermissions + permKey
                                                } else {
                                                    selectedPermissions - permKey
                                                }
                                            }
                                        )
                                        Text(
                                            text = permissionLabels[permKey] ?: permKey,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            AppButton(
                text = if (existing == null) "অ্যাকাউন্ট তৈরি করুন (Create)" else "আপডেট সেভ করুন (Save)",
                isLoading = isSaving,
                onClick = {
                    val trimmedName = name.trim()
                    val trimmedEmail = email.trim().lowercase()
                    when {
                        trimmedName.isBlank() -> errorMsg = "নাম লিখুন।"
                        Validators.validateEmail(trimmedEmail) != null -> errorMsg = "সঠিক ইমেইল লিখুন।"
                        existing == null && password.length < 6 -> errorMsg = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                        existing != null && password.isNotBlank() && password.length < 6 ->
                            errorMsg = "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।"
                        else -> onSubmit(
                            AdminSaveAccountInput(
                                name = trimmedName,
                                email = trimmedEmail,
                                phone = phone.trim().takeIf { it.isNotBlank() },
                                role = role,
                                password = password.takeIf { it.isNotBlank() },
                                permissions = if (role == "admin") null else selectedPermissions.toList(),
                                isActive = existing?.isActive ?: true
                            )
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
