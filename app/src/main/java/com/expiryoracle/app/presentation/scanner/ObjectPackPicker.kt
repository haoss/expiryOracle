package com.expiryoracle.app.presentation.scanner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.expiryoracle.app.R
import com.expiryoracle.app.domain.result.ObjectPack
import com.expiryoracle.app.presentation.components.nameRes
import com.expiryoracle.app.presentation.theme.OracleSurface
import com.expiryoracle.app.presentation.theme.OracleSurfaceElevated
import com.expiryoracle.app.presentation.theme.OracleTeal
import com.expiryoracle.app.presentation.theme.OracleTextPrimary
import com.expiryoracle.app.presentation.theme.OracleTextSecondary

/** "What are we scanning?" chip that opens the list of verdict packs. */
@Composable
fun ObjectPackPicker(
    selected: ObjectPack,
    packsUnlocked: Boolean,
    onSelect: (ObjectPack) -> Unit,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }

    Surface(
        onClick = { isOpen = true },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = OracleSurface,
        border = BorderStroke(1.dp, OracleTeal.copy(alpha = 0.7f))
    ) {
        Text(
            text = stringResource(
                R.string.object_pack_chip,
                stringResource(selected.nameRes)
            ),
            style = MaterialTheme.typography.labelLarge,
            color = OracleTeal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }

    if (!isOpen) return

    AlertDialog(
        onDismissRequest = { isOpen = false },
        containerColor = OracleSurfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.object_pack_title),
                style = MaterialTheme.typography.titleMedium,
                color = OracleTeal
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                ObjectPack.entries.forEach { pack ->
                    val isLocked = !pack.isFree && !packsUnlocked
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                isOpen = false
                                if (isLocked) onLockedClick() else onSelect(pack)
                            }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(pack.nameRes),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (pack == selected) OracleTeal else OracleTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isLocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = stringResource(R.string.certificate_unlock),
                                tint = OracleTextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { isOpen = false }) {
                Text(text = stringResource(R.string.object_pack_close), color = OracleTeal)
            }
        }
    )
}
