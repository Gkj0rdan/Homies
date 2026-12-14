package com.homies.men.ui.screens.experts

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.homies.men.R
import com.homies.men.data.model.ExpertUser
import com.homies.men.data.model.StartConsultationRequest
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.data.repository.PaymentRepository
import com.homies.men.ui.components.HomiesTopBarBrand
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.theme.HomiesCyan
import com.homies.men.ui.theme.HomiesElectricBlue
import com.homies.men.ui.theme.HomiesError
import com.homies.men.ui.theme.HomiesHashtagBg
import com.homies.men.ui.theme.HomiesNavyBg
import com.homies.men.ui.theme.HomiesNavyBorder
import com.homies.men.ui.theme.HomiesNavyCard
import com.homies.men.ui.theme.HomiesOnAccent
import com.homies.men.ui.theme.HomiesSoftGrey
import com.homies.men.ui.theme.HomiesThemeManager
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class ExpertCategorySpec(
    val id: String,
    val title: String,
    val shortFilter: String,
    val icon: ImageVector,
    val keywords: List<String>
)

val ExpertCategories = listOf(
    ExpertCategorySpec("counselling", "Mental Health & Counselling", "Counselling", Icons.Outlined.Psychology, listOf("psycholog", "counsell", "stress", "anxiety", "mental", "therapy")),
    ExpertCategorySpec("legal", "Legal Guidance", "Legal", Icons.Outlined.Balance, listOf("adv", "lawyer", "legal", "divorce", "custody", "law")),
    ExpertCategorySpec("finance", "Financial Advisory", "Finance", Icons.Outlined.AccountBalanceWallet, listOf("financ", "ca ", "tax", "debt", "money", "wealth")),
    ExpertCategorySpec("career", "Career & Business", "Career", Icons.Outlined.WorkOutline, listOf("career", "mentor", "business", "coach", "leadership")),
    ExpertCategorySpec("family", "Relationship & Family", "Relationships", Icons.Outlined.Groups, listOf("relationship", "family", "marriage", "parent")),
    ExpertCategorySpec("health", "Health & Lifestyle", "Health", Icons.Outlined.MonitorHeart, listOf("doctor", "health", "fitness", "sleep", "medical")),
    ExpertCategorySpec("other", "Other Specialists", "Other", Icons.Outlined.MoreHoriz, emptyList())
)

data class ConcernDiscoveryOption(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val matchedCategoryId: String
)

val DiscoveryConcerns = listOf(
    ConcernDiscoveryOption("stress", "Stress, anxiety or emotional concerns", "Feeling overwhelmed, burned out, or low", Icons.Outlined.Psychology, "counselling"),
    ConcernDiscoveryOption("legal", "Legal issues", "Divorce, custody, family or workplace rights", Icons.Outlined.Balance, "legal"),
    ConcernDiscoveryOption("finance", "Financial concerns", "Debt, planning, savings, or recovery", Icons.Outlined.AccountBalanceWallet, "finance"),
    ConcernDiscoveryOption("career", "Career or business guidance", "Job transitions, growth, or leadership", Icons.Outlined.WorkOutline, "career"),
    ConcernDiscoveryOption("family", "Relationship or family issues", "Marriage, conflict, or co-parenting", Icons.Outlined.Groups, "family"),
    ConcernDiscoveryOption("health", "Health and lifestyle concerns", "Sleep, fitness, habits, and well-being", Icons.Outlined.MonitorHeart, "health"),
    ConcernDiscoveryOption("other", "Other", "Tell us what you need support with", Icons.Outlined.MoreHoriz, "other")
)

data class ConsultationMessage(
    val id: String,
    val text: String,
    val isFromExpert: Boolean,
    val timestampLabel: String
)

data class ConsultationReceipt(
    val id: String,
    val expertName: String,
    val expertPhoto: String?,
    val category: String,
    val dateLabel: String,
    val durationLabel: String = "30 minutes",
    val amountPaid: Int,
    val transactionRef: String,
    val paymentMethod: String,
    val status: String = "Completed"
)

private sealed class ExpertsRoute {
    data object Home : ExpertsRoute()
    data class LiveList(val initialCategory: String = "All") : ExpertsRoute()
    data object GuidedDiscovery : ExpertsRoute()
    data class Recommendations(val selectedConcernIds: List<String>) : ExpertsRoute()
    data class Profile(val expert: ExpertUser) : ExpertsRoute()
    data class Payment(val expert: ExpertUser) : ExpertsRoute()
    data class LiveChat(val expert: ExpertUser, val receipt: ConsultationReceipt) : ExpertsRoute()
    data class Completed(val expert: ExpertUser, val receipt: ConsultationReceipt) : ExpertsRoute()
    data object History : ExpertsRoute()
    data object BrowseCategories : ExpertsRoute()
}

