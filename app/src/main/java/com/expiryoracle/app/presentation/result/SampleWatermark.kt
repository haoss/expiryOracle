package com.expiryoracle.app.presentation.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import com.expiryoracle.app.R
import com.expiryoracle.app.presentation.theme.OracleAmber

/** Repeated diagonal mark over a Premium card preview. */
@Composable
fun BoxScope.SampleWatermark() {
    Column(
        modifier = Modifier.matchParentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(3) {
            Text(
                text = stringResource(R.string.certificate_sample),
                style = MaterialTheme.typography.displaySmall,
                color = OracleAmber.copy(alpha = 0.55f),
                modifier = Modifier.rotate(-24f)
            )
        }
    }
}
