package com.expiryoracle.app.presentation.result

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.presentation.theme.OracleAmber
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Joke certificate. Deliberately styled like the app, not like a medical or
 * government document. Never contains the camera frame.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CertificateCard(
    number: String,
    confidenceText: String,
    potentialText: String,
    conclusionText: String,
    isSample: Boolean,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val issuedOn = LocalDate.now()
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale))

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = OracleSurfaceElevated,
            border = BorderStroke(3.dp, OracleTeal)
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .border(1.dp, OracleTeal.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CenteredText(
                    stringResource(R.string.certificate_title),
                    MaterialTheme.typography.titleMedium,
                    OracleTeal
                )
                CenteredText(
                    stringResource(R.string.certificate_subtitle),
                    MaterialTheme.typography.bodyMedium,
                    OracleTextSecondary
                )
                CenteredText(
                    stringResource(R.string.certificate_number, number),
                    MaterialTheme.typography.labelLarge,
                    OracleTextPrimary
                )
                HorizontalDivider(color = OracleTeal.copy(alpha = 0.5f))
                CenteredText(
                    stringResource(R.string.certificate_body),
                    MaterialTheme.typography.bodyMedium,
                    OracleTextPrimary
                )
                CenteredText(confidenceText, MaterialTheme.typography.labelLarge, OracleTeal)
                CenteredText(potentialText, MaterialTheme.typography.labelLarge, OracleTeal)
                CenteredText(conclusionText, MaterialTheme.typography.bodyLarge, OracleTextPrimary)
                HorizontalDivider(color = OracleTeal.copy(alpha = 0.5f))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterVertically)) {
                        Text(
                            text = stringResource(R.string.certificate_signature),
                            style = MaterialTheme.typography.bodyLarge,
                            fontStyle = FontStyle.Italic,
                            color = OracleTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.certificate_issued, issuedOn),
                            style = MaterialTheme.typography.labelSmall,
                            color = OracleTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .rotate(-12f)
                            .sizeIn(minWidth = 96.dp, minHeight = 96.dp)
                            .border(2.dp, OracleAmber, CircleShape)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CenteredText(
                            stringResource(R.string.certificate_seal),
                            MaterialTheme.typography.labelSmall,
                            OracleAmber
                        )
                    }
                }

                CenteredText(
                    stringResource(R.string.result_disclaimer_banner),
                    MaterialTheme.typography.labelSmall,
                    OracleTextSecondary
                )
            }
        }

        if (isSample) {
            Column(
                modifier = Modifier.matchParentSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(3) {
                    Text(
                        text = stringResource(R.string.certificate_sample),
                        style = MaterialTheme.typography.displaySmall,
                        color = OracleAmber.copy(alpha = 0.45f),
                        modifier = Modifier.rotate(-24f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredText(
    text: String,
    style: TextStyle,
    color: Color
) {
    Text(text = text, style = style, color = color, textAlign = TextAlign.Center)
}
