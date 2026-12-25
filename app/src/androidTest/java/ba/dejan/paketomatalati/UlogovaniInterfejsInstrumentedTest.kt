package ba.dejan.paketomatalati

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import ba.dejan.paketomatalati.ui.theme.PaketomatAlatiTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UlogovaniInterfejsInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun prikaziInterfejs() {
        composeRule.setContent {
            val context = LocalContext.current
            PaketomatAlatiTheme {
                UlogovaniInterfejs(
                    radnikData = RadnikData("Test Radnik", "qr", "1234"),
                    userPreferences = UserPreferences(context)
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun prijavaJePocetniTab() {
        composeRule.onNodeWithText("Prijava").assertIsSelected()
        composeRule.onNodeWithText("PRIJAVA NA PAKETOMAT").assertIsDisplayed()
    }

    @Test
    fun sistemskoNazadIzPodesavanjaVracaNaPrijavu() {
        composeRule.onNodeWithText("Podešavanja").performClick()
        composeRule.onNodeWithText("Prijavljeni radnik").assertIsDisplayed()
        composeRule.onNodeWithText("UPU S10 validacija").assertIsDisplayed()

        pritisniNazad()

        composeRule.onNodeWithText("PRIJAVA NA PAKETOMAT").assertIsDisplayed()
    }

    @Test
    fun unosOstajeSacuvanNakonPromjeneTaba() {
        composeRule.onNodeWithText("Generiši").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("RR123")

        pritisniNazad()
        composeRule.onNodeWithText("PRIJAVA NA PAKETOMAT").assertIsDisplayed()

        composeRule.onNodeWithText("Generiši").performClick()
        composeRule.onNode(hasSetTextAction()).assertTextContains("RR123")
    }

    private fun pritisniNazad() {
        composeRule.activity.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }
}
