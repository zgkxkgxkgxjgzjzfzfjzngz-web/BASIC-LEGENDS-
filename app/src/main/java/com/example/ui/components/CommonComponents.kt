package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.AcademicBlue
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderBlueTint
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LightBlueContainer
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyAzure
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return "Rs. ${nf.format(amount)}"
}

fun formatDateShort(timestamp: Long): String {
    if (timestamp <= 0L) return "Never"
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(timestamp))
}

@Composable
fun CollegeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    label: String,
    statusType: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (statusType.uppercase()) {
        "APPROVED", "PAID", "ACTIVE", "PRESENT", "PASS" -> EmeraldSoft to EmeraldSuccess
        "PENDING", "PARTIAL", "LEAVE", "EXAMS" -> AmberSoft to AmberWarning
        "REJECTED", "ABSENT", "TRANSFERRED", "FAIL", "DISABLED" -> CrimsonSoft to CrimsonError
        else -> LightBlueContainer to DeepNavy
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PersonAvatar(
    name: String,
    photoPath: String?,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "BC" }

    val fileExists = !photoPath.isNullOrBlank() && File(photoPath).exists()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(LightBlueContainer)
            .border(1.5.dp, RoyalBlue.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (fileExists) {
            AsyncImage(
                model = File(photoPath!!),
                contentDescription = "$name photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (action != null) {
            Spacer(Modifier.width(8.dp))
            action()
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    CollegeCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = LightBlueContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = DeepNavy,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ClassEnrollmentBarChart(
    data: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val barColors = listOf(DeepNavy, RoyalBlue, AcademicBlue, SkyAzure, Color(0xFF38BDF8))

    Column(modifier = modifier.fillMaxWidth()) {
        if (data.isEmpty()) {
            Text(
                text = "No class enrollment data yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val count = data.size
                val slotWidth = size.width / count.toFloat()
                val barWidth = (slotWidth * 0.48f).coerceAtMost(48.dp.toPx())
                val chartHeight = size.height - 12.dp.toPx()

                // Baseline
                drawLine(
                    color = BorderBlueTint,
                    start = Offset(0f, chartHeight),
                    end = Offset(size.width, chartHeight),
                    strokeWidth = 2f
                )

                data.forEachIndexed { idx, (_, value) ->
                    val ratio = value.toFloat() / maxVal.toFloat()
                    val h = (chartHeight - 10.dp.toPx()) * ratio
                    val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val y = chartHeight - h
                    drawRoundRect(
                        color = barColors[idx % barColors.size],
                        topLeft = Offset(x, y),
                        size = Size(barWidth, h.coerceAtLeast(4f)),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                data.forEach { (label, count) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepNavy
                        )
                        Text(
                            text = label.replace("Year ", "Yr ").replace("Computer Science", "CS"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeeDistributionRingChart(
    paidFull: Double,
    paidPartial: Double,
    pending: Double,
    modifier: Modifier = Modifier
) {
    val total = (paidFull + paidPartial + pending).coerceAtLeast(1.0)
    val paidSweep = ((paidFull / total) * 360.0).toFloat()
    val partialSweep = ((paidPartial / total) * 360.0).toFloat()
    val pendingSweep = (360f - paidSweep - partialSweep).coerceAtLeast(0f)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(110.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                var startAngle = -90f
                if (paidSweep > 0f) {
                    drawArc(
                        color = EmeraldSuccess,
                        startAngle = startAngle,
                        sweepAngle = paidSweep,
                        useCenter = false,
                        style = stroke
                    )
                    startAngle += paidSweep
                }
                if (partialSweep > 0f) {
                    drawArc(
                        color = SkyAzure,
                        startAngle = startAngle,
                        sweepAngle = partialSweep,
                        useCenter = false,
                        style = stroke
                    )
                    startAngle += partialSweep
                }
                if (pendingSweep > 0f) {
                    drawArc(
                        color = AmberWarning,
                        startAngle = startAngle,
                        sweepAngle = pendingSweep,
                        useCenter = false,
                        style = stroke
                    )
                }
            }
            val pct = (((paidFull + paidPartial) / total) * 100).toInt()
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Collected",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LegendRow("Paid in Full", formatCurrency(paidFull), EmeraldSuccess)
            LegendRow("Partial Paid", formatCurrency(paidPartial), SkyAzure)
            LegendRow("Pending Balance", formatCurrency(pending), AmberWarning)
        }
    }
}

@Composable
private fun LegendRow(label: String, value: String, dotColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
