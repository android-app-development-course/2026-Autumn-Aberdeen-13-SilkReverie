package com.silkreverie.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.silkreverie.app.model.AuthPage
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.components.InkButton
import com.silkreverie.app.ui.components.LineButton
import com.silkreverie.app.ui.components.WovenBackground
import com.silkreverie.app.ui.theme.Cinnabar
import com.silkreverie.app.ui.theme.Cream
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkDeep
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.Paper

@Composable
fun AuthFlow(viewModel: AppViewModel) {
    Box(Modifier.fillMaxSize().background(Paper)) {
        WovenBackground(false, Modifier.fillMaxSize())
        AnimatedContent(
            targetState = viewModel.authPage,
            transitionSpec = {
                val entering = targetState == AuthPage.REGISTER
                (fadeIn(tween(240)) + slideInHorizontally(tween(240)) { if (entering) it / 5 else -it / 5 }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { if (entering) -it / 6 else it / 6 })
            },
            label = "登录注册切换"
        ) { page ->
            when (page) {
                AuthPage.LOGIN -> LoginScreen(viewModel)
                AuthPage.REGISTER -> RegisterScreen(viewModel)
            }
        }
    }
}

@Composable
private fun LoginScreen(viewModel: AppViewModel) {
    // remember 而非 rememberSaveable：配置变化后保留次数和用户名，但清空密码。
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    AuthLayout {
        Text("MEMBER ACCESS · 会员通行", color = Cinnabar, style = MaterialTheme.typography.labelSmall)
        Text("登录云漾焕纱", Modifier.padding(top = 18.dp), style = MaterialTheme.typography.headlineLarge)
        Text(
            "以衣为媒，再见东方。登录后继续选购、试衣与管理你的演示订单。",
            Modifier.padding(top = 12.dp, bottom = 28.dp),
            color = InkMute,
            style = MaterialTheme.typography.bodyMedium
        )
        AuthField(
            label = "用户名",
            value = viewModel.loginUsername,
            onValueChange = viewModel::updateLoginUsername,
            placeholder = "请输入已注册的用户名",
            testTag = "login_username",
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(18.dp))
        AuthField(
            label = "密码",
            value = password,
            onValueChange = {
                password = it
                viewModel.clearLoginMessage()
            },
            placeholder = "请输入密码",
            testTag = "login_password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible },
            imeAction = ImeAction.Done,
            onSubmit = { if (viewModel.loginAttemptsLeft > 0) viewModel.login(password) }
        )
        AttemptsIndicator(viewModel.loginAttemptsLeft)
        AuthMessage(viewModel.loginMessage)
        Spacer(Modifier.height(22.dp))
        InkButton(
            text = "登录并进入",
            onClick = { viewModel.login(password) },
            modifier = Modifier.fillMaxWidth().testTag("login_submit"),
            enabled = viewModel.loginAttemptsLeft > 0
        )
        Spacer(Modifier.height(12.dp))
        LineButton(
            text = "注册新账户",
            onClick = viewModel::openRegister,
            modifier = Modifier.fillMaxWidth().testTag("open_register")
        )
        Spacer(Modifier.height(22.dp))
        Text(
            "本地演示账户 · 密码仅以加盐摘要保存在本机，不会上传",
            color = InkMute,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun RegisterScreen(viewModel: AppViewModel) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    AuthLayout(onBack = viewModel::closeRegister) {
        Text("NEW MEMBER · 创建账户", color = Cinnabar, style = MaterialTheme.typography.labelSmall)
        Text("注册，开启焕纱之旅", Modifier.padding(top = 18.dp), style = MaterialTheme.typography.headlineLarge)
        Text(
            "创建一个仅用于本机演示的账户。完成后返回登录页，并自动回填用户名。",
            Modifier.padding(top = 12.dp, bottom = 28.dp),
            color = InkMute,
            style = MaterialTheme.typography.bodyMedium
        )
        AuthField(
            label = "设置用户名",
            value = viewModel.registerUsername,
            onValueChange = viewModel::updateRegisterUsername,
            placeholder = "请输入用户名",
            testTag = "register_username",
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(18.dp))
        AuthField(
            label = "设置密码",
            value = password,
            onValueChange = {
                password = it
                viewModel.clearRegisterMessage()
            },
            placeholder = "请输入密码",
            testTag = "register_password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible },
            imeAction = ImeAction.Done,
            onSubmit = { viewModel.register(password) }
        )
        Text(
            "密码至少 6 位，建议同时包含字母和数字",
            Modifier.padding(top = 8.dp),
            color = InkMute,
            style = MaterialTheme.typography.bodySmall
        )
        AuthMessage(viewModel.registerMessage)
        Spacer(Modifier.height(24.dp))
        InkButton(
            text = "完成注册",
            onClick = { viewModel.register(password) },
            modifier = Modifier.fillMaxWidth().testTag("register_submit")
        )
        Spacer(Modifier.height(12.dp))
        LineButton(
            text = "返回登录",
            onClick = viewModel::closeRegister,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(22.dp))
        Text(
            "再次注册会替换本机已有账户，并重置登录尝试次数",
            color = InkMute,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun AuthLayout(onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onBack, Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, "返回登录", tint = Ink)
                }
                Spacer(Modifier.width(4.dp))
            }
            Box(Modifier.size(40.dp).background(InkDeep), contentAlignment = Alignment.Center) {
                Text("云", color = Cream, fontFamily = FontFamily.Serif, fontSize = 20.sp)
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text("SILKREVERIE", color = InkMute, style = MaterialTheme.typography.labelSmall)
                Text("云漾焕纱", style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(34.dp))
        content()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    imeAction: ImeAction,
    onSubmit: (() -> Unit)? = null
) {
    val focusManager = LocalFocusManager.current
    Text(label, color = InkMute, style = MaterialTheme.typography.bodySmall)
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
        placeholder = { Text(placeholder, color = InkMute.copy(alpha = .65f)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Down) },
            onDone = {
                focusManager.clearFocus()
                onSubmit?.invoke()
            }
        ),
        trailingIcon = if (isPassword) ({
            IconButton(onClick = { onTogglePassword?.invoke() }) {
                Icon(
                    if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                    tint = InkMute
                )
            }
        }) else null,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Ink,
            unfocusedIndicatorColor = Hairline,
            cursorColor = Cinnabar,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink
        )
    )
}

@Composable
private fun AttemptsIndicator(attemptsLeft: Int) {
    val activeColor = if (attemptsLeft <= 1) Cinnabar else Ink
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "剩余尝试次数  $attemptsLeft / ${AppViewModel.MAX_LOGIN_ATTEMPTS}",
            Modifier.weight(1f),
            color = if (attemptsLeft <= 1) Cinnabar else InkMute,
            style = MaterialTheme.typography.bodySmall
        )
        repeat(AppViewModel.MAX_LOGIN_ATTEMPTS) { index ->
            Box(
                Modifier.padding(start = 5.dp)
                    .width(20.dp)
                    .height(3.dp)
                    .background(if (index < attemptsLeft) activeColor else Hairline)
            )
        }
    }
}

@Composable
private fun AuthMessage(message: String?) {
    AnimatedVisibility(visible = message != null, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier.fillMaxWidth()
                .padding(top = 16.dp)
                .border(1.dp, Cinnabar.copy(alpha = .35f))
                .background(Cinnabar.copy(alpha = .055f))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(message.orEmpty(), color = Cinnabar, style = MaterialTheme.typography.bodySmall)
        }
    }
}
