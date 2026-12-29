package com.silkreverie.app

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 可上传到移动真机云平台执行的端到端冒烟测试。 */
@RunWith(AndroidJUnit4::class)
class CoreFlowInstrumentedTest {
    private val composeRule = createAndroidComposeRule<MainActivity>()

    /**
     * v1.0.1 新增：本测试提交订单后会留下本地持久化数据。若同一设备再次运行，
     * 旧订单会让最后的「演示订单 · 无需支付」断言匹配到多个节点，旧购物袋也会影响数量断言。
     * 在 Activity 启动前清空应用的两份本地演示数据，保证每次运行都是从干净状态开始。
     */
    private class ClearLocalDemoStateRule : ExternalResource() {
        override fun before() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            for (name in listOf("silk_local_account", "silk_demo_state")) {
                context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
            }
        }
    }

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(ClearLocalDemoStateRule()).around(composeRule)

    @Test
    fun registerLoginAddToCartAndSubmitOrder() {
        val username = "cloud${System.currentTimeMillis()}"
        val password = "cloud-pass-2026"

        composeRule.onNodeWithTag("open_register").performClick()
        composeRule.onNodeWithTag("register_username").performTextInput(username)
        composeRule.onNodeWithTag("register_password").performTextInput(password)
        composeRule.onNodeWithTag("register_submit").performClick()
        composeRule.onNodeWithTag("login_password").performTextInput(password)
        composeRule.onNodeWithTag("login_submit").performClick()

        composeRule.onNodeWithText("商品").performClick()
        composeRule.onAllNodesWithContentDescription("选择规格并加入购物袋")[0].performClick()
        composeRule.onNodeWithText("确认加入 · ¥ 899").performClick()
        composeRule.onNodeWithText("购物袋").performClick()
        composeRule.onNodeWithText("结算（1）").performClick()
        composeRule.onNodeWithText("提交演示订单 · ¥ 899").performClick()
        composeRule.onNodeWithText("我的订单").assertExists()
        composeRule.onNodeWithText("演示订单 · 无需支付").assertExists()
    }
}
