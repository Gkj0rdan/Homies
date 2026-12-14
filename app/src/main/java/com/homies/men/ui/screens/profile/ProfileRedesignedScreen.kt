package com.homies.men.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Support
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.User
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.data.remote.SocketManager
import com.homies.men.data.repository.PaymentRepository
import com.homies.men.ui.components.HomiesTopBarBrand
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.DarkThemePalette
import com.homies.men.ui.theme.HomiesCyan
import com.homies.men.ui.theme.HomiesElectricBlue
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesNavyBg
import com.homies.men.ui.theme.HomiesNavyBorder
import com.homies.men.ui.theme.HomiesNavyCard
import com.homies.men.ui.theme.HomiesOnAccent
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesThemeManager
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

private val PremiumAccentGold = Color(0xFFE8B949)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val paymentRepository: PaymentRepository,
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager,
    val toastManager: ToastManager
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set
    var walletBalance by mutableStateOf<Double?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isUpdatingProfile by mutableStateOf(false)
        private set

    var selectedLanguage by mutableStateOf("English")
    var pushNotificationsEnabled by mutableStateOf(true)
    var communityRepliesEnabled by mutableStateOf(true)
    var consultationAlertsEnabled by mutableStateOf(true)

    fun loadProfile() {
        viewModelScope.launch {
            isLoading = true
            user = tokenManager.getUser()
            runCatching { api.getMe().body()?.data }.getOrNull()?.let { fresh ->
                user = fresh
                tokenManager.updateUser(fresh)
            }
            paymentRepository.getWalletBalance().onSuccess { bal ->
                walletBalance = bal.balance
            }
            isLoading = false
        }
    }

    fun updateUsername(newUsername: String, onDone: () -> Unit) {
        val cleaned = newUsername.trim().removePrefix("@")
        if (cleaned.length < 3) {
            toastManager.show("Username must be at least 3 characters.", ToastType.Error)
            return
        }
        viewModelScope.launch {
            isUpdatingProfile = true
            try {
                val resp = api.updateProfile(UpdateProfileRequest(firstName = cleaned))
                if (resp.isSuccessful) {
                    val updated = resp.body()?.data ?: user?.copy(name = cleaned)
                    if (updated != null) {
                        user = updated
                        tokenManager.updateUser(updated)
                    }
                    toastManager.show("Profile identity updated!", ToastType.Success)
                    onDone()
                } else {
                    toastManager.show(resp.body()?.message ?: "Unable to update username.", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error updating profile.", ToastType.Error)
            } finally {
                isUpdatingProfile = false
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            socketManager.disconnect()
            tokenManager.clearSession()
            onLoggedOut()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileRedesignedScreen(
    onOpenCrisisHelp: () -> Unit,
    onEditHelps: () -> Unit,
    onEditInterests: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSubscription: () -> Unit,
    onLogoClick: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadProfile() }

    val user = viewModel.user
    val handle = user?.name?.trim()?.ifBlank { "homie" } ?: "homie"
    val avatarInitials = handle.take(2).uppercase().ifBlank { "HO" }

    var showEditIdentityDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showHelpSupportDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var policyDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Edit Anonymous Identity Dialog
    if (showEditIdentityDialog) {
        var draftHandle by remember(handle) { mutableStateOf(handle) }
        AlertDialog(
            onDismissRequest = { showEditIdentityDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Edit Anonymous Identity", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Choose how you appear across Homies. No real name or personal photo is required.",
                        color = HomiesSoftGrey,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = draftHandle,
                        onValueChange = { if (it.length <= 24) draftHandle = it },
                        singleLine = true,
                        label = { Text("Username") },
                        prefix = { Text("@", color = HomiesCyan) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HomiesElectricBlue,
                            unfocusedBorderColor = HomiesNavyBorder,
                            focusedTextColor = HomiesWhite,
                            unfocusedTextColor = HomiesWhite,
                            focusedLabelColor = HomiesElectricBlue,
                            unfocusedLabelColor = HomiesSoftGrey,
                            cursorColor = HomiesElectricBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateUsername(draftHandle) { showEditIdentityDialog = false }
                    },
                    enabled = !viewModel.isUpdatingProfile,
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesElectricBlue)
                ) {
                    Text(if (viewModel.isUpdatingProfile) "Saving..." else "Save", color = HomiesWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditIdentityDialog = false }) {
                    Text("Cancel", color = HomiesSoftGrey)
                }
            }
        )
    }

    // Notifications Preferences Dialog
    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Notification Preferences", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NotificationToggleRow(
                        label = "Push Notifications",
                        checked = viewModel.pushNotificationsEnabled,
                        onCheckedChange = { viewModel.pushNotificationsEnabled = it }
                    )
                    NotificationToggleRow(
                        label = "Community Replies & Pats",
                        checked = viewModel.communityRepliesEnabled,
                        onCheckedChange = { viewModel.communityRepliesEnabled = it }
                    )
                    NotificationToggleRow(
                        label = "Expert Consultation Alerts",
                        checked = viewModel.consultationAlertsEnabled,
                        onCheckedChange = { viewModel.consultationAlertsEnabled = it }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationsDialog = false
                    viewModel.toastManager.show("Notification preferences saved", ToastType.Success)
                }) {
                    Text("Done", color = HomiesElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Language Selection Dialog
    if (showLanguageDialog) {
        val languages = listOf("English", "Hindi (हिन्दी)", "Tamil (தமிழ்)", "Kannada (ಕನ್ನಡ)", "Telugu (తెలుగు)", "Malayalam (മലയാളം)")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Select Language", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    languages.forEach { lang ->
                        val shortName = lang.substringBefore(" ")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectedLanguage = shortName
                                    showLanguageDialog = false
                                    viewModel.toastManager.show("Language set to $shortName", ToastType.Success)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = viewModel.selectedLanguage == shortName,
                                onClick = {
                                    viewModel.selectedLanguage = shortName
                                    showLanguageDialog = false
                                    viewModel.toastManager.show("Language set to $shortName", ToastType.Success)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = HomiesElectricBlue,
                                    unselectedColor = HomiesSoftGrey
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(lang, color = HomiesWhite, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = HomiesSoftGrey)
                }
            }
        )
    }

    // Help & Support Dialog
    if (showHelpSupportDialog) {
        AlertDialog(
            onDismissRequest = { showHelpSupportDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Help & Support", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Need assistance with your account, wallet, or community experience?",
                        color = HomiesSoftGrey,
                        fontSize = 13.sp
                    )
                    SettingsMenuDialogRow(Icons.Outlined.HelpOutline, "FAQs & Getting Started") {
                        showHelpSupportDialog = false
                        policyDialogContent = "FAQs" to "1. How does anonymity work?\nYour community handle is separate from your private account credentials.\n\n2. How do consultations work?\nBook 30-minute private text consultations with verified experts using your Homies Wallet or UPI."
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Support, "Emergency Crisis Resources") {
                        showHelpSupportDialog = false
                        onOpenCrisisHelp()
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Info, "Report a Technical Issue") {
                        showHelpSupportDialog = false
                        viewModel.toastManager.show("Support ticket opened. Our team will follow up.", ToastType.Success)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpSupportDialog = false }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Account Settings Dialog (Edit Account, Community Guidelines, About, Terms, Privacy, Logout)
    if (showSettingsDialog) {
        val settingsContext = LocalContext.current
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = HomiesNavyCard,
            title = { Text("Account & Settings", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Dark Mode Shade selector (live preview across the entire app)
                    Text(
                        text = "Dark Mode Shade",
                        color = HomiesSoftGrey,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DarkThemePalette.entries.forEach { palette ->
                            val selected = HomiesThemeManager.isDarkMode && HomiesThemeManager.darkPalette == palette
                            Surface(
                                color = palette.bg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) HomiesCyan else palette.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { HomiesThemeManager.setDarkPalette(settingsContext, palette) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(palette.card)
                                            .border(
                                                width = 1.5.dp,
                                                color = if (selected) HomiesCyan else palette.border,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Selected",
                                                tint = HomiesCyan,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = palette.label,
                                        color = HomiesOnAccent,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = HomiesNavyBorder, modifier = Modifier.padding(vertical = 6.dp))
                    SettingsMenuDialogRow(Icons.Outlined.PersonOutline, "Edit Account Details") {
                        showSettingsDialog = false
                        showEditIdentityDialog = true
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Gavel, "Community Guidelines") {
                        showSettingsDialog = false
                        policyDialogContent = "Community Guidelines" to "Homies is a respectful, judgment-free space for men. Be supportive, protect privacy, and report harmful behavior."
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Info, "About Homies") {
                        showSettingsDialog = false
                        policyDialogContent = "About Homies" to "Homies – Men Ki Baat is a community and verified expert support platform built for men's mental well-being, growth, and everyday guidance."
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Description, "Terms & Conditions") {
                        showSettingsDialog = false
                        policyDialogContent = "Terms & Conditions" to "By using Homies, you agree to abide by our community standards, consultation billing terms, and platform usage policies."
                    }
                    SettingsMenuDialogRow(Icons.Outlined.Policy, "Privacy Policy") {
                        showSettingsDialog = false
                        policyDialogContent = "Privacy Policy" to "Your public community handle is kept separate from private account credentials. Account data is securely handled for authentication, moderation, and legal compliance."
                    }
                    HorizontalDivider(color = HomiesNavyBorder, modifier = Modifier.padding(vertical = 6.dp))
                    SettingsMenuDialogRow(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        label = "Logout",
                        tint = HomiesError
                    ) {
                        showSettingsDialog = false
                        viewModel.logout(onLoggedOut)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Close", color = HomiesSoftGrey)
                }
            }
        )
    }

    policyDialogContent?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { policyDialogContent = null },
            containerColor = HomiesNavyCard,
            title = { Text(title, color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = { Text(body, color = HomiesSoftGrey, fontSize = 14.sp, lineHeight = 20.sp) },
            confirmButton = {
                TextButton(onClick = { policyDialogContent = null }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // A. Unified Top Brand Header (60dp height, pixel-locked with Social, Evolve, Seek Help, Experts)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomiesTopBarBrand(onClick = onLogoClick)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { showNotificationsDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = HomiesWhite,
                        modifier = Modifier.size(24.dp)
                    )
                    if (viewModel.pushNotificationsEnabled) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(HomiesError)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Account Settings",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { showSettingsDialog = true }
                )
            }
        }

        val context = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 118.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // B & C. Option 1 Atmospheric Profile Hero Banner (PROFILE + cyan bar, Crisis Help + Theme Toggle, Centered Overlapping Avatar)
            val heroDarkScrim = Color(0xFF061426)
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.profile_hero_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )

                // Vertical scrim: subtle top blend + vibrant aurora center + seamless bottom fade into HomiesNavyBg
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to heroDarkScrim.copy(alpha = 0.62f),
                                    0.22f to heroDarkScrim.copy(alpha = 0.16f),
                                    0.58f to heroDarkScrim.copy(alpha = 0.42f),
                                    0.82f to HomiesNavyBg.copy(alpha = 0.90f),
                                    1.0f to HomiesNavyBg
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Row: PROFILE + cyan underline on left; Crisis Help + Theme Toggle stacked on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.padding(top = 2.dp)) {
                            Text(
                                text = "PROFILE",
                                color = HomiesOnAccent.copy(alpha = 0.95f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 4.5.sp
                            )
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF16C9E8))
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Crisis Help Pill
                            Surface(
                                color = Color(0xCC0A1C33),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.2.dp, Color(0xFFFF5C6C).copy(alpha = 0.78f)),
                                modifier = Modifier.clickable(onClick = onOpenCrisisHelp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🚨", fontSize = 13.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Crisis Help",
                                        color = HomiesOnAccent,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Dark / Light Theme Toggle right below Crisis Help
                            ThemeModeTogglePill(
                                isDarkMode = HomiesThemeManager.isDarkMode,
                                onToggle = { HomiesThemeManager.toggle(context) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Centered Glowing Avatar + Edit Badge
                    Box(
                        modifier = Modifier
                            .size(98.dp)
                            .clickable { showEditIdentityDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(94.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = CircleShape,
                                    ambientColor = Color(0xFF16C9E8),
                                    spotColor = Color(0xFF079BFA)
                                )
                                .clip(CircleShape)
                                .background(Color(0xFF0A1D33))
                                .border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(listOf(Color(0xFF16C9E8), Color(0xFF079BFA))),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!user?.profileImage.isNullOrBlank()) {
                                AsyncImage(
                                    model = user?.profileImage,
                                    contentDescription = "Member avatar",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = avatarInitials,
                                    color = HomiesOnAccent,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Edit avatar badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF123052))
                                .border(1.5.dp, Color(0xFF079BFA), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Identity",
                                tint = HomiesOnAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "@$handle",
                        color = HomiesWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { showEditIdentityDialog = true }
                    )

                    Spacer(Modifier.height(6.dp))

                    Surface(
                        color = HomiesNavyCard.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HomiesNavyBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Homies Member",
                                color = HomiesSoftGrey,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Verified Member",
                                tint = HomiesCyan,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

            // D. My Wallet Card (Real backend balance)
            val formattedBalance = viewModel.walletBalance?.let { bal ->
                "₹${NumberFormat.getNumberInstance(Locale("en", "IN")).format(bal.toInt())}"
            }
            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenWallet)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = HomiesCyan,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Wallet", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Available Balance", color = HomiesSoftGrey, fontSize = 12.sp)
                    }
                    if (viewModel.isLoading && formattedBalance == null) {
                        CircularProgressIndicator(color = HomiesCyan, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Text(
                            text = formattedBalance ?: "₹0",
                            color = HomiesWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Wallet",
                        tint = HomiesSoftGrey,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // E. Homies Premium Subscription Card
            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSubscription)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        tint = PremiumAccentGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Homies Premium Subscription",
                            color = HomiesWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text("Unlock exclusive features", color = HomiesSoftGrey, fontSize = 12.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PremiumAccentGold)
                    ) {
                        Text(
                            text = "Upgrade",
                            color = PremiumAccentGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Subscription",
                        tint = HomiesSoftGrey,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // F. Interests Section
            ProfilePreferenceSection(
                icon = Icons.Outlined.TrackChanges,
                title = "Interests",
                items = user?.interests.orEmpty(),
                addButtonLabel = "Add Interest",
                onEdit = onEditInterests
            )

            Spacer(Modifier.height(20.dp))

            // G. Areas Where I Need Help Section
            ProfilePreferenceSection(
                icon = Icons.Outlined.Support,
                title = "Areas Where I Need Help",
                items = user?.helps.orEmpty(),
                addButtonLabel = "Add Topic",
                onEdit = onEditHelps
            )

            Spacer(Modifier.height(22.dp))

            // H. Settings & Support Grouped Card (3 exact rows: Notifications, Language, Help & Support)
            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsGroupRow(
                        icon = Icons.Outlined.Notifications,
                        label = "Notifications",
                        onClick = { showNotificationsDialog = true }
                    )
                    HorizontalDivider(
                        color = HomiesNavyBorder.copy(alpha = 0.65f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    SettingsGroupRow(
                        icon = Icons.Outlined.Language,
                        label = "Language",
                        trailingValue = viewModel.selectedLanguage,
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(
                        color = HomiesNavyBorder.copy(alpha = 0.65f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    SettingsGroupRow(
                        icon = Icons.Outlined.HelpOutline,
                        label = "Help & Support",
                        onClick = { showHelpSupportDialog = true }
                    )
                }
            }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfilePreferenceSection(
    icon: ImageVector,
    title: String,
    items: List<String>,
    addButtonLabel: String,
    onEdit: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, color = HomiesWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable(onClick = onEdit)
                    .padding(4.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Edit", color = HomiesCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { tag ->
                Surface(
                    color = HomiesNavyCard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, HomiesNavyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = chipIconFor(tag),
                            contentDescription = null,
                            tint = HomiesSoftGrey,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tag, color = HomiesWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // + Add Interest / + Add Topic pill
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier.clickable(onClick = onEdit)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(addButtonLabel, color = HomiesSoftGrey, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }

            trailingContent?.invoke()
        }
    }
}

@Composable
private fun ThemeModeTogglePill(
    isDarkMode: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = Color(0xCC0A1C33),
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            if (isDarkMode) Color(0xFF16C9E8).copy(alpha = 0.55f) else Color(0xFFFFC107).copy(alpha = 0.70f)
        ),
        modifier = Modifier.clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                contentDescription = if (isDarkMode) "Dark Mode" else "Light Mode",
                tint = if (isDarkMode) Color(0xFF16C9E8) else Color(0xFFFFC107),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isDarkMode) "Dark" else "Light",
                color = HomiesOnAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isDarkMode) Color(0xFF079BFA) else Color(0xFFFFC107).copy(alpha = 0.28f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isDarkMode) Color(0xFF16C9E8) else Color(0xFFFFC107),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(2.dp),
                contentAlignment = if (isDarkMode) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(if (isDarkMode) HomiesOnAccent else Color(0xFFFFC107))
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    label: String,
    trailingValue: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = HomiesWhite, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = HomiesWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                color = HomiesSoftGrey,
                fontSize = 13.sp,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = HomiesSoftGrey,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsMenuDialogRow(
    icon: ImageVector,
    label: String,
    tint: Color = HomiesWhite,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = HomiesWhite, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = HomiesWhite,
                checkedTrackColor = HomiesElectricBlue,
                uncheckedThumbColor = HomiesSoftGrey,
                uncheckedTrackColor = HomiesNavyBg
            )
        )
    }
}

private fun chipIconFor(label: String): ImageVector {
    return when {
        label.contains("fit", ignoreCase = true) || label.contains("sport", ignoreCase = true) -> Icons.Outlined.FitnessCenter
        label.contains("tech", ignoreCase = true) -> Icons.Outlined.Computer
        label.contains("career", ignoreCase = true) || label.contains("work", ignoreCase = true) -> Icons.Outlined.WorkOutline
        label.contains("balance", ignoreCase = true) || label.contains("legal", ignoreCase = true) -> Icons.Outlined.Balance
        label.contains("mental", ignoreCase = true) || label.contains("anxiety", ignoreCase = true) -> Icons.Outlined.Psychology
        else -> Icons.Default.Check
    }
}
