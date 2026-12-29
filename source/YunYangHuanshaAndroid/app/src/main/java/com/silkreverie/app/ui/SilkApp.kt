package com.silkreverie.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.silkreverie.app.model.AuthPage
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.screens.AddressScreen
import com.silkreverie.app.ui.screens.AuthFlow
import com.silkreverie.app.ui.screens.CartScreen
import com.silkreverie.app.ui.screens.CheckoutScreen
import com.silkreverie.app.ui.screens.DetailScreen
import com.silkreverie.app.ui.screens.FittingRecordsScreen
import com.silkreverie.app.ui.screens.FittingResultScreen
import com.silkreverie.app.ui.screens.FittingScreen
import com.silkreverie.app.ui.screens.HomeScreen
import com.silkreverie.app.ui.screens.OrdersScreen
import com.silkreverie.app.ui.screens.PickGoodsScreen
import com.silkreverie.app.ui.screens.ProductScreen
import com.silkreverie.app.ui.screens.ProfileScreen
import com.silkreverie.app.ui.theme.Hairline
import com.silkreverie.app.ui.theme.Ink
import com.silkreverie.app.ui.theme.InkMute
import com.silkreverie.app.ui.theme.Paper

@Composable
fun SilkApp(viewModel: AppViewModel, authEnabled: Boolean = true) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(viewModel.notice) {
        viewModel.notice?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeNotice()
        }
    }

    if (authEnabled && !viewModel.isAuthenticated) {
        BackHandler(enabled = viewModel.authPage == AuthPage.REGISTER) { viewModel.closeRegister() }
        AuthFlow(viewModel)
        return
    }

    BackHandler(enabled = viewModel.currentRoute != Route.Root) { viewModel.back() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Paper,
        bottomBar = {
            // Keep transient snackbars in layout flow above the bottom bar instead of
            // drawing them over bottom-anchored controls (SkuSheet confirm, checkout, ...).
            Column(Modifier.fillMaxWidth()) {
                SnackbarHost(snackbar, Modifier.fillMaxWidth())
                if (viewModel.currentRoute == Route.Root) {
                    NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
                        val items = listOf(
                            RootTab.HOME to Icons.Outlined.Home,
                            RootTab.SHOP to Icons.Outlined.GridView,
                            RootTab.FITTING to Icons.Outlined.AutoAwesome,
                            RootTab.CART to Icons.Outlined.ShoppingBag,
                            RootTab.PROFILE to Icons.Outlined.Person
                        )
                        items.forEach { (tab, icon) ->
                            NavigationBarItem(
                                selected = viewModel.rootTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Ink,
                                    selectedTextColor = Ink,
                                    unselectedIconColor = InkMute,
                                    unselectedTextColor = InkMute,
                                    indicatorColor = Paper
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = viewModel.currentRoute,
            modifier = Modifier.padding(padding),
            transitionSpec = {
                (fadeIn(animationSpec = tween(240)) + slideInHorizontally(animationSpec = tween(240)) { it / 8 }) togetherWith
                    (fadeOut(animationSpec = tween(180)) + slideOutHorizontally(animationSpec = tween(180)) { -it / 12 })
            },
            label = "页面切换"
        ) { route ->
            when (route) {
                Route.Root -> when (viewModel.rootTab) {
                    RootTab.HOME -> HomeScreen(viewModel)
                    RootTab.SHOP -> ProductScreen(viewModel)
                    RootTab.FITTING -> FittingScreen(viewModel)
                    RootTab.CART -> CartScreen(viewModel)
                    RootTab.PROFILE -> ProfileScreen(viewModel)
                }
                is Route.Detail -> DetailScreen(route.product, viewModel)
                Route.Checkout -> CheckoutScreen(viewModel)
                Route.Orders -> OrdersScreen(viewModel)
                Route.Address -> AddressScreen(viewModel)
                Route.PickGoods -> PickGoodsScreen(viewModel)
                Route.FittingResult -> FittingResultScreen(viewModel)
                Route.FittingRecords -> FittingRecordsScreen(viewModel)
            }
        }
    }
}
