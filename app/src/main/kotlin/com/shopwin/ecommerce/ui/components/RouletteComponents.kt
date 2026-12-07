package com.shopwin.ecommerce.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.shopwin.ecommerce.model.Product
import com.shopwin.ecommerce.model.ShopwinConstants
import com.shopwin.ecommerce.ui.i18n.AppStrings
import com.shopwin.ecommerce.ui.theme.ShopwinGold
import com.shopwin.ecommerce.ui.theme.ShopwinGreen
import com.shopwin.ecommerce.ui.theme.ShopwinGreenBg
import com.shopwin.ecommerce.ui.theme.ShopwinInk
import com.shopwin.ecommerce.ui.theme.ShopwinMuted
import com.shopwin.ecommerce.ui.theme.ShopwinOrange
import com.shopwin.ecommerce.ui.theme.ShopwinPurple
import com.shopwin.ecommerce.ui.theme.ShopwinRed

private val WHEEL_COLORS = listOf(
    Color(0xFFFF4747),
    Color(0xFFFFB800),
    Color(0xFF7C3AED),
    Color(0xFF00A86B),
    Color(0xFFFF6A00),
    Color(0xFF2563EB),
    Color(0xFFEC4899),
    Color(0xFF14B8A6)
)

/**
 * Ruleta destacada en la parte superior de la pantalla principal.
 */
@Composable
fun TopRouletteBanner(
    hiddenExclusivesCount: Int,
    coins: Int,
    strings: AppStrings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "miniWheel")
    val slowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "miniWheelRot"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1F1638), Color(0xFF4C1D95), Color(0xFFB91C1C))
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Mini ruleta animada
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RouletteWheelCanvas(
                        modifier = Modifier
                            .size(54.dp)
                            .rotate(slowRotation)
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(ShopwinGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF1F1638),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = ShopwinGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = strings.rouletteBadge(hiddenExclusivesCount),
                            color = ShopwinGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = strings.rouletteTitle,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.rouletteSubtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = if (coins >= ShopwinConstants.ROULETTE_COST_COINS) ShopwinGold else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = strings.spinBtn,
                            color = if (coins >= ShopwinConstants.ROULETTE_COST_COINS) ShopwinInk else Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = if (coins >= ShopwinConstants.ROULETTE_COST_COINS) Color(0xFF92400E) else ShopwinGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${ShopwinConstants.ROULETTE_COST_COINS}",
                                color = if (coins >= ShopwinConstants.ROULETTE_COST_COINS) ShopwinInk else Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialogo de confirmacion antes de girar la ruleta.
 */
@Composable
fun RouletteConfirmDialog(
    coins: Int,
    strings: AppStrings,
    onConfirmSpin: () -> Unit,
    onWatchAdForCoins: () -> Unit,
    onDismiss: () -> Unit
) {
    val hasEnough = coins >= ShopwinConstants.ROULETTE_COST_COINS
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = ShopwinGold,
                modifier = Modifier.size(34.dp)
            )
        },
        title = {
            Text(
                text = strings.rouletteConfirmTitle,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        },
        text = if (hasEnough) {
            null
        } else {
            {
                Text(
                    text = strings.missingCoinsText(coins, ShopwinConstants.ROULETTE_COST_COINS),
                    textAlign = TextAlign.Center,
                    color = ShopwinMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            if (hasEnough) {
                Button(
                    onClick = onConfirmSpin,
                    colors = ButtonDefaults.buttonColors(containerColor = ShopwinRed)
                ) {
                    Text(
                        text = "${strings.spinBtn} (${ShopwinConstants.ROULETTE_COST_COINS} 🪙)",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                Button(
                    onClick = onWatchAdForCoins,
                    colors = ButtonDefaults.buttonColors(containerColor = ShopwinOrange)
                ) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.getCoins, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = ShopwinMuted)
            }
        }
    )
}

/**
 * Modal de la ruleta girando 4 segundos y revelando el producto ganador exclusivo.
 */
@Composable
fun RouletteWheelDialog(
    isSpinning: Boolean,
    prize: Product?,
    strings: AppStrings,
    isFavorite: Boolean,
    onToggleFavorite: (Product) -> Unit,
    onOpenDetail: () -> Unit,
    onDismiss: () -> Unit
) {
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            rotation.snapTo(0f)
            // 6 vueltas completas + angulo final aleatorio durante exactamente 4000ms (4 segundos)
            val targetAngle = 360f * 6f + (30..330).random().toFloat()
            rotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(
                    durationMillis = ShopwinConstants.ROULETTE_SPIN_DURATION_MS.toInt(),
                    easing = CubicBezierEasing(0.10f, 0.82f, 0.18f, 1.0f)
                )
            )
        }
    }

    Dialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !isSpinning, dismissOnClickOutside = !isSpinning)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isSpinning || prize == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.rouletteSpinningTitle,
                        color = ShopwinPurple,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.6.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RouletteWheelCanvas(
                            modifier = Modifier
                                .size(214.dp)
                                .rotate(rotation.value)
                        )
                        // Centro dorado
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(ShopwinGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("WIN", fontWeight = FontWeight.Black, fontSize = 11.sp, color = ShopwinInk)
                        }
                        // Puntero superior
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(28.dp)
                        ) {
                            val triangle = Path().apply {
                                moveTo(size.width / 2f, size.height)
                                lineTo(0f, 0f)
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(triangle, color = ShopwinInk)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = strings.rouletteSpinningSub,
                        color = ShopwinMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                // Revelacion del producto exclusivo ganador
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = ShopwinGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = strings.rouletteUnlockedBadge,
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF3F4F6))
                    ) {
                        AsyncImage(
                            model = prize.imageUrl,
                            contentDescription = prize.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        IconButton(
                            onClick = { onToggleFavorite(prize) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Guardar en favoritos",
                                tint = if (isFavorite) ShopwinRed else ShopwinInk
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.80f))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = strings.imageNicheBadge(prize.category),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = prize.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = ShopwinInk,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = ShopwinGreenBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "Margen +$${String.format("%.2f", prize.profitMargin)} (${prize.profitPercent}%)",
                                color = ShopwinGreen,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(color = Color(0xFFF3F4F6), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "Score ${prize.trendScore}/100",
                                color = ShopwinInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = prize.adAngle,
                        color = ShopwinMuted,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.close, maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = onOpenDetail,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ShopwinRed)
                        ) {
                            Text(strings.viewAnalysis, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouletteWheelCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sweep = 360f / WHEEL_COLORS.size
        val radius = size.minDimension / 2f
        val topLeft = Offset((size.width - radius * 2f) / 2f, (size.height - radius * 2f) / 2f)
        val arcSize = Size(radius * 2f, radius * 2f)

        WHEEL_COLORS.forEachIndexed { index, color ->
            drawArc(
                color = color,
                startAngle = index * sweep,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )
        }
        drawCircle(
            color = Color.White,
            radius = radius,
            style = Stroke(width = 6f)
        )
    }
}
