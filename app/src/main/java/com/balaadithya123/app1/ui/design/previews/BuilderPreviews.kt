package com.balaadithya123.app1.ui.design.previews

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.balaadithya123.app1.data.local.PersistedAppData
import com.balaadithya123.app1.data.model.JobSlip
import com.balaadithya123.app1.data.model.JobStatus
import com.balaadithya123.app1.data.model.RateUnit
import com.balaadithya123.app1.ui.screens.customer.HomeScreen
import com.balaadithya123.app1.ui.theme.BuilderTheme
import java.time.LocalDate

private val emptyCallbacks = PersistedAppData(jobSlips = emptyList())

private val bookingCallbacks = PersistedAppData(
    jobSlips = listOf(
        JobSlip(
            id = "preview-booking",
            workerId = "w1",
            workerName = "Ramesh Kumar",
            workerCategory = "Electrician",
            serviceLabel = "Wiring check",
            description = "Preview fixture",
            agreedRate = 800,
            rateUnit = RateUnit.DAY,
            advance = 0,
            jobDate = LocalDate.now().toString(),
            locality = "Adyar, Chennai",
            status = JobStatus.CONFIRMED,
            claimToken = "PREVIEW"
        )
    )
)

@Composable
private fun HomeFixture(data: PersistedAppData) {
    BuilderTheme {
        HomeScreen(
            data = data,
            onLocationSelected = {},
            onSearchSubmit = { _, _ -> },
            onOpenWorkerProfile = {},
            onOpenProfileHub = {}
        )
    }
}

@Preview(name = "Home 320", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
fun Home320Preview() = HomeFixture(emptyCallbacks)

@Preview(name = "Home 360", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
fun Home360Preview() = HomeFixture(emptyCallbacks)

@Preview(name = "Home 411", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
fun Home411Preview() = HomeFixture(emptyCallbacks)

@Preview(name = "Home 360 fontScale 1.3", widthDp = 360, heightDp = 720, fontScale = 1.3f, showBackground = true)
@Composable
fun Home360Font13Preview() = HomeFixture(emptyCallbacks)

@Preview(name = "Home with booking 320", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
fun HomeBooking320Preview() = HomeFixture(bookingCallbacks)

@Preview(name = "Home with booking 360", widthDp = 360, heightDp = 720, showBackground = true)
@Composable
fun HomeBooking360Preview() = HomeFixture(bookingCallbacks)

@Preview(name = "Home with booking 411", widthDp = 411, heightDp = 800, showBackground = true)
@Composable
fun HomeBooking411Preview() = HomeFixture(bookingCallbacks)

@Preview(name = "Home with booking 360 fontScale 1.3", widthDp = 360, heightDp = 720, fontScale = 1.3f, showBackground = true)
@Composable
fun HomeBooking360Font13Preview() = HomeFixture(bookingCallbacks)

@Composable
private fun SignInFixture() {
    BuilderTheme {
        com.balaadithya123.app1.ui.design.auth.SignInScreen(
            onCodeSent = {},
            onGoogle = {},
            googleEnabled = false
        )
    }
}

@Composable
private fun VerifyFixture() {
    BuilderTheme {
        com.balaadithya123.app1.ui.design.auth.VerifyCodeScreen(
            email = "priya@example.com",
            onBack = {},
            onChangeEmail = {},
            onVerified = {}
        )
    }
}

@Preview(name = "Sign in 320", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
fun SignIn320Preview() = SignInFixture()

@Preview(name = "Sign in 360", widthDp = 360, heightDp = 760, showBackground = true)
@Composable
fun SignIn360Preview() = SignInFixture()

@Preview(name = "Sign in 411", widthDp = 411, heightDp = 860, showBackground = true)
@Composable
fun SignIn411Preview() = SignInFixture()

@Preview(name = "Sign in 360 fontScale 1.3", widthDp = 360, heightDp = 760, fontScale = 1.3f, showBackground = true)
@Composable
fun SignIn360Font13Preview() = SignInFixture()

@Preview(name = "Verify code 320", widthDp = 320, heightDp = 640, showBackground = true)
@Composable
fun Verify320Preview() = VerifyFixture()

@Preview(name = "Verify code 360", widthDp = 360, heightDp = 760, showBackground = true)
@Composable
fun Verify360Preview() = VerifyFixture()

@Preview(name = "Verify code 411", widthDp = 411, heightDp = 860, showBackground = true)
@Composable
fun Verify411Preview() = VerifyFixture()

@Preview(name = "Verify code 360 fontScale 1.3", widthDp = 360, heightDp = 760, fontScale = 1.3f, showBackground = true)
@Composable
fun Verify360Font13Preview() = VerifyFixture()
