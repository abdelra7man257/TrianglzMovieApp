package com.trianglz.movieapp.designsystem.component.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trianglz.movieapp.designsystem.theme.MoviePreview
import com.trianglz.movieapp.designsystem.theme.MoviePreviews

@Stable
data class InfoItem(
    val label: String,
    val value: String,
)

private const val COLUMNS = 2

@Composable
fun InfoGrid(
    items: List<InfoItem>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items.chunked(COLUMNS).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                row.forEach { item ->
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            item.value,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                if (row.size < COLUMNS) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@MoviePreviews
@Composable
private fun InfoGridPreview() =
    MoviePreview {
        InfoGrid(
            listOf(
                InfoItem("Release date", "Mar 12, 2026"),
                InfoItem("Language", "English"),
                InfoItem("Status", "Released"),
            ),
            Modifier.padding(16.dp),
        )
    }
