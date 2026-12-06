package com.example.matterstorage.view.biometric

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matterstorage.R
import com.example.matterstorage.security.showBiometricPrompt
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun BiometricScreen(
    viewModel: BiometricViewModel = hiltViewModel(),
    navigateToHome: () -> Unit = {}
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as FragmentActivity

    val promptTitle = stringResource(R.string.biometric_prompt_title)
    val noBiometricMessage = stringResource(R.string.biometric_noBiometric_message)

    val authenticate = {
        showBiometricPrompt(
            activity = activity,
            title = promptTitle,
            onSuccess = navigateToHome
        )
    }

    LaunchedEffect(status) {
        when (status) {
            LockStatus.OPEN -> {
                delay(800.milliseconds)
                navigateToHome()
            }

            LockStatus.NO_BIOMETRIC -> {
                Toast.makeText(
                    context,
                    noBiometricMessage,
                    Toast.LENGTH_LONG
                ).show()
                delay(800.milliseconds)
                navigateToHome()
            }

            LockStatus.LOCKED -> authenticate()
            LockStatus.CHECKING -> Unit
        }
    }

    BiometricContent(
        isLocked = status == LockStatus.LOCKED,
        onUnlockClick = authenticate
    )
}

@Composable
private fun BiometricContent(
    isLocked: Boolean,
    onUnlockClick: () -> Unit
) {
    Scaffold() { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(45.dp))
                    .background(color = MaterialTheme.colorScheme.primaryContainer)
                    .padding(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = null
                )
            }

            Spacer(modifier = Modifier.height(50.dp))

            Text(
                text = stringResource(R.string.app_name),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.biometric_caption_text),
            )

            Spacer(modifier = Modifier.height(50.dp))

            if (isLocked) {
                TextButton(
                    modifier = Modifier.width(150.dp),
                    onClick = onUnlockClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = stringResource(R.string.biometric_unlockButton_text),
                        modifier = Modifier.padding(5.dp)
                    )
                }
            }else{
                CircularProgressIndicator()
            }


            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Preview
@Composable
private fun BiometricContentPreview() {
    BiometricContent(
        isLocked = true, onUnlockClick = {}
    )
}