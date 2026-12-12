package com.homies.men.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homies.men.R
import com.homies.men.ui.theme.HomiesSoftGrey

/**
 * Shared top-left header brand lockup used identically across Social, Evolve, and Seek Help
 * so the icon, "Homies®", and "Men Ki Baat" never jump positions or change size across tabs.
 */
@Composable
fun HomiesTopBarBrand(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = rowModifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_homies_emblem),
            contentDescription = "Homies",
            modifier = Modifier.size(38.dp)
        )
        Spacer(modifier = Modifier.width(9.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = "Homies",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.2.sp,
                    style = TextStyle(
                        lineHeight = 23.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
                Text(
                    text = "\u00AE",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(
                        lineHeight = 10.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier.padding(top = 2.dp, start = 1.dp)
                )
            }
            Text(
                text = "Men Ki Baat",
                color = HomiesSoftGrey,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                style = TextStyle(
                    lineHeight = 12.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                modifier = Modifier.offset(y = (-1).dp)
            )
        }
    }
}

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
