package com.example.ayucake.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.ayucake.R
import com.example.ayucake.ui.theme.CokelatAyu
import com.example.ayucake.ui.theme.KakaoAyu
import com.example.ayucake.ui.theme.KremAyu

@Composable
internal fun HeaderAyuCake(onKeluar: (() -> Unit)? = null, sedangMemuat: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(CokelatAyu, KakaoAyu)))
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.logo_ayu_cake),
            contentDescription = null,
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
        )
        Text(
            text = "Ayu Cake",
            style = MaterialTheme.typography.titleLarge,
            color = KremAyu,
            modifier = Modifier.weight(1f)
        )
        if (onKeluar != null) {
            TextButton(
                onClick = onKeluar,
                enabled = !sedangMemuat,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = KremAyu,
                    disabledContentColor = KremAyu.copy(alpha = 0.6f)
                )
            ) { Text("Keluar") }
        }
    }
}
