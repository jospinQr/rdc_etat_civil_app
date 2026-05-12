package org.megamind.rdc_etat_civil_app.ui.screen.auth

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.module
import org.megamind.rdc_etat_civil_app.ui.component.Logo
import org.megamind.rdc_etat_civil_app.ui.screen.auth.component.AuthTextField
import org.megamind.yangu_stock.ui.components.ErrorDialog
import org.megamind.yangu_stock.ui.components.LoadinDialog
import rdc_etat_civil_app.composeapp.generated.resources.Res
import rdc_etat_civil_app.composeapp.generated.resources.congo
import rdc_etat_civil_app.composeapp.generated.resources.logo
import rdc_etat_civil_app.composeapp.generated.resources.lvde
import rdc_etat_civil_app.composeapp.generated.resources.min
import rdc_etat_civil_app.composeapp.generated.resources.minju

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    onNavigateToMain: () -> Unit,
    viewModel: AuthViewModel = koinViewModel()

) {

    val uiState by viewModel.authUiState.collectAsStateWithLifecycle()


    LaunchedEffect(Unit) {
        viewModel.authUiEvent.collect {
            when (it) {
                AuthUiEvent.NavigateToMain -> onNavigateToMain()
                is AuthUiEvent.DisplayErroMessage -> viewModel.onErrorDialogShown(it.message)
            }
        }
    }

    LoginScreenContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onPasswordChange = viewModel::onPasswordChange,
        windowSizeClass = windowSizeClass,
        onLogin = { viewModel.onLogin() },
        onPassWordVisibilityChange = viewModel::onPassWordVisibilityChange,
        onErrorDialogDismiss = viewModel::onDialogDismiss
    )
}

@Composable
fun LoginScreenContent(
    windowSizeClass: WindowSizeClass,
    uiState: AuthUiState,
    onNameChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onLogin: () -> Unit = {},
    onPassWordVisibilityChange: () -> Unit = {},
    onErrorDialogDismiss: () -> Unit = {}

) {
    val nameFocusRequester = remember { FocusRequester() }

    LaunchedEffect(nameFocusRequester) {
        nameFocusRequester.requestFocus()
    }
    val isCompact = windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT
    Scaffold { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.Center) {

            Crossfade(
                targetState = isCompact,
                animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
            ) { isCompact ->

                if (isCompact) {

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.verticalScroll(
                            rememberScrollState()
                        )
                    ) {
                        Logo(size = 78.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        LoginCard(
                            uiState,
                            onNameChange,
                            onPasswordChange,

                            onLogin,
                            onPassWordVisibilityChange,
                            nameFocusRequester

                        )
                    }
                } else {
                    //Layout horizontal pour tablette/desktop
                    Box(Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
                            repeat(3) {
                                val boxColor = when (it) {
                                    0 -> Color.Blue
                                    1 -> Color.Yellow
                                    else -> Color.Red

                                }
                                Box(Modifier.height(8.dp).background(color = boxColor).weight(1f))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Logo(140.dp)
                        Spacer(modifier = Modifier.width(32.dp))
                        LoginCard(
                            uiState,
                            onNameChange,
                            onPasswordChange,

                            onLogin,
                            onPassWordVisibilityChange,
                            nameFocusRequester

                        )
                    }

                }
            }
        }

    }

//    if (uiState.isLoading) {
//        LoadinDialog()
//    }
    ErrorDialog(
        showDialog = uiState.showErrorDialog,
        onDismissRequest = onErrorDialogDismiss,
        errorMessage = uiState.errorDialogMessage
    )

}


@Composable
private fun LoginCard(
    uiState: AuthUiState,
    onNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onPassWordVisibilityChange: () -> Unit,
    nameFocusRequester: FocusRequester
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Authentification",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.width(12.dp))
            Icon(imageVector = Icons.Rounded.Lock, contentDescription = null)
        }
        Card(
            modifier = Modifier.padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            elevation = CardDefaults.cardElevation(8.dp),
            border = BorderStroke(1.dp, color = MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AuthTextField(
                    value = uiState.name,
                    onValueChange = onNameChange,
                    label = "Nom dutilisateur",
                    modifier = Modifier.focusRequester(nameFocusRequester),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null
                        )
                    },
                    isError = uiState.isNameError,
                    supportText = "Nom d'utilisateur requis",
                )
                Spacer(modifier = Modifier.height(12.dp))
                AuthTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Mot de passe",
                    visualTransformation = if (!uiState.isPassWordVisible) PasswordVisualTransformation(
                        mask = '*'
                    ) else VisualTransformation.None,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { onPassWordVisibilityChange() }) {
                            Icon(
                                imageVector = if (!uiState.isPassWordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    isError = uiState.isPasswordError,
                    supportText = "Mot de passe requis",
                    imeAction = ImeAction.Done,
                    onDone = { onLogin() }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(modifier = Modifier.fillMaxWidth(.5f), onClick = onLogin) {

                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(text = "Login", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))


            }
        }
    }

}


@Composable
@Preview(
    showBackground = true,
    widthDp = 800,
    heightDp = 600
)
fun LoginPreview() {

    LoginScreenContent(
        windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass,
        uiState = AuthUiState()
    )

}

