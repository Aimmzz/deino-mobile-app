package com.deino.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deino.core.designsystem.resources.Res
import com.deino.core.designsystem.resources.mascot_celebrate
import com.deino.core.designsystem.resources.mascot_normal
import com.deino.core.designsystem.resources.mascot_sad
import com.deino.core.designsystem.resources.mascot_sleep
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Pose inti maskot Deino (dari Figma, halaman Maskot). */
enum class MascotPose(internal val resource: DrawableResource) {
    Normal(Res.drawable.mascot_normal),
    Celebrate(Res.drawable.mascot_celebrate),
    Sleep(Res.drawable.mascot_sleep),
    Sad(Res.drawable.mascot_sad),
}

@Composable
fun DeinoMascot(pose: MascotPose, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(
        painter = painterResource(pose.resource),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

/** "Panggung" maskot: lingkaran berwarna dengan Deino di tengah (Figma "Panggung"). */
@Composable
fun MascotStage(
    pose: MascotPose,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    mascotSize: Dp = 170.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(backgroundColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        DeinoMascot(pose = pose, modifier = Modifier.size(mascotSize))
    }
}
