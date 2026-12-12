package com.homies.men.ui.screens.auth

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Interests
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homies.men.BuildConfig
import com.homies.men.R
import com.homies.men.data.local.TokenManager
import com.homies.men.data.model.GoogleProfileCache
import com.homies.men.data.model.LoginRequest
import com.homies.men.data.model.RegisterRequest
import com.homies.men.data.model.UpdateProfileRequest
import com.homies.men.data.model.UpdateVerificationRequest
import com.homies.men.data.model.User
import com.homies.men.data.remote.DemoModeConfig
import com.homies.men.data.remote.GoogleAuthHelper
import com.homies.men.data.remote.HomiesApiService
import com.homies.men.data.remote.SocketManager
import com.homies.men.ui.components.CameraPreview
import com.homies.men.ui.components.HomiesBrandMark
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.components.ToastType
import com.homies.men.ui.components.captureBitmap
import com.homies.men.ui.navigation.evaluateAuthRoute
import com.homies.men.ui.screens.onboarding.HomiesGradientCtaButton
import com.homies.men.ui.theme.HomiesBlack
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesGray1
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesGray4
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryDark
import com.homies.men.ui.theme.HomiesTagBorder
import com.homies.men.ui.theme.HomiesWhite
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

private val BlackSheetBg = Color(0xFF0A0A0A)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val api: HomiesApiService,
    private val tokenManager: TokenManager,
    private val socketManager: SocketManager,
    val toastManager: ToastManager
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var helpsOptions by mutableStateOf<List<String>>(emptyList())
        private set

    var interestOptions by mutableStateOf<List<String>>(emptyList())
        private set

    var profileUser by mutableStateOf<User?>(null)
        private set

    var preselectedHelps by mutableStateOf<List<String>>(emptyList())
        private set

    var preselectedInterests by mutableStateOf<List<String>>(emptyList())
        private set

    var interestsLoadError by mutableStateOf<String?>(null)
        private set

    private fun resolveIdToken(email: String, googleIdToken: String?): String {
        return if (!BuildConfig.DEV_AUTH_BYPASS_TOKEN && !googleIdToken.isNullOrBlank()) {
            googleIdToken
        } else {
            "dev:${email.trim().lowercase()}"
        }
    }

    fun loginWithGoogleProfile(cache: GoogleProfileCache, onSuccessRoute: (String) -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val idToken = resolveIdToken(cache.email, cache.idToken)
                val resp = api.login(LoginRequest(idToken = idToken))
                val data = resp.body()?.data
                if (resp.isSuccessful && resp.body()?.success == true && data != null) {
                    tokenManager.saveSession(data.token, data.user, isLoggedIn = false)
                    socketManager.connect(data.token)
                    toastManager.show("Login successful!", ToastType.Success)
                    onSuccessRoute(evaluateAuthRoute(data.user))
                } else {
                    toastManager.show(resp.body()?.message ?: "Failed to authenticate with backend.", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Network error", ToastType.Error)
            } finally {
                isLoading = false
            }
        }
    }

    fun loginWithGoogleEmail(email: String, onSuccessRoute: (String) -> Unit) {
        loginWithGoogleProfile(GoogleProfileCache(email = email, firstName = "Homie"), onSuccessRoute)
    }

    fun cacheGoogleProfileAndProceed(cache: GoogleProfileCache, onProceed: () -> Unit) {
        viewModelScope.launch {
            tokenManager.saveGoogleProfileCache(cache)
            toastManager.show(
                "Google Login Success! Please fill out your basic details to complete registration.",
                ToastType.Success
            )
            onProceed()
        }
    }

    fun registerWithCachedProfile(
        city: String,
        state: String,
        country: String,
        mobileNumber: String,
        profession: String,
        workTimingIso: String,
        typeOfWork: String,
        onSuccessRoute: (String) -> Unit,
        onFailureLogin: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            try {
                val cache = tokenManager.getGoogleProfileCache()
                val email = cache?.email ?: "teamhomiesdev@mailinator.com"
                val idToken = resolveIdToken(email, cache?.idToken)
                val request = RegisterRequest(
                    idToken = idToken,
                    firstName = cache?.firstName ?: "Homie",
                    dob = "2008-03-11T06:35:00.000Z",
                    city = city,
                    state = state,
                    country = country,
                    mobileNumber = mobileNumber,
                    profession = profession,
                    workTiming = workTimingIso,
                    typeOfWork = typeOfWork
                )
                val resp = api.register(request)
                val data = resp.body()?.data
                if (resp.isSuccessful && resp.body()?.success == true && data != null) {
                    tokenManager.saveSession(data.token, data.user, isLoggedIn = false)
                    socketManager.connect(data.token)
                    toastManager.show("Basic details completed! Registration successful.", ToastType.Success)
                    onSuccessRoute(evaluateAuthRoute(data.user))
                } else {
                    toastManager.show(resp.body()?.message ?: "Failed to complete registration onboarding.", ToastType.Error)
                    onFailureLogin()
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Network error", ToastType.Error)
                onFailureLogin()
            } finally {
                isLoading = false
            }
        }
    }

    fun verifyFaceBitmap(bitmap: Bitmap, onVerified: () -> Unit, onFailed: () -> Unit = {}) {
        viewModelScope.launch {
            isLoading = true
            try {
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
                val base64 = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)

                val verifyResp = api.verifyFace(mapOf("image" to base64))
                val result = verifyResp.body()?.data
                if (verifyResp.isSuccessful && verifyResp.body()?.success == true && result != null) {
                    if (result.facesDetected != 1) {
                        toastManager.show(
                            "Verification failed: Expected 1 face, but detected ${result.facesDetected}.",
                            ToastType.Error
                        )
                        onFailed()
                        return@launch
                    }
                    if (result.confidence <= 0.75) {
                        toastManager.show(
                            "Verification failed: Low confidence score (${"%.1f".format(result.confidence * 100)}%). Please try again.",
                            ToastType.Error
                        )
                        onFailed()
                        return@launch
                    }
                    if (!result.gender.equals("male", ignoreCase = true)) {
                        toastManager.show("Verification failed: Only male users are permitted.", ToastType.Error)
                        onFailed()
                        return@launch
                    }

                    val user = tokenManager.getUser()
                    if (user != null) {
                        api.updateVerification(
                            UpdateVerificationRequest(
                                id = user.id,
                                isImageVerified = true,
                                isVoiceVerified = false
                            )
                        )
                        tokenManager.updateUser(user.copy(isImageVerified = true))
                    }
                    toastManager.show("Verification successful!", ToastType.Success)
                    onVerified()
                } else {
                    toastManager.show(
                        verifyResp.body()?.message ?: "Face verification failed. Please try again.",
                        ToastType.Error
                    )
                    onFailed()
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Verification error", ToastType.Error)
                onFailed()
            } finally {
                isLoading = false
            }
        }
    }

    fun loadHelps() {
        viewModelScope.launch {
            isLoading = true
            try {
                val options = api.getHelps().body()?.data?.helps?.map { it.help }.orEmpty()
                helpsOptions = options
                val cachedUser = tokenManager.getUser()
                val freshHelps = runCatching { api.getMe().body()?.data?.helps }.getOrNull()
                    ?: cachedUser?.helps.orEmpty()
                preselectedHelps = options.filter { freshHelps.contains(it) }
            } catch (_: Exception) {
                toastManager.show("Failed to load help categories", ToastType.Error)
            } finally {
                isLoading = false
            }
        }
    }

    fun loadInterests() {
        viewModelScope.launch {
            isLoading = true
            interestsLoadError = null
            try {
                val resp = api.getInterests()
                val options = resp.body()?.data?.interests?.map { it.interest }.orEmpty()
                if (resp.isSuccessful && options.isNotEmpty()) {
                    interestOptions = options
                    val cachedUser = tokenManager.getUser()
                    val freshInterests = runCatching { api.getMe().body()?.data?.interests }.getOrNull()
                        ?: cachedUser?.interests.orEmpty()
                    preselectedInterests = options.filter { freshInterests.contains(it) }
                } else {
                    interestsLoadError = resp.body()?.message ?: "Failed to load categories"
                    toastManager.show(interestsLoadError!!, ToastType.Error)
                }
            } catch (e: Exception) {
                interestsLoadError = e.message ?: "Failed to load interests"
                toastManager.show("Failed to load interests", ToastType.Error)
            } finally {
                isLoading = false
            }
        }
    }

    fun saveHelps(selected: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val user = tokenManager.getUser() ?: return@launch
                val resp = api.updateProfile(UpdateProfileRequest(helps = selected))
                if (resp.isSuccessful) {
                    tokenManager.updateUser(resp.body()?.data ?: user.copy(helps = selected))
                    onSuccess()
                } else {
                    toastManager.show(resp.body()?.message ?: "Failed to save helps", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error saving helps", ToastType.Error)
            } finally {
                isLoading = false
            }
        }
    }

    fun saveInterests(selected: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            try {
                val user = tokenManager.getUser() ?: return@launch
                val resp = api.updateProfile(UpdateProfileRequest(interests = selected))
                if (resp.isSuccessful) {
                    tokenManager.updateUser(resp.body()?.data ?: user.copy(interests = selected))
                    onSuccess()
                } else {
                    toastManager.show(resp.body()?.message ?: "Failed to save interests", ToastType.Error)
                }
            } catch (e: Exception) {
                toastManager.show(e.message ?: "Error saving interests", ToastType.Error)
            } finally {
                isLoading = false
            }
        }
    }

    fun loadProfileForBadge() {
        viewModelScope.launch {
            isLoading = true
            val cached = tokenManager.getUser()
            profileUser = cached
            runCatching {
                api.getMe().body()?.data
            }.getOrNull()?.let { freshUser ->
                profileUser = freshUser
                tokenManager.updateUser(freshUser)
            }
            isLoading = false
        }
    }

    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            tokenManager.setLoggedIn(true)
            onComplete()
        }
    }
}

