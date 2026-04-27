package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import rdc_etat_civil_app.composeapp.generated.resources.Res
import rdc_etat_civil_app.composeapp.generated.resources.min

@Composable
fun Logo(size: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {


        Text(
            "MINISTÈRE DE L’INTÉRIEUR, \n SECURITE, DECENTRALISATION ET AFFAIRES COUTUMIERES",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            textAlign = TextAlign.Center
        )
        Image(

            modifier = Modifier.size(size = size),
            painter = painterResource(Res.drawable.min),
            contentDescription = null,
            contentScale = ContentScale.Fit
        )

    }
}