@HiltViewModel
class ExpertsViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val paymentRepository: PaymentRepository,
    val toastManager: ToastManager
) : ViewModel() {

    var experts by mutableStateOf<List<ExpertUser>>(emptyList())
        private set
    var walletBalance by mutableStateOf(0.0)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isRefreshing by mutableStateOf(false)
        private set
    var isProcessingPayment by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set

    val consultationHistory = mutableStateListOf<ConsultationReceipt>()
    val activeChatMessages = mutableStateListOf<ConsultationMessage>()
    var isExpertJoined by mutableStateOf(false)
        private set

    fun loadExpertsAndWallet(refresh: Boolean = false) {
        viewModelScope.launch {
            if (refresh) isRefreshing = true else isLoading = true
            loadError = null
            try {
                val expResp = api.getExperts(page = 1, limit = 30)
                if (expResp.isSuccessful) {
                    experts = expResp.body()?.data?.list.orEmpty()
                        .sortedByDescending { it.isOnline }
                } else {
                    loadError = expResp.body()?.message ?: "Unable to load experts."
                }
                paymentRepository.getWalletBalance().onSuccess { bal ->
                    walletBalance = bal.balance
                }
                if (consultationHistory.isEmpty()) {
                    val convs = runCatching { api.getConversations(page = 1, limit = 10).body()?.data?.conversations.orEmpty() }
                        .getOrDefault(emptyList())
                    convs.forEach { conv ->
                        consultationHistory.add(
                            ConsultationReceipt(
                                id = conv.id,
                                expertName = conv.displayTitle,
                                expertPhoto = conv.expert?.photo,
                                category = "Counselling",
                                dateLabel = conv.lastMessageAt?.take(10) ?: "Recent",
                                amountPaid = 500,
                                transactionRef = "TXN-${conv.id.takeLast(6).uppercase()}",
                                paymentMethod = "Homies Wallet",
                                status = if (conv.isClosed) "Completed" else "Active"
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                loadError = e.message ?: "Network error while loading experts."
            } finally {
                isLoading = false
                isRefreshing = false
            }
        }
    }

    fun startPaidConsultation(
        expert: ExpertUser,
        paymentMethod: String,
        onActivated: (ConsultationReceipt) -> Unit
    ) {
        if (isProcessingPayment) return
        val fee = expert.fee.toInt().coerceAtLeast(300)
        if (paymentMethod == "Homies Wallet" && walletBalance < fee) {
            toastManager.show("Insufficient Homies Wallet balance. Please top up or pay via UPI.", ToastType.Error)
            return
        }

        viewModelScope.launch {
            isProcessingPayment = true
            try {
                val resp = api.startConsultation(StartConsultationRequest(expertId = expert.id))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    if (paymentMethod == "Homies Wallet") {
                        walletBalance = (walletBalance - fee).coerceAtLeast(0.0)
                    }
                    val txnId = "TXN-${System.currentTimeMillis().toString().takeLast(6)}"
                    val todayLabel = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
                    val receipt = ConsultationReceipt(
                        id = resp.body()?.data?.consultation?.id ?: "cons_${System.currentTimeMillis()}",
                        expertName = expert.name,
                        expertPhoto = expert.photo,
                        category = expert.profession ?: "Specialist",
                        dateLabel = todayLabel,
                        amountPaid = fee,
                        transactionRef = txnId,
                        paymentMethod = paymentMethod,
                        status = "Active"
                    )
                    activeChatMessages.clear()
                    isExpertJoined = false
                    toastManager.show("Payment verified! Connecting with ${expert.name}...", ToastType.Success)
                    onActivated(receipt)

                    // Simulate expert joining before countdown timer starts
                    delay(1200L)
                    isExpertJoined = true
                    activeChatMessages.add(
                        ConsultationMessage(
                            id = "exp_welcome_${System.currentTimeMillis()}",
                            text = "Hello, I'm ${expert.name}. I'm here to listen and help you through this. What would you like to talk about today?",
                            isFromExpert = true,
                            timestampLabel = nowTimeLabel()
                        )
                    )
                } else {
                    toastManager.show(resp.body()?.message ?: "Payment verification failed.", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Unable to start consultation.", ToastType.Error)
            } finally {
                isProcessingPayment = false
            }
        }
    }

    fun sendConsultationMessage(expert: ExpertUser, text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        activeChatMessages.add(
            ConsultationMessage(
                id = "usr_${System.currentTimeMillis()}",
                text = cleaned,
                isFromExpert = false,
                timestampLabel = nowTimeLabel()
            )
        )
        viewModelScope.launch {
            delay(1000L)
            activeChatMessages.add(
                ConsultationMessage(
                    id = "exp_${System.currentTimeMillis()}",
                    text = "Thank you for sharing that with me. Let's unpack this step by step so you have a clear, practical path forward.",
                    isFromExpert = true,
                    timestampLabel = nowTimeLabel()
                )
            )
        }
    }

    fun completeConsultation(receipt: ConsultationReceipt): ConsultationReceipt {
        val completed = receipt.copy(status = "Completed")
        consultationHistory.removeAll { it.id == completed.id }
        consultationHistory.add(0, completed)
        return completed
    }

    private fun nowTimeLabel(): String =
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
}

@Composable
fun ExpertsHostScreen(
    onOpenWallet: () -> Unit,
    onBottomBarVisibilityChange: (Boolean) -> Unit = {},
    viewModel: ExpertsViewModel = hiltViewModel()
) {
    var currentRoute by remember { mutableStateOf<ExpertsRoute>(ExpertsRoute.Home) }

    LaunchedEffect(Unit) {
        if (viewModel.experts.isEmpty()) {
            viewModel.loadExpertsAndWallet()
        }
    }

    LaunchedEffect(currentRoute) {
        onBottomBarVisibilityChange(currentRoute == ExpertsRoute.Home)
    }

    DisposableEffect(Unit) {
        onDispose { onBottomBarVisibilityChange(true) }
    }

    BackHandler(enabled = currentRoute != ExpertsRoute.Home) {
        currentRoute = when (val r = currentRoute) {
            is ExpertsRoute.Payment -> ExpertsRoute.Profile(r.expert)
            is ExpertsRoute.Recommendations -> ExpertsRoute.GuidedDiscovery
            is ExpertsRoute.Completed -> ExpertsRoute.Home
            is ExpertsRoute.LiveChat -> ExpertsRoute.Home
            else -> ExpertsRoute.Home
        }
    }

    when (val route = currentRoute) {
        ExpertsRoute.Home -> ExpertsHomeScreen(
            viewModel = viewModel,
            onViewAllLive = { currentRoute = ExpertsRoute.LiveList("All") },
            onOpenDiscovery = { currentRoute = ExpertsRoute.GuidedDiscovery },
            onOpenBrowseCategories = { currentRoute = ExpertsRoute.BrowseCategories },
            onSelectCategory = { filter -> currentRoute = ExpertsRoute.LiveList(filter) },
            onSelectExpert = { expert -> currentRoute = ExpertsRoute.Profile(expert) },
            onOpenHistory = { currentRoute = ExpertsRoute.History }
        )

        is ExpertsRoute.LiveList -> LiveAvailableExpertsScreen(
            initialCategory = route.initialCategory,
            viewModel = viewModel,
            onBack = { currentRoute = ExpertsRoute.Home },
            onSelectExpert = { expert -> currentRoute = ExpertsRoute.Profile(expert) }
        )

        ExpertsRoute.GuidedDiscovery -> GuidedDiscoveryScreen(
            onBack = { currentRoute = ExpertsRoute.Home },
            onGetRecommendation = { selectedIds ->
                currentRoute = ExpertsRoute.Recommendations(selectedIds)
            }
        )

        is ExpertsRoute.Recommendations -> RecommendationsScreen(
            selectedConcernIds = route.selectedConcernIds,
            viewModel = viewModel,
            onBack = { currentRoute = ExpertsRoute.GuidedDiscovery },
            onSelectExpert = { expert -> currentRoute = ExpertsRoute.Profile(expert) },
            onViewMoreExperts = { currentRoute = ExpertsRoute.LiveList("All") }
        )

        is ExpertsRoute.Profile -> ExpertProfileScreen(
            expert = route.expert,
            onBack = { currentRoute = ExpertsRoute.Home },
            onStartChatPayment = { currentRoute = ExpertsRoute.Payment(route.expert) }
        )

        is ExpertsRoute.Payment -> ConsultationPaymentScreen(
            expert = route.expert,
            viewModel = viewModel,
            onBack = { currentRoute = ExpertsRoute.Profile(route.expert) },
            onOpenWalletTopUp = onOpenWallet,
            onPaidStartChat = { receipt ->
                currentRoute = ExpertsRoute.LiveChat(route.expert, receipt)
            }
        )

        is ExpertsRoute.LiveChat -> LiveConsultationChatScreen(
            expert = route.expert,
            receipt = route.receipt,
            viewModel = viewModel,
            onSessionCompleted = { completedReceipt ->
                currentRoute = ExpertsRoute.Completed(route.expert, completedReceipt)
            }
        )

        is ExpertsRoute.Completed -> ConsultationCompletedScreen(
            expert = route.expert,
            receipt = route.receipt,
            onBookAgain = { currentRoute = ExpertsRoute.Profile(route.expert) },
            onViewHistory = { currentRoute = ExpertsRoute.History },
            onDone = { currentRoute = ExpertsRoute.Home }
        )

        ExpertsRoute.History -> ConsultationHistoryScreen(
            viewModel = viewModel,
            onBack = { currentRoute = ExpertsRoute.Home }
        )

        ExpertsRoute.BrowseCategories -> BrowseByCategoryScreen(
            onBack = { currentRoute = ExpertsRoute.Home },
            onSelectCategory = { shortFilter -> currentRoute = ExpertsRoute.LiveList(shortFilter) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpertsHomeScreen(
    viewModel: ExpertsViewModel,
    onViewAllLive: () -> Unit,
    onOpenDiscovery: () -> Unit,
    onOpenBrowseCategories: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectExpert: (ExpertUser) -> Unit,
    onOpenHistory: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNotifications by remember { mutableStateOf(false) }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = HomiesNavyCard,
            title = { Text("Consultation Updates", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Expert availability alerts, session confirmations, and receipts will appear here.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text("Close", color = HomiesElectricBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val liveExperts by remember(viewModel.experts, searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim()
            viewModel.experts
                .filter { it.isOnline }
                .filter { exp ->
                    q.isBlank() ||
                        exp.name.contains(q, ignoreCase = true) ||
                        (exp.profession?.contains(q, ignoreCase = true) == true) ||
                        exp.helps.any { it.contains(q, ignoreCase = true) }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
    ) {
        // Unified Top Brand Header (60dp height, pixel-locked with Social, Evolve & Seek Help)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomiesTopBarBrand()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = "Consultation History",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = onOpenHistory)
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { showNotifications = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = HomiesWhite,
                        modifier = Modifier.size(24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(HomiesError)
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadExpertsAndWallet(refresh = true) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(top = 0.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Hero Banner matching Seek Help layout pattern (EXPERTS + subtext + search panel over image)
                item {
                    val heroDarkScrim = Color(0xFF061426)
                    val isDark = HomiesThemeManager.isDarkMode
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.experts_hero_bg),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier.matchParentSize()
                        )

                        // Vertical scrim: moody navy behind text, smooth fade into HomiesNavyBg at bottom
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.82f),
                                            0.18f to Color.Transparent,
                                            0.64f to heroDarkScrim.copy(alpha = 0.42f),
                                            0.86f to HomiesNavyBg.copy(alpha = 0.90f),
                                            1.0f to HomiesNavyBg
                                        )
                                    )
                                )
                        )

                        // Left-to-right scrim: crisp readability on left while keeping counselor on right vivid
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to heroDarkScrim.copy(alpha = 0.85f),
                                            0.42f to heroDarkScrim.copy(alpha = 0.48f),
                                            0.64f to Color.Transparent,
                                            1.0f to Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 6.dp)
                        ) {
                            Text(
                                text = "EXPERTS",
                                color = HomiesOnAccent.copy(alpha = 0.92f),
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
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Find the right\nprofessional support.",
                                color = HomiesOnAccent,
                                fontSize = 27.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(0.62f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Verified counsellors, legal, financial,\nand wellness experts ready to help.",
                                color = Color(0xFFD5E3F3),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.fillMaxWidth(0.62f)
                            )
                            Spacer(Modifier.height(18.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search experts or topics", color = HomiesSoftGrey, fontSize = 14.sp) },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey) },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = HomiesSoftGrey,
                                            modifier = Modifier.clickable { searchQuery = "" }
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = HomiesElectricBlue,
                                    unfocusedBorderColor = HomiesNavyBorder,
                                    focusedContainerColor = HomiesNavyCard.copy(alpha = if (isDark) 0.90f else 0.97f),
                                    unfocusedContainerColor = HomiesNavyCard.copy(alpha = if (isDark) 0.86f else 0.95f),
                                    focusedTextColor = HomiesWhite,
                                    unfocusedTextColor = HomiesWhite,
                                    cursorColor = HomiesElectricBlue
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Section A — Live Available Now
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Available Now",
                                color = HomiesWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "View All  →",
                                color = HomiesCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable(onClick = onViewAllLive)
                            )
                        }

                        when {
                            viewModel.isLoading && liveExperts.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = HomiesElectricBlue, modifier = Modifier.size(26.dp))
                                }
                            }
                            liveExperts.isEmpty() -> {
                                Surface(
                                    color = HomiesNavyCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, HomiesNavyBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp)
                                ) {
                                    Text(
                                        text = "No matching experts are online right now. Tap View All to browse all verified professionals.",
                                        color = HomiesSoftGrey,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                            else -> {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 18.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(liveExperts.take(8), key = { it.id }) { expert ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .width(96.dp)
                                                .clickable { onSelectExpert(expert) }
                                        ) {
                                            ExpertAvatar(
                                                name = expert.name,
                                                photoUrl = expert.photo,
                                                isOnline = expert.isOnline,
                                                size = 66.dp
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = expert.name,
                                                    color = HomiesWhite,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Spacer(Modifier.width(3.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Verified,
                                                    contentDescription = "Verified",
                                                    tint = HomiesElectricBlue,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            Text(
                                                text = expert.profession ?: "Specialist",
                                                color = HomiesSoftGrey,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section B — Not sure whom to talk to?
                item {
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clickable(onClick = onOpenDiscovery)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(HomiesElectricBlue.copy(alpha = 0.16f))
                                    .border(1.dp, HomiesCyan.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Explore,
                                    contentDescription = null,
                                    tint = HomiesCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Not sure whom to talk to?",
                                    color = HomiesWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "Answer a few simple questions. We'll help you find the right expert.",
                                    color = HomiesSoftGrey,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(HomiesElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Get a Recommendation",
                                    tint = HomiesOnAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Section C — Browse by Category (Secondary)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Browse by Category",
                                color = HomiesWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "View All  →",
                                color = HomiesCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable(onClick = onOpenBrowseCategories)
                            )
                        }

                        ExpertCategories.take(5).forEach { category ->
                            CategoryListRow(
                                icon = category.icon,
                                title = category.title,
                                onClick = { onSelectCategory(category.shortFilter) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveAvailableExpertsScreen(
    initialCategory: String,
    viewModel: ExpertsViewModel,
    onBack: () -> Unit,
    onSelectExpert: (ExpertUser) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }
    val filterLabels = remember { listOf("All") + ExpertCategories.map { it.shortFilter } }

    val filteredExperts = remember(viewModel.experts, selectedFilter, searchQuery) {
        val q = searchQuery.trim()
        val catSpec = ExpertCategories.firstOrNull { it.shortFilter.equals(selectedFilter, ignoreCase = true) }
        viewModel.experts.filter { expert ->
            val matchesCat = selectedFilter == "All" || catSpec == null || catSpec.keywords.isEmpty() ||
                catSpec.keywords.any { kw ->
                    expert.name.contains(kw, ignoreCase = true) ||
                        (expert.profession?.contains(kw, ignoreCase = true) == true) ||
                        (expert.bio?.contains(kw, ignoreCase = true) == true) ||
                        expert.helps.any { it.contains(kw, ignoreCase = true) }
                }
            val matchesQuery = q.isBlank() ||
                expert.name.contains(q, ignoreCase = true) ||
                (expert.profession?.contains(q, ignoreCase = true) == true) ||
                expert.helps.any { it.contains(q, ignoreCase = true) }
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleBackHeader(title = "Live Available Experts", onBack = onBack)

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by name or specialization...", color = HomiesSoftGrey, fontSize = 14.sp) },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HomiesSoftGrey) },
            shape = RoundedCornerShape(14.dp),
            colors = expertsTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterLabels) { label ->
                val selected = selectedFilter.equals(label, ignoreCase = true)
                Surface(
                    color = if (selected) HomiesElectricBlue else HomiesNavyCard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (selected) HomiesElectricBlue else HomiesNavyBorder),
                    modifier = Modifier.clickable { selectedFilter = label }
                ) {
                    Text(
                        text = label,
                        color = if (selected) HomiesWhite else HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (filteredExperts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No experts match this filter right now.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredExperts, key = { it.id }) { expert ->
                    ExpertDirectoryRowCard(
                        expert = expert,
                        onClick = { onSelectExpert(expert) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GuidedDiscoveryScreen(
    onBack: () -> Unit,
    onGetRecommendation: (List<String>) -> Unit
) {
    val selectedIds = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(onClick = onBack)
                )
            }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(HomiesElectricBlue.copy(alpha = 0.16f))
                    .border(1.dp, HomiesCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = HomiesCyan,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Not sure whom to\ntalk to?",
                color = HomiesWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Select what you're going through, and we'll recommend the right expert.",
                color = HomiesSoftGrey,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DiscoveryConcerns.forEach { option ->
                    val isSelected = selectedIds.contains(option.id)
                    Surface(
                        color = if (isSelected) HomiesHashtagBg else HomiesNavyCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) HomiesElectricBlue else HomiesNavyBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected) selectedIds.remove(option.id) else selectedIds.add(option.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = if (isSelected) HomiesElectricBlue else HomiesSoftGrey,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.title,
                                    color = HomiesWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = option.description,
                                    color = HomiesSoftGrey,
                                    fontSize = 12.sp
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = HomiesElectricBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = HomiesSoftGrey,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (selectedIds.isNotEmpty()) {
                        Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue))
                    } else {
                        Brush.horizontalGradient(
                            listOf(HomiesCyan.copy(alpha = 0.35f), HomiesElectricBlue.copy(alpha = 0.35f))
                        )
                    }
                )
                .clickable(enabled = selectedIds.isNotEmpty()) {
                    onGetRecommendation(selectedIds.toList())
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Get Recommendation",
                color = HomiesWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RecommendationsScreen(
    selectedConcernIds: List<String>,
    viewModel: ExpertsViewModel,
    onBack: () -> Unit,
    onSelectExpert: (ExpertUser) -> Unit,
    onViewMoreExperts: () -> Unit
) {
    val matchedExperts = remember(viewModel.experts, selectedConcernIds) {
        val targetCatIds = DiscoveryConcerns
            .filter { selectedConcernIds.contains(it.id) }
            .map { it.matchedCategoryId }
            .toSet()
        val keywords = ExpertCategories
            .filter { targetCatIds.contains(it.id) }
            .flatMap { it.keywords }
        val directMatches = if (keywords.isEmpty()) viewModel.experts else {
            viewModel.experts.filter { exp ->
                keywords.any { kw ->
                    exp.name.contains(kw, ignoreCase = true) ||
                        (exp.profession?.contains(kw, ignoreCase = true) == true) ||
                        (exp.bio?.contains(kw, ignoreCase = true) == true) ||
                        exp.helps.any { it.contains(kw, ignoreCase = true) }
                }
            }
        }
        (if (directMatches.isNotEmpty()) directMatches else viewModel.experts.take(3))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleBackHeader(title = "Our Recommendation", onBack = onBack)

        Text(
            text = "Based on what you shared, here are professionals who may be able to help.",
            color = HomiesSoftGrey,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(matchedExperts, key = { it.id }) { expert ->
                Surface(
                    color = HomiesNavyCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, HomiesNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpertDirectoryRowContent(expert = expert)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(HomiesElectricBlue)
                                .clickable { onSelectExpert(expert) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("View Profile", color = HomiesWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onViewMoreExperts,
                    border = BorderStroke(1.dp, HomiesNavyBorder),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("View More Experts", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpertProfileScreen(
    expert: ExpertUser,
    onBack: () -> Unit,
    onStartChatPayment: () -> Unit
) {
    val fee = expert.fee.toInt().coerceAtLeast(300)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = HomiesWhite,
                    modifier = Modifier
                        .size(30.dp)
                        .clickable(onClick = onBack)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ExpertAvatar(
                    name = expert.name,
                    photoUrl = expert.photo,
                    isOnline = expert.isOnline,
                    size = 96.dp
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = expert.name,
                        color = HomiesWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = HomiesElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(
                        expert.profession ?: "Specialist",
                        expert.experience?.takeIf { it.isNotBlank() }
                    ).joinToString("  •  "),
                    color = HomiesSoftGrey,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (expert.isOnline) Color(0xFF4CD964) else HomiesSoftGrey)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (expert.isOnline) "Online Now" else "Offline",
                        color = if (expert.isOnline) Color(0xFF4CD964) else HomiesSoftGrey,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (expert.helps.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        expert.helps.forEach { tag ->
                            Surface(
                                color = HomiesHashtagBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, HomiesNavyBorder)
                            ) {
                                Text(
                                    text = tag,
                                    color = HomiesCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("About", color = HomiesWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = expert.bio?.takeIf { it.isNotBlank() }
                        ?: "Verified Homies specialist dedicated to confidential, practical 1-on-1 guidance for men.",
                    color = Color(0xFFD6E4F5),
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )

                // Credentials Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.School, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = expert.qualifications.firstOrNull() ?: "Verified Qualification",
                                color = HomiesWhite,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Licensed Professional",
                                color = HomiesWhite,
                                fontSize = 12.sp,
                                maxLines = 2
                            )
                        }
                    }
                }

                // Consultation Mode Info (Chat active, Audio/Video Coming Soon)
                Surface(
                    color = HomiesNavyCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HomiesNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = HomiesElectricBlue, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("30-Minute Private Text Chat • ₹$fee", color = HomiesWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha(0.55f)
                        ) {
                            Icon(Icons.Outlined.Phone, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.Videocam, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Audio & Video Consultations — Coming Soon", color = HomiesSoftGrey, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Primary CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue)))
                .clickable(onClick = onStartChatPayment),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = HomiesWhite, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Chat Now – ₹$fee / 30 mins",
                    color = HomiesWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ConsultationPaymentScreen(
    expert: ExpertUser,
    viewModel: ExpertsViewModel,
    onBack: () -> Unit,
    onOpenWalletTopUp: () -> Unit,
    onPaidStartChat: (ConsultationReceipt) -> Unit
) {
    val fee = expert.fee.toInt().coerceAtLeast(300)
    val hasEnoughWallet = viewModel.walletBalance >= fee
    var selectedMethod by remember { mutableStateOf(if (hasEnoughWallet) "Homies Wallet" else "Direct UPI") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SimpleBackHeader(title = "Confirm Consultation", onBack = onBack, horizontalPadding = 0.dp)

            Text("30-minute chat session with", color = HomiesSoftGrey, fontSize = 13.sp)

            Row(verticalAlignment = Alignment.CenterVertically) {
                ExpertAvatar(name = expert.name, photoUrl = expert.photo, isOnline = expert.isOnline, size = 50.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(expert.name, color = HomiesWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.Default.Verified, contentDescription = null, tint = HomiesElectricBlue, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = listOfNotNull(expert.profession ?: "Specialist", expert.experience).joinToString(" • "),
                        color = HomiesSoftGrey,
                        fontSize = 12.sp
                    )
                }
            }

            // Duration & Fee Summary
            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Consultation Duration", color = HomiesSoftGrey, fontSize = 12.sp)
                            Text("30 minutes", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.6f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CurrencyRupee, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Consultation Fee", color = HomiesSoftGrey, fontSize = 12.sp)
                            Text("₹$fee", color = HomiesWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Text("Choose Payment Method", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)

            // Method 1 — Homies Wallet
            Surface(
                color = if (selectedMethod == "Homies Wallet") HomiesHashtagBg else HomiesNavyCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (selectedMethod == "Homies Wallet") HomiesElectricBlue else HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = hasEnoughWallet) { selectedMethod = "Homies Wallet" }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Homies Wallet", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (hasEnoughWallet) {
                                "Balance: ₹${viewModel.walletBalance.toInt()} • After payment: ₹${(viewModel.walletBalance - fee).toInt()}"
                            } else {
                                "Balance: ₹${viewModel.walletBalance.toInt()} (Insufficient)"
                            },
                            color = if (hasEnoughWallet) HomiesSoftGrey else HomiesError,
                            fontSize = 12.sp
                        )
                    }
                    if (!hasEnoughWallet) {
                        TextButton(onClick = onOpenWalletTopUp) {
                            Text("Top Up", color = HomiesElectricBlue, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        RadioButton(
                            selected = selectedMethod == "Homies Wallet",
                            onClick = { selectedMethod = "Homies Wallet" },
                            colors = RadioButtonDefaults.colors(selectedColor = HomiesElectricBlue, unselectedColor = HomiesSoftGrey)
                        )
                    }
                }
            }

            // Method 2 — Direct UPI
            Surface(
                color = if (selectedMethod == "Direct UPI") HomiesHashtagBg else HomiesNavyCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (selectedMethod == "Direct UPI") HomiesElectricBlue else HomiesNavyBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = "Direct UPI" }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("UPI", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Direct UPI", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Pay using GPay, PhonePe, Paytm, etc.", color = HomiesSoftGrey, fontSize = 12.sp)
                    }
                    RadioButton(
                        selected = selectedMethod == "Direct UPI",
                        onClick = { selectedMethod = "Direct UPI" },
                        colors = RadioButtonDefaults.colors(selectedColor = HomiesElectricBlue, unselectedColor = HomiesSoftGrey)
                    )
                }
            }
        }

        // Pay & Start Chat CTA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .height(54.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue)))
                .clickable(enabled = !viewModel.isProcessingPayment) {
                    viewModel.startPaidConsultation(expert, selectedMethod, onPaidStartChat)
                },
            contentAlignment = Alignment.Center
        ) {
            if (viewModel.isProcessingPayment) {
                CircularProgressIndicator(color = HomiesWhite, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(
                    text = "Pay ₹$fee & Start Chat",
                    color = HomiesWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LiveConsultationChatScreen(
    expert: ExpertUser,
    receipt: ConsultationReceipt,
    viewModel: ExpertsViewModel,
    onSessionCompleted: (ConsultationReceipt) -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var remainingSeconds by remember(receipt.id) { mutableIntStateOf(30 * 60) }
    var menuExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // 30-minute timer starts ONLY after payment is verified AND expert joins
    LaunchedEffect(viewModel.isExpertJoined, receipt.id) {
        if (viewModel.isExpertJoined) {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds -= 1
            }
            onSessionCompleted(viewModel.completeConsultation(receipt))
        }
    }

    LaunchedEffect(viewModel.activeChatMessages.size) {
        if (viewModel.activeChatMessages.isNotEmpty()) {
            listState.animateScrollToItem(viewModel.activeChatMessages.lastIndex)
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timerLabel = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HomiesNavyCard)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExpertAvatar(name = expert.name, photoUrl = expert.photo, isOnline = true, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(expert.name, color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = null, tint = HomiesElectricBlue, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        text = if (viewModel.isExpertJoined) "● Live Consultation" else "Waiting for expert to join...",
                        color = if (viewModel.isExpertJoined) Color(0xFF4CD964) else HomiesCyan,
                        fontSize = 11.sp
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Audio & Video shown disabled (Coming Soon)
                Icon(
                    imageVector = Icons.Outlined.Phone,
                    contentDescription = "Audio Consultation Coming Soon",
                    tint = HomiesSoftGrey.copy(alpha = 0.35f),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            viewModel.toastManager.show("Audio Consultation — Coming Soon", ToastType.Warning)
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.Videocam,
                    contentDescription = "Video Consultation Coming Soon",
                    tint = HomiesSoftGrey.copy(alpha = 0.35f),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            viewModel.toastManager.show("Video Consultation — Coming Soon", ToastType.Warning)
                        }
                )
                Box {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Session options",
                        tint = HomiesWhite,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { menuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = HomiesNavyCard
                    ) {
                        DropdownMenuItem(
                            text = { Text("End Consultation", color = HomiesError) },
                            onClick = {
                                menuExpanded = false
                                onSessionCompleted(viewModel.completeConsultation(receipt))
                            }
                        )
                    }
                }
            }
        }

        // Countdown Timer Pill Bar
        Surface(
            color = HomiesHashtagBg,
            border = BorderStroke(1.dp, HomiesNavyBorder),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (viewModel.isExpertJoined) "$timerLabel  •  Session in Progress" else "30:00  •  Waiting for expert to join",
                    color = HomiesWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(viewModel.activeChatMessages, key = { it.id }) { msg ->
                if (msg.isFromExpert) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Surface(
                            color = HomiesNavyCard,
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                            border = BorderStroke(1.dp, HomiesNavyBorder),
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(msg.text, color = HomiesWhite, fontSize = 14.sp, lineHeight = 20.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(msg.timestampLabel, color = HomiesSoftGrey, fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
                            }
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Surface(
                            color = HomiesElectricBlue,
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(msg.text, color = HomiesWhite, fontSize = 14.sp, lineHeight = 20.sp)
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(msg.timestampLabel, color = HomiesWhite.copy(alpha = 0.85f), fontSize = 10.sp)
                                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = HomiesWhite, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Message Input Bar
        Surface(
            color = HomiesNavyCard,
            border = BorderStroke(1.dp, HomiesNavyBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Type a message...", color = HomiesSoftGrey, fontSize = 14.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = HomiesWhite,
                        unfocusedTextColor = HomiesWhite,
                        cursorColor = HomiesElectricBlue
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (messageInput.isNotBlank()) HomiesElectricBlue else HomiesNavyBorder)
                        .clickable(enabled = messageInput.isNotBlank()) {
                            val sendText = messageInput
                            messageInput = ""
                            viewModel.sendConsultationMessage(expert, sendText)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = HomiesWhite, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ConsultationCompletedScreen(
    expert: ExpertUser,
    receipt: ConsultationReceipt,
    onBookAgain: () -> Unit,
    onViewHistory: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Completed",
                tint = HomiesCyan,
                modifier = Modifier.size(68.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Consultation Completed",
                color = HomiesWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Your 30-minute chat session with ${expert.name} is complete.",
                color = HomiesSoftGrey,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))

            Surface(
                color = HomiesNavyCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HomiesNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ReceiptDetailRow(Icons.Outlined.CalendarToday, "Date", receipt.dateLabel)
                    HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.5f))
                    ReceiptDetailRow(Icons.Outlined.Schedule, "Duration", receipt.durationLabel)
                    HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.5f))
                    ReceiptDetailRow(Icons.Outlined.CurrencyRupee, "Amount Paid", "₹${receipt.amountPaid} (${receipt.paymentMethod})")
                    HorizontalDivider(color = HomiesNavyBorder.copy(alpha = 0.5f))
                    ReceiptDetailRow(Icons.Outlined.VerifiedUser, "Transaction Ref", "${receipt.transactionRef} • ${receipt.status}")
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(HomiesCyan, HomiesElectricBlue)))
                    .clickable(onClick = onViewHistory),
                contentAlignment = Alignment.Center
            ) {
                Text("View Consultation History", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onBookAgain,
                border = BorderStroke(1.dp, HomiesNavyBorder),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Book Again", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = onDone, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Return to Experts", color = HomiesSoftGrey)
            }
        }
    }
}

@Composable
private fun ConsultationHistoryScreen(
    viewModel: ExpertsViewModel,
    onBack: () -> Unit
) {
    var selectedReceipt by remember { mutableStateOf<ConsultationReceipt?>(null) }

    selectedReceipt?.let { rec ->
        AlertDialog(
            onDismissRequest = { selectedReceipt = null },
            containerColor = HomiesNavyCard,
            title = { Text("Payment & Session Receipt", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Expert: ${rec.expertName}", color = HomiesWhite, fontSize = 14.sp)
                    Text("Date: ${rec.dateLabel}", color = HomiesSoftGrey, fontSize = 13.sp)
                    Text("Duration: ${rec.durationLabel}", color = HomiesSoftGrey, fontSize = 13.sp)
                    Text("Amount: ₹${rec.amountPaid} (${rec.paymentMethod})", color = HomiesCyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ref: ${rec.transactionRef}", color = HomiesSoftGrey, fontSize = 12.sp)
                    Text("Status: ${rec.status}", color = HomiesWhite, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedReceipt = null }) {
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
            .navigationBarsPadding()
    ) {
        SimpleBackHeader(title = "Consultation History", onBack = onBack)

        if (viewModel.consultationHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No past consultations yet. Your completed sessions and payment receipts will appear here.",
                    color = HomiesSoftGrey,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.consultationHistory, key = { it.id }) { item ->
                    Surface(
                        color = HomiesNavyCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HomiesNavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReceipt = item }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpertAvatar(name = item.expertName, photoUrl = item.expertPhoto, isOnline = false, size = 46.dp, showDot = false)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.expertName, color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(item.category, color = HomiesSoftGrey, fontSize = 12.sp)
                                Text("${item.dateLabel}  •  ${item.durationLabel}", color = HomiesSoftGrey, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("₹${item.amountPaid}", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(item.status, color = HomiesCyan, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseByCategoryScreen(
    onBack: () -> Unit,
    onSelectCategory: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesNavyBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleBackHeader(title = "Browse by Category", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(ExpertCategories, key = { it.id }) { cat ->
                CategoryListRow(
                    icon = cat.icon,
                    title = cat.title,
                    onClick = { onSelectCategory(cat.shortFilter) }
                )
            }
        }
    }
}

@Composable
private fun ExpertDirectoryRowCard(
    expert: ExpertUser,
    onClick: () -> Unit
) {
    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            ExpertDirectoryRowContent(expert = expert)
        }
    }
}

@Composable
private fun ExpertDirectoryRowContent(expert: ExpertUser) {
    val fee = expert.fee.toInt().coerceAtLeast(300)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExpertAvatar(
            name = expert.name,
            photoUrl = expert.photo,
            isOnline = expert.isOnline,
            size = 54.dp
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = expert.name,
                    color = HomiesWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.Verified, contentDescription = "Verified", tint = HomiesElectricBlue, modifier = Modifier.size(15.dp))
            }
            Text(
                text = listOfNotNull(expert.profession ?: "Specialist", expert.experience).joinToString(" • "),
                color = HomiesSoftGrey,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (expert.isOnline) Color(0xFF4CD964) else HomiesSoftGrey)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (expert.isOnline) "Online Now" else "Offline",
                    color = if (expert.isOnline) Color(0xFF4CD964) else HomiesSoftGrey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text("₹$fee", color = HomiesWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("/ 30 mins", color = HomiesSoftGrey, fontSize = 11.sp)
        }
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun CategoryListRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        color = HomiesNavyCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HomiesNavyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = HomiesCyan, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                color = HomiesWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ExpertAvatar(
    name: String,
    photoUrl: String?,
    isOnline: Boolean,
    size: Dp,
    showDot: Boolean = true
) {
    val initials = name.trim().split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "EX" }
    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(HomiesHashtagBg)
                .border(1.5.dp, HomiesNavyBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(initials, color = HomiesCyan, fontSize = (size.value * 0.30f).sp, fontWeight = FontWeight.Bold)
            }
        }
        if (showDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size * 0.25f).coerceIn(11.dp, 16.dp))
                    .clip(CircleShape)
                    .background(if (isOnline) Color(0xFF4CD964) else HomiesSoftGrey)
                    .border(2.dp, HomiesNavyBg, CircleShape)
            )
        }
    }
}

@Composable
private fun SimpleBackHeader(
    title: String,
    onBack: () -> Unit,
    horizontalPadding: Dp = 14.dp
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = "Back",
            tint = HomiesWhite,
            modifier = Modifier
                .size(30.dp)
                .clickable(onClick = onBack)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            color = HomiesWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ReceiptDetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = HomiesSoftGrey, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, color = HomiesSoftGrey, fontSize = 11.sp)
            Text(value, color = HomiesWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun expertsTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = HomiesElectricBlue,
    unfocusedBorderColor = HomiesNavyBorder,
    focusedContainerColor = HomiesNavyCard,
    unfocusedContainerColor = HomiesNavyCard,
    focusedTextColor = HomiesWhite,
    unfocusedTextColor = HomiesWhite,
    cursorColor = HomiesElectricBlue
)
