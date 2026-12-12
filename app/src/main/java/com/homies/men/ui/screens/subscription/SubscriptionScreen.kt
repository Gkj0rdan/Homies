package com.homies.men.ui.screens.subscription

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.data.model.RazorpayOrderResponse
import com.homies.men.ui.screens.wallet.WalletViewModel
import com.homies.men.ui.theme.HomiesBlack
import com.homies.men.ui.theme.HomiesCardBackground
import com.homies.men.ui.theme.HomiesGray2
import com.homies.men.ui.theme.HomiesPrimary
import com.homies.men.ui.theme.HomiesPrimaryBorder
import com.homies.men.ui.theme.HomiesPrimaryDark
import com.homies.men.ui.theme.HomiesWhite

@Composable
fun SubscriptionScreen(
    viewModel: WalletViewModel,
    onBack: () -> Unit,
    onLaunchRazorpay: (RazorpayOrderResponse) -> Unit
) {
    val benefits = listOf(
        "4 Free Expert Consultations every month (Save over ₹1,200)",
        "Full access to Premium Evolve Videos & Insights",
        "Priority author alerts on Seek Help posts",
        "Exclusive access to Live Groups & Hosting sessions"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomiesBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "← Back",
                        color = HomiesPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onBack)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Membership Plan",
                        color = HomiesWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Hero Premium Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = HomiesCardBackground,
                    border = BorderStroke(1.dp, HomiesPrimaryBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = Color(0xFFFFD700)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Homies Premium",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = HomiesWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "₹249 / month",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HomiesPrimary
                        )
                        Text(
                            text = "Cancel anytime • Auto-renews monthly",
                            fontSize = 12.sp,
                            color = HomiesGray2
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Included Membership Benefits",
                    color = HomiesWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                benefits.forEach { benefit ->
                    Surface(
                        color = HomiesPrimaryDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HomiesPrimaryBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = HomiesPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = benefit,
                                color = HomiesWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subscribe CTA Button
            Button(
                onClick = {
                    viewModel.initiateTopUp(249.0, onLaunchRazorpay)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomiesPrimary
                )
            ) {
                Text(
                    text = "Subscribe for ₹249 / mo",
                    color = HomiesWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
