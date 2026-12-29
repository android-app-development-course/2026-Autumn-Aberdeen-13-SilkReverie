package com.silkreverie.app

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.silkreverie.app.data.DemoData
import com.silkreverie.app.data.UserStore
import com.silkreverie.app.model.FittingRecord
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import com.silkreverie.app.ui.SilkApp
import com.silkreverie.app.ui.theme.SilkReverieTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xhdpi")
class UiScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test fun login() {
        clearAccount()
        capture("login", newViewModel(), authEnabled = true)
    }

    @Test fun register() {
        clearAccount()
        capture("register", newViewModel().apply { openRegister() }, authEnabled = true)
    }

    @Test fun home() = capture("home", newViewModel())

    @Test fun shop() = capture("shop", newViewModel().apply { selectTab(RootTab.SHOP) })

    @Test fun detail() = capture("detail", newViewModel().apply { openProduct(DemoData.samples[0]) })

    @Test fun sku() {
        val vm = newViewModel().apply { selectTab(RootTab.SHOP) }
        capture("sku", vm) {
            composeRule.onAllNodesWithContentDescription("选择规格并加入购物袋")[0].performClick()
            composeRule.onNodeWithText("确认加入 · ¥ 899").assertExists()
        }
    }

    @Test fun cart() = capture("cart", newViewModel().apply {
        selectTab(RootTab.CART)
        addToCart(DemoData.samples[0], quantity = 1)
        addToCart(DemoData.samples[1], quantity = 2)
        consumeNotice()
    })

    @Test fun checkout() = capture("checkout", newViewModel().apply {
        addToCart(DemoData.samples[0], quantity = 1)
        consumeNotice()
        navigate(Route.Checkout)
    })

    @Test fun orders() = capture("orders", newViewModel().apply {
        addToCart(DemoData.samples[0])
        submitDemoOrder()
        consumeNotice()
    })

    @Test fun fitting() = capture("fitting", newViewModel().apply {
        selectTab(RootTab.FITTING)
        fittingPhotoDemo = true
        selectedFittingProduct = DemoData.samples[0]
        privacyAgreed = true
    })

    @Test fun pick() = capture("pick", newViewModel().apply {
        selectTab(RootTab.FITTING)
        navigate(Route.PickGoods)
    })

    @Test fun generating() {
        val vm = newViewModel().apply {
            selectTab(RootTab.FITTING)
            fittingPhotoDemo = true
            selectedFittingProduct = DemoData.samples[0]
            privacyAgreed = true
        }
        capture("generating", vm) {
            vm.startFittingDemo()
            composeRule.waitForIdle()
            composeRule.onNodeWithText("正在准备试衣效果界面…").assertExists()
        }
    }

    @Test fun records() = capture("records", newViewModel().apply {
        selectTab(RootTab.FITTING)
        fittingRecords.add(FittingRecord("FT-20261118-1", DemoData.samples[0], null))
        navigate(Route.FittingRecords)
    })

    @Test fun result() = capture("result", newViewModel().apply {
        selectTab(RootTab.FITTING)
        fittingPhotoDemo = true
        fittingRecords.add(FittingRecord("FT-20261118-1", DemoData.samples[0], null))
        navigate(Route.FittingResult)
    })

    private fun newViewModel() = AppViewModel(ApplicationProvider.getApplicationContext())

    private fun clearAccount() {
        ApplicationProvider.getApplicationContext<Application>()
            .getSharedPreferences(UserStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    private fun capture(
        name: String,
        viewModel: AppViewModel,
        authEnabled: Boolean = false,
        interact: (() -> Unit)? = null
    ) {
        composeRule.setContent {
            SilkReverieTheme { SilkApp(viewModel, authEnabled = authEnabled) }
        }
        composeRule.waitForIdle()
        interact?.invoke()
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(500)
        val decor = composeRule.activity.window.decorView
        check(decor.width > 0 && decor.height > 0) { "界面尚未完成布局" }
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        composeRule.runOnUiThread { decor.draw(android.graphics.Canvas(bitmap)) }
        val directory = File(System.getProperty("user.dir"), "build/outputs/screenshots")
        directory.mkdirs()
        val output = File(directory, "$name.png")
        FileOutputStream(output).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        check(output.exists() && output.length() > 1000) { "界面截图生成失败：$name" }
    }
}
