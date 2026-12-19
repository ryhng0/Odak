package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.StudyDateUtils
import java.util.Calendar
import kotlin.math.sin
import kotlin.random.Random

private data class DailyQuote(
    val text: String,
    val author: String
)

private val DailyQuotes = listOf(
    DailyQuote("Büyük işler, her gün atılan küçük ama istikrarlı adımlarla büyür.", "Lao Tzu"),
    DailyQuote("Disiplin, şu an istediğin şeyle en çok istediğin şey arasındaki köprüdür.", "Jim Rohn"),
    DailyQuote("Bugün ektiğin her dikkatli dakika, yarının huzurlu başarısına dönüşür.", "Anonim"),
    DailyQuote("Yavaş ilerlemekten korkma; yalnızca durmaktan kork.", "Çin Atasözü"),
    DailyQuote("Odaklanmak, hayır diyebilme sanatıdır.", "Steve Jobs"),
    DailyQuote("Başlamak için mükemmel anı bekleme; başladığın anı mükemmelleştir.", "Anonim"),
    DailyQuote("Kendine inandığın her an, yolun yarısını geçmiş sayılırsın.", "Theodore Roosevelt"),
    DailyQuote("Bilgi, paylaşıldıkça değil sadece; düzenli tekrar edildikçe kalıcı olur.", "Anonim"),
    DailyQuote("En uzun yolculuklar bile tek bir sakin adımla başlar.", "Lao Tzu"),
    DailyQuote("Bugün çalıştığın her konu, gelecekteki sana verdiğin en güzel hediyedir.", "Anonim"),
    DailyQuote("Başarı tesadüf değildir; sabır, merak ve düzenli emeğin eseridir.", "Anonim"),
    DailyQuote("Zihnini sakinleştir, önceliğini seç ve sadece bir sonraki 25 dakikaya odaklan.", "Anonim"),
    DailyQuote("Düzen, özgürlüğün ilk adımıdır.", "Anonim"),
    DailyQuote("Öğrenmek, zihni hiç yormadan besleyen tek yolculuktur.", "Leonardo da Vinci"),
    DailyQuote("Her zorluk, içinde yeni bir beceri kazandıran gizli bir fırsat taşır.", "Albert Einstein"),
    DailyQuote("Bugün dünden yüzde bir daha iyi olmak, yıl sonunda bambaşka bir sen demektir.", "James Clear")
)

private data class SplashFlake(
    val x: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val sway: Float,
    val alpha: Float
)

@Composable
fun DailyQuoteSplashScreen(
    onSkip: () -> Unit
) {
    val today = remember { StudyDateUtils.todayCalendar() }
    val quote = remember(today) {
        val dayOfYear = today.get(Calendar.DAY_OF_YEAR)
        DailyQuotes[dayOfYear % DailyQuotes.size]
    }
    val readableToday = remember(today) {
        val day = today.get(Calendar.DAY_OF_MONTH)
        val monthTitle = StudyDateUtils.fullMonthTitle(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH)
        )
        "$day $monthTitle"
    }

    val flakes = remember {
        val rng = Random(99)
        List(28) {
            SplashFlake(
                x = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.45f,
                radius = 2f + rng.nextFloat() * 3.2f,
                sway = 8f + rng.nextFloat() * 14f,
                alpha = 0.30f + rng.nextFloat() * 0.40f
            )
        }
    }

    val inf = rememberInfiniteTransition(label = "quote_splash")
    val snowProgress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.88f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skip_pulse"
    )
    val penguinTilt by inf.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "penguin_tilt"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSkip
            )
            .testTag("daily_quote_splash")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            flakes.forEach { f ->
                val y = ((f.yOffset + snowProgress * f.speed * 2f) % 1f) * (h + 30f) - 15f
                val x = (f.x * w + sin(snowProgress * 6.283f * 1.4f + f.yOffset * 10f) * f.sway).coerceIn(0f, w)
                drawCircle(
                    color = Color.White.copy(alpha = f.alpha),
                    radius = f.radius.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top date & label pill
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                shape = RoundedCornerShape(50.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AcUnit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Günün Sözü • $readableToday",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Center Quote Card with subtle hand-drawn penguin peeking above
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_penguin_mascot_sketch_1797683805694),
                    contentDescription = "El çizimi sevimli penguen",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(116.dp)
                        .graphicsLayer { rotationZ = penguinTilt }
                        .clip(RoundedCornerShape(32.dp))
                )

                Spacer(Modifier.height(14.dp))

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f),
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "“${quote.text}”",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontStyle = FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "— ${quote.author}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Bottom "Tap to skip" control
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50.dp),
                    onClick = onSkip,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .testTag("tap_to_skip_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tap to skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = "Geçmek için ekrana dokun",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
