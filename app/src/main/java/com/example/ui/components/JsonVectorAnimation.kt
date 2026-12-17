package com.example.ui.components

import androidx.annotation.RawRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R
import com.example.ui.theme.LocalIbmsPalette

/**
 * Hardware-accelerated Lottie JSON Vector Animation component backed by `lottie-compose`
 * (`res/raw/anim_*.json` Bodymovin compositions) with crisp center vector artwork.
 */
@Composable
fun JsonVectorAnimation(
    @RawRes rawJsonRes: Int,
    centerVectorRes: Int? = R.drawable.ic_hero_vault,
    size: Dp = 96.dp,
    accentColor: Color? = null,
    secondaryColor: Color? = null,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawJsonRes))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (composition != null) {
            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CircularProgressIndicator(
                color = accentColor ?: palette.mintInk,
                strokeWidth = 2.dp,
                modifier = Modifier.size(size * 0.55f)
            )
        }

        if (centerVectorRes != null) {
            Image(
                painter = painterResource(id = centerVectorRes),
                contentDescription = contentDescription,
                modifier = Modifier.size(size * 0.44f)
            )
        }
    }
}

@Composable
fun EmptyStateVectorCard(
    title: String,
    subtitle: String,
    @RawRes rawJsonRes: Int = R.raw.anim_empty_vault,
    vectorRes: Int = R.drawable.ic_empty_stock,
    modifier: Modifier = Modifier
) {
    val palette = LocalIbmsPalette.current
    Surface(
        color = palette.card,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JsonVectorAnimation(
                rawJsonRes = rawJsonRes,
                centerVectorRes = vectorRes,
                size = 90.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
