package com.homies.men

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.homies.men.ui.components.HomiesToastHost
import com.homies.men.ui.components.ToastManager
import com.homies.men.ui.navigation.HomiesNavGraph
import com.homies.men.ui.theme.HomiesTheme
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

import com.homies.men.ui.components.ToastType

@AndroidEntryPoint
class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    @Inject
    lateinit var toastManager: ToastManager

    var onPaymentSuccessCallback: ((paymentId: String, orderId: String, signature: String) -> Unit)? = null
    var onPaymentErrorCallback: ((code: Int, response: String?) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(false)
        }
        enableEdgeToEdge()
        setContent {
            HomiesTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    HomiesNavGraph()
                    HomiesToastHost(toastManager = toastManager)
                }
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, data: PaymentData?) {
        val paymentId = razorpayPaymentId.orEmpty()
        val orderId = data?.orderId.orEmpty()
        val signature = data?.signature.orEmpty()
        onPaymentSuccessCallback?.invoke(paymentId, orderId, signature)
        toastManager.show("Payment successful!", ToastType.Success)
    }

    override fun onPaymentError(code: Int, response: String?, data: PaymentData?) {
        onPaymentErrorCallback?.invoke(code, response)
        toastManager.show("Payment failed or cancelled", ToastType.Error)
    }
}
