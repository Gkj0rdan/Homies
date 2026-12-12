package com.homies.men.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.R

@Composable
fun HomiesBrandMark(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 74.dp,
    titleFontSize: TextUnit = 42.sp,
    regFontSize: TextUnit = 14.sp,
    subtitleFontSize: TextUnit = 16.sp,
    dividerWidth: Dp = 44.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_homies_emblem),
            contentDescription = "HOMIES logo",
            modifier = Modifier.size(emblemSize)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = "HOMIES",
                color = Color.White,
                fontSize = titleFontSize,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "\u00AE",
                color = Color.White,
                fontSize = regFontSize,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HorizontalDivider(
                color = Color(0xFFB5CCE4).copy(alpha = 0.7f),
                thickness = 1.dp,
                modifier = Modifier.width(dividerWidth)
            )
            Text(
                text = "Men Ki Baat",
                color = Color(0xFFE6F0FA),
                fontSize = subtitleFontSize,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            HorizontalDivider(
                color = Color(0xFFB5CCE4).copy(alpha = 0.7f),
                thickness = 1.dp,
                modifier = Modifier.width(dividerWidth)
            )
        }
    }
}
