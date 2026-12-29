package com.silkreverie.app.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.silkreverie.app.data.LocalStore
import com.silkreverie.app.data.UserStore
import com.silkreverie.app.model.AuthPage
import com.silkreverie.app.model.CartItem
import com.silkreverie.app.model.FittingRecord
import com.silkreverie.app.model.Order
import com.silkreverie.app.model.Product
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.model.Route
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val userStore = UserStore(application)
    private val localStore = LocalStore(application)
    private val routes = mutableStateListOf<Route>(Route.Root)

    val currentRoute: Route get() = routes.last()
    var rootTab by mutableStateOf(RootTab.HOME)
        private set

    var authPage by mutableStateOf(AuthPage.LOGIN)
        private set
    var isAuthenticated by mutableStateOf(false)
        private set
    var currentUsername by mutableStateOf<String?>(null)
        private set
    var loginUsername by mutableStateOf("")
        private set
    var registerUsername by mutableStateOf("")
        private set
    var loginAttemptsLeft by mutableStateOf(MAX_LOGIN_ATTEMPTS)
        private set
    var loginMessage by mutableStateOf<String?>(null)
        private set
    var registerMessage by mutableStateOf<String?>(null)
        private set

    val cart = mutableStateListOf<CartItem>()
    val orders = mutableStateListOf<Order>()
    val fittingRecords = mutableStateListOf<FittingRecord>()
    var selectedFittingRecord by mutableStateOf<FittingRecord?>(null)
        private set

    var selectedFittingProduct by mutableStateOf<Product?>(null)
    var fittingPhoto by mutableStateOf<Uri?>(null)
    var fittingPhotoDemo by mutableStateOf(false)
    var privacyAgreed by mutableStateOf(false)
    var isGenerating by mutableStateOf(false)
        private set
    var notice by mutableStateOf<String?>(null)
        private set

    var recipient by mutableStateOf("陈同学")
    var phone by mutableStateOf("138 0000 2026")
    var address by mutableStateOf("广东省广州市天河区 华南师范大学")

    init {
        cart.addAll(localStore.loadCart())
        orders.addAll(localStore.loadOrders())
        fittingRecords.addAll(localStore.loadFittingRecords())
        localStore.recipient?.let { recipient = it }
        localStore.phone?.let { phone = it }
        localStore.address?.let { address = it }
        selectedFittingProduct = localStore.loadSelectedFittingProduct()
    }

    private fun persistState() {
        localStore.save(
            cart = cart,
            orders = orders,
            fittingRecords = fittingRecords,
            recipient = recipient,
            phone = phone,
            address = address,
            selectedFittingProductSpu = selectedFittingProduct?.spu
        )
    }

    fun updateLoginUsername(value: String) {
        loginUsername = value
        loginMessage = null
    }

    fun updateRegisterUsername(value: String) {
        registerUsername = value
        registerMessage = null
    }

    fun clearLoginMessage() {
        loginMessage = null
    }

    fun clearRegisterMessage() {
        registerMessage = null
    }

    fun openRegister() {
        registerUsername = loginUsername.trim()
        registerMessage = null
        loginMessage = null
        authPage = AuthPage.REGISTER
    }

    fun closeRegister() {
        registerMessage = null
        authPage = AuthPage.LOGIN
    }

    /** 密码由界面通过参数传入，不放入 ViewModel，旋转后密码输入框会清空。 */
    fun login(password: String) {
        val name = loginUsername.trim()
        when {
            !userStore.isRegistered() ->
                loginMessage = "尚未注册，请先创建本地演示账户；本次不消耗尝试次数。"

            name.isEmpty() || password.isEmpty() ->
                loginMessage = "请输入用户名和密码；本次不消耗尝试次数。"

            loginAttemptsLeft <= 0 ->
                loginMessage = "登录已锁定，请重新注册本地账户以重置次数。"

            userStore.checkCredentials(name, password) -> {
                loginAttemptsLeft = MAX_LOGIN_ATTEMPTS
                loginMessage = null
                currentUsername = name
                isAuthenticated = true
                routes.clear()
                routes.add(Route.Root)
                rootTab = RootTab.HOME
                notice = "本地登录成功，欢迎 $name"
            }

            else -> {
                loginAttemptsLeft -= 1
                loginMessage = if (loginAttemptsLeft == 0) {
                    "连续三次验证失败，登录已锁定；重新注册可重置次数。"
                } else {
                    "用户名或密码不正确，还可尝试 $loginAttemptsLeft 次。"
                }
            }
        }
    }

    /** 注册是完整往返：保存账户、返回登录、回填用户名并重置三次机会。 */
    fun register(password: String) {
        val name = registerUsername.trim()
        if (name.isEmpty() || password.isEmpty()) {
            registerMessage = "请填写用户名和密码后再完成注册。"
            return
        }
        userStore.register(name, password)
        loginUsername = name
        loginAttemptsLeft = MAX_LOGIN_ATTEMPTS
        loginMessage = "注册成功，用户名已回填；请输入密码完成登录。"
        registerUsername = ""
        registerMessage = null
        authPage = AuthPage.LOGIN
    }

    fun logout() {
        isAuthenticated = false
        currentUsername = null
        authPage = AuthPage.LOGIN
        loginAttemptsLeft = MAX_LOGIN_ATTEMPTS
        loginMessage = "已退出本地演示账户。"
        routes.clear()
        routes.add(Route.Root)
        rootTab = RootTab.HOME
    }

    fun selectTab(tab: RootTab) {
        rootTab = tab
        if (currentRoute != Route.Root) {
            routes.clear()
            routes.add(Route.Root)
        }
    }

    fun navigate(route: Route) = routes.add(route)

    fun back() {
        if (routes.size > 1) routes.removeAt(routes.lastIndex)
    }

    fun openProduct(product: Product) = navigate(Route.Detail(product))

    fun addToCart(product: Product, color: String = product.colors.first(), size: String = product.sizes.first(), quantity: Int = 1) {
        val key = "${product.spu}-$color-$size"
        val index = cart.indexOfFirst { it.key == key }
        if (index >= 0) {
            cart[index] = cart[index].copy(quantity = (cart[index].quantity + quantity).coerceAtMost(99))
        } else {
            cart.add(CartItem(product, color, size, quantity))
        }
        notice = "已加入购物袋"
        persistState()
    }

    fun toggleCartItem(key: String) {
        val index = cart.indexOfFirst { it.key == key }
        if (index >= 0) {
            cart[index] = cart[index].copy(checked = !cart[index].checked)
            persistState()
        }
    }

    fun toggleAll() {
        val target = !cart.all { it.checked }
        cart.indices.forEach { cart[it] = cart[it].copy(checked = target) }
        persistState()
    }

    fun changeQuantity(key: String, delta: Int) {
        val index = cart.indexOfFirst { it.key == key }
        if (index >= 0) {
            val quantity = cart[index].quantity + delta
            if (quantity <= 0) cart.removeAt(index)
            else cart[index] = cart[index].copy(quantity = quantity.coerceAtMost(99))
            persistState()
        }
    }

    fun removeChecked() {
        cart.removeAll { it.checked }
        notice = "已删除所选商品"
        persistState()
    }

    fun submitDemoOrder() {
        val selected = cart.filter { it.checked }
        if (selected.isEmpty()) return
        val now = Date()
        val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(now)
        val order = Order(
            orderNo = "OD-$date-A-${(orders.size + 1).toString().padStart(4, '0')}",
            itemCount = selected.sumOf { it.quantity },
            total = selected.sumOf { it.product.price * it.quantity },
            status = "演示订单 · 无需支付",
            createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(now)
        )
        orders.add(0, order)
        cart.removeAll { it.checked }
        routes.clear()
        routes.add(Route.Root)
        rootTab = RootTab.PROFILE
        routes.add(Route.Orders)
        notice = "演示订单已保存，无需支付；可在本页回看"
        persistState()
    }

    fun pickFittingProduct(product: Product) {
        selectedFittingProduct = product
        persistState()
        back()
    }

    fun openFittingRecord(record: FittingRecord) {
        selectedFittingRecord = record
        navigate(Route.FittingResult)
    }

    fun startFittingDemo() {
        val product = selectedFittingProduct ?: return
        if ((!fittingPhotoDemo && fittingPhoto == null) || !privacyAgreed || isGenerating) return
        isGenerating = true
        viewModelScope.launch {
            delay(1800)
            val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val record = FittingRecord("FT-$date-${fittingRecords.size + 1}", product, fittingPhoto)
            fittingRecords.add(0, record)
            selectedFittingRecord = record
            isGenerating = false
            persistState()
            navigate(Route.FittingResult)
        }
    }

    fun noticeAddressSaved() {
        persistState()
        notice = "地址已保存到本机"
    }

    fun consumeNotice() { notice = null }

    companion object {
        const val MAX_LOGIN_ATTEMPTS = 3
    }
}