private val AuthNavyTop = Color(0xFF040C1A)
private val AuthNavyBottom = Color(0xFF081B38)
private val AuthBrandBlue = Color(0xFF1AA7EC)
private val AuthEmailButtonBg = Color(0xFF1C293D)
private val AuthDividerColor = Color(0xFF283A54)
private val AuthCardFill = Color(0xFF0A172B)
private val AuthCardBorder = Color(0xFF1E3554)
private val AuthCardSelectedFill = Color(0xFF0F2B4E)

@Composable
private fun HomiesBrandHeader(modifier: Modifier = Modifier) {
    HomiesBrandMark(
        modifier = modifier,
        emblemSize = 56.dp,
        titleFontSize = 30.sp,
        regFontSize = 11.sp,
        subtitleFontSize = 13.sp,
        dividerWidth = 32.dp
    )
}

@Composable
fun LoginScreen(
    onNavigateRoute: (String) -> Unit,
    onNavigateRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDevLoginDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var devEmailInput by remember { mutableStateOf("user1@test.com") }

    if (showDevLoginDialog && BuildConfig.DEV_AUTH_BYPASS_TOKEN) {
        AlertDialog(
            onDismissRequest = { showDevLoginDialog = false },
            containerColor = AuthCardFill,
            title = { Text("Log in with Email (Dev)", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter a seeded or registered test email (e.g. user1@test.com, dr.ravi@test.com):",
                        color = Color(0xFFB8C7DC),
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = devEmailInput,
                        onValueChange = { devEmailInput = it },
                        singleLine = true,
                        label = { Text("Email") },
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = devEmailInput.trim()
                        if (cleaned.contains("@")) {
                            showDevLoginDialog = false
                            viewModel.loginWithGoogleEmail(cleaned, onNavigateRoute)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AuthBrandBlue)
                ) {
                    Text("Sign In", color = HomiesWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDevLoginDialog = false }) {
                    Text("Cancel", color = Color(0xFFB8C7DC))
                }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = AuthCardFill,
            title = { Text("Terms & Privacy Policy", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "By continuing to use Homies, you agree to our community guidelines, Terms of Service, and Privacy Policy. Your conversations and profile data are handled in accordance with our privacy standards.",
                    color = Color(0xFFB8C7DC),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", color = AuthBrandBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AuthNavyTop, AuthNavyBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(Modifier.height(24.dp))
                HomiesBrandHeader()
                Spacer(Modifier.height(28.dp))
                Text(
                    text = "Sign Up or Log In",
                    color = HomiesWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))

                // Continue with Google
                Button(
                    onClick = {
                        scope.launch {
                            GoogleAuthHelper.signIn(context)
                                .onSuccess { cache ->
                                    viewModel.loginWithGoogleProfile(cache, onNavigateRoute)
                                }
                                .onFailure { err ->
                                    if (DemoModeConfig.isOfflineDemoEnabled) {
                                        viewModel.loginWithGoogleEmail("demo@homies.support", onNavigateRoute)
                                    } else {
                                        viewModel.toastManager.show(
                                            err.message ?: "Google Sign-In unavailable",
                                            ToastType.Error
                                        )
                                    }
                                }
                        }
                    },
                    enabled = !viewModel.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesWhite),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = HomiesBlack, modifier = Modifier.size(22.dp))
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_google),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            color = HomiesBlack,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Continue with Apple (requires Apple Sign-In OAuth/backend setup)
                Button(
                    onClick = {
                        viewModel.toastManager.show(
                            "Apple Sign-In is not yet configured on Android/backend.",
                            ToastType.Warning
                        )
                    },
                    enabled = !viewModel.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesWhite),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text(
                        text = "\uF8FF",
                        color = HomiesBlack,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Continue with Apple",
                        color = HomiesBlack,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Continue with Phone (requires backend Phone OTP endpoints)
                Button(
                    onClick = {
                        viewModel.toastManager.show(
                            "Phone OTP login is not yet supported by the backend.",
                            ToastType.Warning
                        )
                    },
                    enabled = !viewModel.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesWhite),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = HomiesBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Continue with Phone",
                        color = HomiesBlack,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(22.dp))

                // "or" divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        color = AuthDividerColor,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "or",
                        color = Color(0xFF9FB0C7),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    HorizontalDivider(
                        color = AuthDividerColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Log in with Email
                Button(
                    onClick = {
                        if (BuildConfig.DEV_AUTH_BYPASS_TOKEN) {
                            showDevLoginDialog = true
                        } else {
                            viewModel.toastManager.show(
                                "Email login requires backend email-auth support.",
                                ToastType.Warning
                            )
                        }
                    },
                    enabled = !viewModel.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = AuthEmailButtonBg),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text(
                        text = "Log in with Email",
                        color = HomiesWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (BuildConfig.DEV_AUTH_BYPASS_TOKEN) {
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showDevLoginDialog = true },
                        enabled = !viewModel.isLoading,
                        border = BorderStroke(1.5.dp, AuthBrandBlue),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(
                            text = "Test Account Login (Dev)",
                            color = AuthBrandBlue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("New here? ", color = Color(0xFF9FB0C7), fontSize = 15.sp)
                    Text(
                        text = "Create Account",
                        color = AuthBrandBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onNavigateRegister)
                    )
                }
            }

            // Terms & Privacy Policy footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "By continuing, you agree to our",
                    color = Color(0xFF9FB0C7),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Terms & Privacy Policy.",
                    color = Color(0xFFD0DFEF),
                    fontSize = 13.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { showTermsDialog = true }
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onNavigateBasicDetails: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val banners = listOf(R.drawable.guys, R.drawable.guys)
    val pagerState = rememberPagerState(pageCount = { banners.size })
    var showDevRegDialog by remember { mutableStateOf(false) }
    var devRegEmail by remember { mutableStateOf("") }
    var devRegName by remember { mutableStateOf("") }

    if (showDevRegDialog && BuildConfig.DEV_AUTH_BYPASS_TOKEN) {
        AlertDialog(
            onDismissRequest = { showDevRegDialog = false },
            containerColor = HomiesCardBackground,
            title = { Text("Dev / Tester Register", color = HomiesWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = devRegName,
                        onValueChange = { devRegName = it },
                        singleLine = true,
                        label = { Text("First Name") },
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = devRegEmail,
                        onValueChange = { devRegEmail = it },
                        singleLine = true,
                        label = { Text("Email") },
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanedEmail = devRegEmail.trim()
                        val cleanedName = devRegName.trim().ifBlank { "Homie" }
                        if (cleanedEmail.contains("@")) {
                            showDevRegDialog = false
                            viewModel.cacheGoogleProfileAndProceed(
                                GoogleProfileCache(email = cleanedEmail, firstName = cleanedName),
                                onNavigateBasicDetails
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary)
                ) {
                    Text("Continue", color = HomiesWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDevRegDialog = false }) {
                    Text("Cancel", color = HomiesGray2)
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % banners.size)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(HomiesBlack)) {
        Box(modifier = Modifier.fillMaxWidth().weight(0.40f)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                Image(
                    painter = painterResource(id = banners[page]),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 42.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(banners.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (active) HomiesPrimary else HomiesGray1)
                    )
                }
            }
        }

        Surface(
            color = BlackSheetBg,
            shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.60f)
                .offset(y = (-28).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp)
                    .padding(top = 28.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Join\nUs.",
                        color = HomiesWhite,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 50.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Start your journey with just one click.",
                        color = HomiesGray2,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                GoogleAuthHelper.signIn(context)
                                    .onSuccess { cache ->
                                        viewModel.cacheGoogleProfileAndProceed(cache, onNavigateBasicDetails)
                                    }
                                    .onFailure { err ->
                                        if (DemoModeConfig.isOfflineDemoEnabled) {
                                            viewModel.cacheGoogleProfileAndProceed(
                                                GoogleProfileCache("demo@homies.support", "Homie"),
                                                onNavigateBasicDetails
                                            )
                                        } else {
                                            viewModel.toastManager.show(
                                                err.message ?: "Google Sign-In unavailable",
                                                ToastType.Error
                                            )
                                        }
                                    }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HomiesWhite),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_google),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Register", color = HomiesBlack, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    if (BuildConfig.DEV_AUTH_BYPASS_TOKEN) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showDevRegDialog = true },
                            border = BorderStroke(1.dp, HomiesPrimary),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Register with Test Email (Dev)", color = HomiesPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Already have an account? ", color = HomiesGray2, fontSize = 16.sp)
                    Text(
                        text = "Log In",
                        color = HomiesPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onNavigateBack)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicDetailsScreen(
    onNavigateRoute: (String) -> Unit,
    onFailureLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }
    var ageBracket by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("India") }
    var state by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var profession by remember { mutableStateOf("") }
    var activeTimeField by remember { mutableStateOf("start") }
    var startHour by remember { mutableIntStateOf(9) }
    var startMinute by remember { mutableIntStateOf(0) }
    var startIsAm by remember { mutableStateOf(true) }
    var endHour by remember { mutableIntStateOf(5) }
    var endMinute by remember { mutableIntStateOf(0) }
    var endIsAm by remember { mutableStateOf(false) }
    var workDescription by remember { mutableStateOf("") }

    val ageBrackets = listOf("18-24", "25-34", "35-44", "45-54", "55-64", "65+")

    val canProceed = when (step) {
        0 -> ageBracket.isNotBlank()
        1 -> country.isNotBlank() && state.isNotBlank() && city.isNotBlank()
        2 -> mobile.length == 10
        3 -> profession.isNotBlank()
        4 -> true
        else -> workDescription.trim().length >= 10
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackSheetBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text("Step ${step + 1} / 6", color = HomiesPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (step + 1) / 6f },
                color = HomiesPrimary,
                trackColor = HomiesGray4,
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
            Spacer(Modifier.height(28.dp))

            when (step) {
                0 -> {
                    Text("What is your age?", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Select your age bracket.", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ageBrackets.forEach { bracket ->
                            SelectableChip(
                                label = bracket,
                                selected = ageBracket == bracket,
                                onClick = { ageBracket = bracket }
                            )
                        }
                    }
                }
                1 -> {
                    Text("Where are you located?", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Please provide your residential region attributes.", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, colors = homiesTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, colors = homiesTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, colors = homiesTextFieldColors(), modifier = Modifier.fillMaxWidth())
                }
                2 -> {
                    Text("What's your mobile number?", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Used securely to safeguard account operations.", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(10)
                            mobile = digits
                        },
                        label = { Text("Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                3 -> {
                    Text("What is your profession?", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Let our network entities know what your job area is.", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = profession,
                        onValueChange = { profession = it },
                        label = { Text("Profession") },
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                4 -> {
                    Text("Select your work timing", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Configure active time boundaries for your availability.", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))

                    val isStartActive = activeTimeField == "start"
                    val currentHour = if (isStartActive) startHour else endHour
                    val currentMinute = if (isStartActive) startMinute else endMinute
                    val currentIsAm = if (isStartActive) startIsAm else endIsAm

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = HomiesCardBackground,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isStartActive) HomiesPrimary else HomiesGray4),
                            modifier = Modifier.weight(1f).clickable { activeTimeField = "start" }
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Start Time", color = HomiesGray2, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "%02d:%02d %s".format(startHour, startMinute, if (startIsAm) "AM" else "PM"),
                                    color = HomiesWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Surface(
                            color = HomiesCardBackground,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (!isStartActive) HomiesPrimary else HomiesGray4),
                            modifier = Modifier.weight(1f).clickable { activeTimeField = "end" }
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("End Time", color = HomiesGray2, fontSize = 12.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "%02d:%02d %s".format(endHour, endMinute, if (endIsAm) "AM" else "PM"),
                                    color = HomiesWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SelectableChip(label = "▲", selected = false, onClick = {
                                if (isStartActive) startHour = if (startHour == 12) 1 else startHour + 1
                                else endHour = if (endHour == 12) 1 else endHour + 1
                            })
                            Spacer(Modifier.height(8.dp))
                            Text("%02d".format(currentHour), color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            SelectableChip(label = "▼", selected = false, onClick = {
                                if (isStartActive) startHour = if (startHour == 1) 12 else startHour - 1
                                else endHour = if (endHour == 1) 12 else endHour - 1
                            })
                        }
                        Text(":", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SelectableChip(label = "▲", selected = false, onClick = {
                                if (isStartActive) startMinute = if (startMinute == 59) 0 else startMinute + 1
                                else endMinute = if (endMinute == 59) 0 else endMinute + 1
                            })
                            Spacer(Modifier.height(8.dp))
                            Text("%02d".format(currentMinute), color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            SelectableChip(label = "▼", selected = false, onClick = {
                                if (isStartActive) startMinute = if (startMinute == 0) 59 else startMinute - 1
                                else endMinute = if (endMinute == 0) 59 else endMinute - 1
                            })
                        }
                        SelectableChip(
                            label = if (currentIsAm) "AM" else "PM",
                            selected = true,
                            onClick = {
                                if (isStartActive) startIsAm = !startIsAm else endIsAm = !endIsAm
                            }
                        )
                    }
                }
                5 -> {
                    Text("Type of work", color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Briefly describe what you do (min 10 characters).", color = HomiesGray2, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    OutlinedTextField(
                        value = workDescription,
                        onValueChange = { workDescription = it },
                        label = { Text("Describe your work") },
                        minLines = 3,
                        colors = homiesTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    border = BorderStroke(1.dp, HomiesGray4),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text("Back", color = HomiesWhite)
                }
            }
            Button(
                onClick = {
                    if (step < 5) {
                        step++
                    } else {
                        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            val hr24 = when {
                                startIsAm && startHour == 12 -> 0
                                !startIsAm && startHour < 12 -> startHour + 12
                                else -> startHour
                            }
                            set(Calendar.HOUR_OF_DAY, hr24)
                            set(Calendar.MINUTE, startMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        viewModel.registerWithCachedProfile(
                            city = city.trim(),
                            state = state.trim(),
                            country = country.trim(),
                            mobileNumber = mobile.trim(),
                            profession = profession.trim(),
                            workTimingIso = isoFormat.format(cal.time),
                            typeOfWork = workDescription.trim(),
                            onSuccessRoute = onNavigateRoute,
                            onFailureLogin = onFailureLogin
                        )
                    }
                },
                enabled = canProceed && !viewModel.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = HomiesWhite, modifier = Modifier.size(20.dp))
                } else {
                    Text(if (step < 5) "Next" else "Submit", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun FaceVerificationScreen(
    onVerified: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserProgress"
    )

    Box(modifier = Modifier.fillMaxSize().background(HomiesBlack)) {
        if (hasCameraPermission) {
            if (capturedBitmap != null) {
                Image(
                    bitmap = capturedBitmap!!.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onImageCaptureReady = { imageCapture = it }
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ovalWidth = size.width * 0.68f
                val ovalHeight = size.height * 0.42f
                val left = (size.width - ovalWidth) / 2f
                val top = (size.height - ovalHeight) / 2f - 40f

                drawOval(
                    color = HomiesPrimary,
                    topLeft = Offset(left, top),
                    size = Size(ovalWidth, ovalHeight),
                    style = Stroke(width = 6f)
                )

                val lineY = top + (ovalHeight * laserProgress)
                drawLine(
                    color = HomiesPrimary,
                    start = Offset(left + 20f, lineY),
                    end = Offset(left + ovalWidth - 20f, lineY),
                    strokeWidth = 5f
                )
            }
        } else {
            Text(
                "Camera permission is required for face verification.",
                color = HomiesWhite,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = {
                    val capture = imageCapture ?: return@Button
                    captureBitmap(
                        imageCapture = capture,
                        executor = ContextCompat.getMainExecutor(context),
                        onCaptured = { bmp ->
                            capturedBitmap = bmp
                            viewModel.verifyFaceBitmap(
                                bitmap = bmp,
                                onVerified = onVerified,
                                onFailed = { capturedBitmap = null }
                            )
                        },
                        onError = { viewModel.toastManager.show("Capture failed", ToastType.Error) }
                    )
                },
                enabled = hasCameraPermission && !viewModel.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = HomiesWhite, modifier = Modifier.size(20.dp))
                } else {
                    Text("Verify Face", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun HelpSelectionScreen(
    onContinue: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val selected = remember { mutableStateListOf<String>() }
    LaunchedEffect(Unit) { viewModel.loadHelps() }
    LaunchedEffect(viewModel.preselectedHelps) {
        if (selected.isEmpty() && viewModel.preselectedHelps.isNotEmpty()) {
            selected.addAll(viewModel.preselectedHelps)
        }
    }

    SelectionTemplateScreen(
        title = "What brings\nyou here?",
        subtitle = "Select the areas where you want support or connection.",
        options = viewModel.helpsOptions,
        selected = selected,
        isLoading = viewModel.isLoading,
        onToggle = { item -> if (selected.contains(item)) selected.remove(item) else selected.add(item) },
        onContinue = { viewModel.saveHelps(selected.toList(), onContinue) }
    )
}

private fun interestIconFor(label: String): ImageVector {
    return when {
        label.contains("mental", ignoreCase = true) || label.contains("mind", ignoreCase = true) ->
            Icons.Outlined.Psychology
        label.contains("relationship", ignoreCase = true) ->
            Icons.Outlined.FavoriteBorder
        label.contains("career", ignoreCase = true) || label.contains("work", ignoreCase = true) ->
            Icons.Outlined.WorkOutline
        label.contains("money", ignoreCase = true) || label.contains("finance", ignoreCase = true) ->
            Icons.Outlined.AccountBalanceWallet
        label.contains("legal", ignoreCase = true) || label.contains("right", ignoreCase = true) ->
            Icons.Outlined.Balance
        label.contains("life", ignoreCase = true) || label.contains("growth", ignoreCase = true) ->
            Icons.Outlined.Eco
        else -> Icons.Outlined.Interests
    }
}

private fun interestIconTintFor(label: String, selected: Boolean): Color {
    if (selected) return AuthBrandBlue
    return when {
        label.contains("relationship", ignoreCase = true) -> Color(0xFFE57373)
        label.contains("mental", ignoreCase = true) -> Color(0xFF4FC3F7)
        else -> Color(0xFFB8D4F0)
    }
}

@Composable
fun InterestSelectionScreen(
    onContinue: () -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val selected = remember { mutableStateListOf<String>() }
    LaunchedEffect(Unit) { viewModel.loadInterests() }
    LaunchedEffect(viewModel.preselectedInterests) {
        if (selected.isEmpty() && viewModel.preselectedInterests.isNotEmpty()) {
            selected.addAll(viewModel.preselectedInterests)
        }
    }

    val options = viewModel.interestOptions
    val loadError = viewModel.interestsLoadError

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AuthNavyTop, AuthNavyBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top bar with optional back chevron
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    if (onBack != null) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Back",
                                tint = HomiesWhite,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.height(24.dp))
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Tell us what brings you here?",
                    color = HomiesWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Select all that apply. You can change this later.",
                    color = Color(0xFFB8C7DC),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))

                when {
                    viewModel.isLoading && options.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = AuthBrandBlue)
                        }
                    }
                    loadError != null && options.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = loadError,
                                color = Color(0xFFB8C7DC),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = { viewModel.loadInterests() },
                                border = BorderStroke(1.dp, AuthBrandBlue),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Retry", color = AuthBrandBlue, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    else -> {
                        // 3-column grid (2 rows for 6 categories)
                        val rows = options.chunked(3)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rows.forEach { rowItems ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rowItems.forEach { option ->
                                        val isSelected = selected.contains(option)
                                        InterestGridCard(
                                            label = option,
                                            icon = interestIconFor(option),
                                            iconTint = interestIconTintFor(option, isSelected),
                                            selected = isSelected,
                                            onClick = {
                                                if (isSelected) selected.remove(option) else selected.add(option)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            HomiesGradientCtaButton(
                text = "Continue",
                enabled = !viewModel.isLoading && options.isNotEmpty(),
                isLoading = viewModel.isLoading && options.isNotEmpty(),
                onClick = { viewModel.saveInterests(selected.toList(), onContinue) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun InterestGridCard(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) AuthCardSelectedFill else AuthCardFill,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AuthBrandBlue else AuthCardBorder
        ),
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                color = HomiesWhite,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectionTemplateScreen(
    title: String,
    subtitle: String,
    options: List<String>,
    selected: List<String>,
    isLoading: Boolean,
    onToggle: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackSheetBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(title, color = HomiesWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(subtitle, color = HomiesGray2, fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))

            if (isLoading && options.isEmpty()) {
                CircularProgressIndicator(color = HomiesPrimary)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        SelectableChip(
                            label = option,
                            selected = selected.contains(option),
                            onClick = { onToggle(option) }
                        )
                    }
                }
            }
        }

        Button(
            onClick = onContinue,
            enabled = selected.isNotEmpty() && !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("Continue", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun UserIdGeneratedScreen(
    onGetStarted: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadProfileForBadge() }
    val user = viewModel.profileUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackSheetBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Text("Success!", color = HomiesWhite, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Your unique Homie ID is ready", color = HomiesGray2, fontSize = 16.sp)
            Spacer(Modifier.height(30.dp))

            Surface(
                color = Color(0xFF151515),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 30.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(HomiesPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = HomiesWhite,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "HOMIE MEMBER",
                        color = HomiesGray1,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    if (viewModel.isLoading && user == null) {
                        CircularProgressIndicator(color = HomiesWhite, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = user?.name?.ifBlank { "homie_anonymous" } ?: "homie_anonymous",
                            color = HomiesWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFF222222), modifier = Modifier.fillMaxWidth(0.8f))
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "ACCOUNT STATUS",
                        color = HomiesGray1,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = HomiesPrimaryDark,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF1A3E63))
                    ) {
                        Text(
                            text = if (user?.isProfileVerified == true) "VERIFIED" else "PENDING",
                            color = HomiesPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.completeOnboarding(onGetStarted) },
            colors = ButtonDefaults.buttonColors(containerColor = HomiesPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("Get Started", color = HomiesWhite, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) HomiesPrimaryDark else HomiesCardBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) HomiesPrimary else HomiesTagBorder),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) HomiesWhite else HomiesGray2,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun homiesTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = HomiesPrimary,
    unfocusedBorderColor = HomiesGray4,
    focusedTextColor = HomiesWhite,
    unfocusedTextColor = HomiesWhite,
    focusedLabelColor = HomiesPrimary,
    unfocusedLabelColor = HomiesGray2,
    cursorColor = HomiesPrimary
)
