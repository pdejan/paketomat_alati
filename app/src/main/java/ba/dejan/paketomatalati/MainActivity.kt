package ba.dejan.paketomatalati

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import ba.dejan.paketomatalati.ui.theme.PaketomatAlatiTheme
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import ba.dejan.paketomatalati.ui.theme.Background
import ba.dejan.paketomatalati.ui.theme.MainColor
import ba.dejan.paketomatalati.ui.theme.SecondaryColor

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema je uvijek svijetla, pa ikone sistemskih traka moraju ostati tamne.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.argb(0x80, 0x1B, 0x1B, 0x1B)
            )
        )
        val userPreferences = UserPreferences(this)
        setContent {
            PaketomatAlatiTheme {
                val stanje by userPreferences.radnikStanjeFlow.collectAsState(initial = RadnikStanje.Ucitavanje)
                Surface(color = Background) {
                    when (val trenutnoStanje = stanje) {
                        is RadnikStanje.Ucitavanje -> SplashScreen()
                        is RadnikStanje.Odjavljen -> LoginScreen(userPreferences = userPreferences)
                        is RadnikStanje.GreskaCitanja -> GreskaCitanjaScreen()
                        is RadnikStanje.GreskaPodataka -> {
                            val context = LocalContext.current
                            LaunchedEffect(Unit) {
                                Toast.makeText(
                                    context,
                                    "Sačuvani podaci se ne mogu pročitati. Unesi podatke ponovo.",
                                    Toast.LENGTH_LONG
                                ).show()
                                if (
                                    userPreferences.obrisiPodatke() is
                                    RezultatOperacijePodataka.Greska
                                ) {
                                    Toast.makeText(
                                        context,
                                        "Podaci se trenutno ne mogu obrisati. Pokušaj ponovo.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                            LoginScreen(userPreferences = userPreferences)
                        }
                        is RadnikStanje.Ulogovan -> UlogovaniInterfejs(
                            radnikData = trenutnoStanje.data,
                            userPreferences = userPreferences
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GreskaCitanjaScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = MainColor)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Sačuvani podaci se trenutno ne mogu učitati.",
            color = SecondaryColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Aplikacija će pokušati ponovo bez brisanja podataka.",
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        LogoSanduce()
    }
}

private enum class Ekran(val naziv: String, @param:DrawableRes val ikona: Int) {
    Prijava("Prijava", R.drawable.icon_qr_code_scanner),
    Generisi("Generiši", R.drawable.icon_barcode),
    Podesavanja("Podešavanja", R.drawable.icon_settings)
}

@Composable
fun UlogovaniInterfejs(radnikData: RadnikData, userPreferences: UserPreferences) {
    var trenutniEkran by remember { mutableStateOf(Ekran.Prijava) }
    val s10ValidacijaUkljucena by userPreferences.s10ValidacijaUkljucenaFlow.collectAsState(
        initial = true
    )
    // Unos preživljava promjenu taba, ali ne i promjenu režima validacije.
    var uneseniTekst by remember(s10ValidacijaUkljucena) { mutableStateOf("") }
    BackHandler(enabled = trenutniEkran != Ekran.Prijava) {
        trenutniEkran = Ekran.Prijava
    }
    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            DonjaNavigacija(
                trenutniEkran = trenutniEkran,
                onEkranOdabran = { trenutniEkran = it }
            )
        }
    ) { unutrasnjiRazmak ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(unutrasnjiRazmak)
                .consumeWindowInsets(unutrasnjiRazmak)
                .imePadding()
        ) {
            when (trenutniEkran) {
                Ekran.Prijava -> HomeScreen(radnikData = radnikData)
                Ekran.Generisi -> GenerateScreen(
                    uneseniTekst = uneseniTekst,
                    onUneseniTekstChange = { uneseniTekst = it },
                    s10ValidacijaUkljucena = s10ValidacijaUkljucena
                )
                Ekran.Podesavanja -> SettingsScreen(
                    radnikData = radnikData,
                    userPreferences = userPreferences,
                    s10ValidacijaUkljucena = s10ValidacijaUkljucena
                )
            }
        }
    }
}

@Composable
private fun DonjaNavigacija(
    trenutniEkran: Ekran,
    onEkranOdabran: (Ekran) -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        Ekran.entries.forEach { ekran ->
            NavigationBarItem(
                selected = ekran == trenutniEkran,
                onClick = { onEkranOdabran(ekran) },
                icon = {
                    Icon(
                        painter = painterResource(id = ekran.ikona),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(ekran.naziv) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SecondaryColor,
                    selectedTextColor = SecondaryColor,
                    indicatorColor = MainColor,
                    unselectedIconColor = Color.DarkGray,
                    unselectedTextColor = Color.DarkGray
                )
            )
        }
    }
}
