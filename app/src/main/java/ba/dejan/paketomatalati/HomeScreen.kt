package ba.dejan.paketomatalati

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import ba.dejan.paketomatalati.ui.theme.MainColor
import ba.dejan.paketomatalati.ui.theme.MainColorTamnija
import ba.dejan.paketomatalati.ui.theme.SecondaryColor

@Composable
fun HomeScreen(radnikData: RadnikData) {
    var showLoginPopup by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(MainColor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PaketomatIlustracija(
                ikona = painterResource(id = R.drawable.icon_view_in_ar),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Text(
                text = "PAKETOMAT ALATI",
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 28.dp)
            )
        }
        Button(
            onClick = {
                val activity = context.findActivity() as? FragmentActivity
                if (activity != null) {
                    zatraziAutentifikaciju(activity) { showLoginPopup = true }
                } else {
                    showLoginPopup = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SecondaryColor,
                contentColor = MainColor
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
        ) {
            Text("PRIJAVA NA PAKETOMAT", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
    if (showLoginPopup) {
        BarcodeDialog(
            textZaKodiranje = radnikData.barCodeSifra,
            dodatniTekst = "Šifra: ${radnikData.sifraRadnika}",
            isQrCode = true,
            secure = true,
            onDismiss = { showLoginPopup = false }
        )
    }
}

private data class Vratanca(val kolona: Int, val red: Int, val visina: Int)

// Mreža paketomata je 4x4; srednja 2x2 polja zauzimaju velika vrata sa ikonom.
private val vratancaPaketomata = listOf(
    Vratanca(kolona = 0, red = 0, visina = 1),
    Vratanca(kolona = 0, red = 1, visina = 2),
    Vratanca(kolona = 0, red = 3, visina = 1),
    Vratanca(kolona = 1, red = 0, visina = 1),
    Vratanca(kolona = 1, red = 3, visina = 1),
    Vratanca(kolona = 2, red = 0, visina = 1),
    Vratanca(kolona = 2, red = 3, visina = 1),
    Vratanca(kolona = 3, red = 0, visina = 2),
    Vratanca(kolona = 3, red = 2, visina = 1),
    Vratanca(kolona = 3, red = 3, visina = 1)
)

@Composable
fun PaketomatIlustracija(ikona: Painter, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val razmak = 8.dp.toPx()
        val sirinaPolja = (size.width - razmak) / 4
        val visinaPolja = (size.height - razmak) / 4
        val radijus = CornerRadius(10.dp.toPx())
        val rucka = Size(4.dp.toPx(), 18.dp.toPx())

        vratancaPaketomata.forEach { vrata ->
            val pozicija = Offset(
                x = razmak + vrata.kolona * sirinaPolja,
                y = razmak + vrata.red * visinaPolja
            )
            val velicina = Size(
                width = sirinaPolja - razmak,
                height = vrata.visina * visinaPolja - razmak
            )
            drawRoundRect(MainColorTamnija, pozicija, velicina, radijus)
            drawRoundRect(
                color = MainColor,
                topLeft = Offset(
                    x = pozicija.x + velicina.width - rucka.width - 10.dp.toPx(),
                    y = pozicija.y + (velicina.height - rucka.height) / 2
                ),
                size = rucka,
                cornerRadius = CornerRadius(rucka.width / 2)
            )
        }

        val velikaVrata = Size(
            width = 2 * sirinaPolja - razmak,
            height = 2 * visinaPolja - razmak
        )
        val pozicijaVelikih = Offset(razmak + sirinaPolja, razmak + visinaPolja)
        drawRoundRect(
            color = SecondaryColor,
            topLeft = pozicijaVelikih,
            size = velikaVrata,
            cornerRadius = CornerRadius(20.dp.toPx())
        )
        val velicinaIkone = velikaVrata.minDimension * 0.7f
        translate(
            left = pozicijaVelikih.x + (velikaVrata.width - velicinaIkone) / 2,
            top = pozicijaVelikih.y + (velikaVrata.height - velicinaIkone) / 2
        ) {
            with(ikona) {
                draw(
                    size = Size(velicinaIkone, velicinaIkone),
                    colorFilter = ColorFilter.tint(MainColor)
                )
            }
        }
    }
}
