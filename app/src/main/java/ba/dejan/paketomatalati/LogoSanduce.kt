package ba.dejan.paketomatalati

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ba.dejan.paketomatalati.ui.theme.MainColor
import ba.dejan.paketomatalati.ui.theme.SecondaryColor

// Isto crno sanduče kao na ilustraciji paketomata na tabu Prijava.
@Composable
fun LogoSanduce() {
    Box(
        modifier = Modifier
            .size(width = 104.dp, height = 132.dp)
            .background(SecondaryColor, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.icon_view_in_ar),
            contentDescription = null,
            tint = MainColor,
            modifier = Modifier.size(76.dp)
        )
    }
}
