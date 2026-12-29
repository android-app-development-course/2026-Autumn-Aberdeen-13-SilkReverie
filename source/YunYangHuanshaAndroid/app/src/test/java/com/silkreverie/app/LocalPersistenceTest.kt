package com.silkreverie.app

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.silkreverie.app.data.DemoData
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.model.Route
import com.silkreverie.app.ui.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLooper
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LocalPersistenceTest {
    private lateinit var application: Application

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        application.getSharedPreferences("silk_demo_state", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun cartAndAddressSurviveViewModelRecreation() {
        val viewModel = AppViewModel(application)
        viewModel.addToCart(DemoData.samples[0], quantity = 2)
        viewModel.recipient = "测试用户"
        viewModel.phone = "138 0000 0000"
        viewModel.address = "测试地址"
        viewModel.noticeAddressSaved()

        val restored = AppViewModel(application)
        assertEquals(1, restored.cart.size)
        assertEquals(2, restored.cart.first().quantity)
        assertEquals("测试用户", restored.recipient)
        assertEquals("测试地址", restored.address)
    }

    @Test
    fun submittedOrderAndCartRemovalSurviveRecreation() {
        val viewModel = AppViewModel(application)
        viewModel.addToCart(DemoData.samples[0])
        viewModel.submitDemoOrder()

        val restored = AppViewModel(application)
        assertTrue(restored.cart.isEmpty())
        assertEquals(1, restored.orders.size)
        assertEquals("演示订单 · 无需支付", restored.orders.first().status)
    }

    @Test
    fun fittingSelectionAndRecordSurviveRecreation() {
        val viewModel = AppViewModel(application)
        viewModel.selectTab(RootTab.FITTING)
        viewModel.navigate(Route.PickGoods)
        viewModel.pickFittingProduct(DemoData.samples[0])
        viewModel.fittingPhotoDemo = true
        viewModel.privacyAgreed = true
        viewModel.startFittingDemo()
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks()

        val restored = AppViewModel(application)
        assertEquals(DemoData.samples[0].spu, restored.selectedFittingProduct?.spu)
        assertEquals(1, restored.fittingRecords.size)
        assertEquals(viewModel.fittingRecords.first().taskNo, restored.fittingRecords.first().taskNo)
    }

    @Test
    fun cartSelectionAndQuantityChangesArePersisted() {
        val viewModel = AppViewModel(application)
        viewModel.addToCart(DemoData.samples[0])
        val key = viewModel.cart.first().key
        viewModel.toggleCartItem(key)
        viewModel.changeQuantity(key, 1)

        val restored = AppViewModel(application)
        assertEquals(2, restored.cart.first().quantity)
        assertEquals(false, restored.cart.first().checked)
    }

    @Test
    fun malformedLocalDataFallsBackToEmptyState() {
        application.getSharedPreferences("silk_demo_state", Context.MODE_PRIVATE)
            .edit().putString("cart", "not-json").putString("orders", "{broken")
            .commit()

        val restored = AppViewModel(application)
        assertTrue(restored.cart.isEmpty())
        assertTrue(restored.orders.isEmpty())
    }
}
