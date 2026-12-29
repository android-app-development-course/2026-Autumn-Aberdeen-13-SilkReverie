package com.silkreverie.app

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.silkreverie.app.data.UserStore
import com.silkreverie.app.model.AuthPage
import com.silkreverie.app.model.RootTab
import com.silkreverie.app.ui.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AuthViewModelTest {
    private lateinit var application: Application
    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        application.getSharedPreferences(UserStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
        viewModel = AppViewModel(application)
    }

    @Test
    fun unregisteredLoginShowsGuidanceWithoutConsumingAttempt() {
        viewModel.login("")

        assertFalse(viewModel.isAuthenticated)
        assertEquals(3, viewModel.loginAttemptsLeft)
        assertTrue(viewModel.loginMessage.orEmpty().contains("尚未注册"))
    }

    @Test
    fun registrationReturnsToLoginAndPrefillsOnlyUsername() {
        viewModel.openRegister()
        viewModel.updateRegisterUsername("peter")
        viewModel.register("secret")

        assertEquals(AuthPage.LOGIN, viewModel.authPage)
        assertEquals("peter", viewModel.loginUsername)
        assertEquals(3, viewModel.loginAttemptsLeft)
        assertTrue(UserStore(application).checkCredentials("peter", "secret"))
    }

    @Test
    fun emptyCredentialsAndWrongPasswordHaveDifferentEffects() {
        registerPeter()
        viewModel.login("")
        assertEquals(3, viewModel.loginAttemptsLeft)

        viewModel.login("wrong")
        assertEquals(2, viewModel.loginAttemptsLeft)
        assertTrue(viewModel.loginMessage.orEmpty().contains("还可尝试 2 次"))
    }

    @Test
    fun threeFailuresLockLoginAndNewRegistrationResetsCounter() {
        registerPeter()
        repeat(3) { viewModel.login("wrong") }

        assertEquals(0, viewModel.loginAttemptsLeft)
        assertFalse(viewModel.isAuthenticated)
        viewModel.login("secret")
        assertFalse(viewModel.isAuthenticated)

        viewModel.openRegister()
        viewModel.updateRegisterUsername("peter")
        viewModel.register("new-secret")
        assertEquals(3, viewModel.loginAttemptsLeft)
        viewModel.login("new-secret")
        assertTrue(viewModel.isAuthenticated)
    }

    @Test
    fun successfulLoginEntersHomeAndLogoutReturnsToLogin() {
        registerPeter()
        viewModel.login("secret")

        assertTrue(viewModel.isAuthenticated)
        assertEquals("peter", viewModel.currentUsername)
        assertEquals(RootTab.HOME, viewModel.rootTab)

        viewModel.logout()
        assertFalse(viewModel.isAuthenticated)
        assertNull(viewModel.currentUsername)
        assertEquals(AuthPage.LOGIN, viewModel.authPage)
    }

    @Test
    fun passwordIsStoredAsSaltedDigestRatherThanPlaintext() {
        val store = UserStore(application)
        store.register("peter", "secret")
        val firstDigest = preferences().getString("digest", null)
        val savedValues = preferences().all.values.map { it.toString() }
        assertFalse(savedValues.any { it.contains("secret") })

        store.register("peter", "secret")
        assertNotEquals(firstDigest, preferences().getString("digest", null))
        assertTrue(store.checkCredentials("peter", "secret"))
        assertFalse(store.checkCredentials("peter", "wrong"))
    }

    private fun registerPeter() {
        viewModel.openRegister()
        viewModel.updateRegisterUsername("peter")
        viewModel.register("secret")
    }

    private fun preferences() =
        application.getSharedPreferences(UserStore.PREFERENCES_NAME, Context.MODE_PRIVATE)
}
