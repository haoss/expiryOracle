package com.expiryoracle.app.presentation.result

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.settings.LabIdentity
import com.expiryoracle.app.domain.result.ObjectPack
import com.expiryoracle.app.presentation.components.nameRes
import kotlin.random.Random

private val LabelPaper = Color(0xFFF4F1E8)
private val LabelInk = Color(0xFF15191C)

/** Joke food-style label. The term is always an absurd event, never a date. */
@Composable
fun LabelCard(
    seed: Int,
    objectPack: ObjectPack,
    lab: LabIdentity,
    isSample: Boolean,
    modifier: Modifier = Modifier
) {
    val compositions = stringArrayResource(R.array.label_compositions)
    val storages = stringArrayResource(R.array.label_storage)
    val terms = stringArrayResource(R.array.label_best_before)
    val variant = labelVariantOf(seed, compositions.size, storages.size, terms.size)

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LabelPaper, RoundedCornerShape(10.dp))
                .padding(10.dp)
                .border(2.dp, LabelInk)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val locale = LocalConfiguration.current.locales[0]
            Text(
                text = if (lab.name.isBlank()) {
                    stringResource(R.string.label_header)
                } else {
                    stringResource(R.string.label_header_custom, lab.name.trim().uppercase(locale))
                },
                style = MaterialTheme.typography.labelSmall,
                color = LabelInk
            )
            Text(
                text = stringResource(
                    if (objectPack == ObjectPack.NONE) {
                        R.string.label_object_unknown
                    } else {
                        objectPack.nameRes
                    }
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = LabelInk
            )
            HorizontalDivider(thickness = 6.dp, color = LabelInk)
            LabelSection(R.string.label_composition_title, compositions[variant.composition])
            HorizontalDivider(color = LabelInk)
            LabelSection(R.string.label_storage_title, storages[variant.storage])
            HorizontalDivider(thickness = 3.dp, color = LabelInk)
            Text(
                text = stringResource(R.string.label_best_before_title),
                style = MaterialTheme.typography.labelLarge,
                color = LabelInk
            )
            Text(
                text = terms[variant.bestBefore],
                style = MaterialTheme.typography.titleMedium,
                color = LabelInk
            )
            HorizontalDivider(color = LabelInk)
            DecorativeBarcode(seed)
            Text(
                text = stringResource(R.string.label_barcode_caption),
                style = MaterialTheme.typography.labelSmall,
                color = LabelInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Text(
                text = stringResource(R.string.result_disclaimer_banner),
                style = MaterialTheme.typography.labelSmall,
                color = LabelInk
            )
        }
        if (isSample) SampleWatermark()
    }
}

@Composable
private fun LabelSection(titleRes: Int, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.labelLarge,
            color = LabelInk
        )
        Text(text = body, style = MaterialTheme.typography.bodyMedium, color = LabelInk)
    }
}

/** Bars of random width and height: looks like a barcode, encodes nothing. */
@Composable
private fun DecorativeBarcode(seed: Int) {
    Canvas(modifier = Modifier.fillMaxWidth().height(44.dp)) {
        val random = Random(seed)
        val unit = 2.dp.toPx()
        var x = 0f
        while (x < size.width - 3 * unit) {
            val width = unit * random.nextInt(1, 4)
            drawRect(
                color = LabelInk,
                topLeft = Offset(x, 0f),
                size = Size(width, size.height * (0.6f + 0.4f * random.nextFloat()))
            )
            x += width + unit * random.nextInt(1, 3)
        }
    }
}
