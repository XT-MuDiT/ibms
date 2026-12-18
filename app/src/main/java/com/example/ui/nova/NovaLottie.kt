package com.example.ui.nova

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.R

/** Thin wrapper over lottie-compose for the three Nova animations in res/raw. */
@Composable
fun NovaLottie(
    @RawRes rawRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    iterations: Int = LottieConstants.IterateForever
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(rawRes))
    val progress by animateLottieCompositionAsState(composition = composition, iterations = iterations)
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier.size(size)
    )
}

object NovaAnimations {
    /** Green ring and tick with a saffron/mint burst. Plays once. */
    @get:RawRes val Success = R.raw.nova_success

    /** Three bouncing saffron dots. Loops. */
    @get:RawRes val Loading = R.raw.nova_loading

    /** An open box with sparkles. Loops. Use for "nothing here yet". */
    @get:RawRes val Empty = R.raw.nova_empty
}
