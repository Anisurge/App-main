package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors

@Composable
fun BerriesSettingsTab(
    uiState: SettingsUiState,
    onCodeChange: (String) -> Unit,
    onRedeem: () -> Unit,
    onClaimDaily: () -> Unit,
    onBuyPremium: () -> Unit,
    showPageHeader: Boolean = true,
) {
    val cardBg = if (AppColors.isDark) Color(0xFF14141F) else AppColors.surface
    val cardBorder = if (AppColors.isDark) Color.White.copy(alpha = 0.08f) else AppColors.border

    val cardShape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Berries",
                subtitle = "Cosmetic currency — earn, top up, or redeem",
                icon = Icons.Default.Star,
                iconColor = Color(0xFFFACC15),
            )
        }

        // ── HERO BENTO CARD: Balance & Daily Claim (Dock Frost Glass Surface) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = 0.50f),
                    spotColor = Color.Black.copy(alpha = 0.75f),
                )
                .clip(cardShape)
                .background(DockFrostCardBrush)
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFD54F).copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.05f),
                            Color(0xFFFFD54F).copy(alpha = 0.20f),
                        ),
                    ),
                    cardShape,
                )
                .padding(20.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "฿",
                            color = Color(0xFFFFD54F),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            formatBerries(uiState.shopCoins),
                            color = Color.White,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp,
                        )
                    }
                    if (uiState.rewardsLoginStreak > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFD54F).copy(alpha = 0.15f))
                                .border(0.8.dp, Color(0xFFFFD54F).copy(alpha = 0.30f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                "${uiState.rewardsLoginStreak} Day Streak",
                                color = Color(0xFFFFD54F),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onClaimDaily,
                    enabled = uiState.rewardsCanClaimDaily && !uiState.isClaimingDailyReward,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F1017),
                        disabledContainerColor = Color.White.copy(alpha = 0.15f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    if (uiState.isClaimingDailyReward) {
                        CircularProgressIndicator(
                            color = Color(0xFF0F1017),
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(
                            if (uiState.rewardsCanClaimDaily) "Claim Daily Berries (+${uiState.rewardsNextDaily})" else "Daily Claimed ✓",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }

        // ── ASYMMETRIC BENTO GRID: Earn Berries & Buy Berries ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Bento Tile 1: Earn Berries (Dock Frost Sky Blue Accent)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(
                        elevation = 10.dp,
                        shape = cardShape,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.70f),
                    )
                    .clip(cardShape)
                    .background(DockFrostCardBrush)
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.05f),
                                Color(0xFF38BDF8).copy(alpha = 0.18f),
                            ),
                        ),
                        cardShape,
                    )
                    .padding(18.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF38BDF8).copy(alpha = 0.15f))
                                .border(0.8.dp, Color(0xFF38BDF8).copy(alpha = 0.30f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.NorthEast,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Earn Bonus",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Watch episodes & chat daily to earn up to +150 ฿",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            // Bento Tile 2: Buy Berries (Dock Frost Gold Accent)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(
                        elevation = 10.dp,
                        shape = cardShape,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.70f),
                    )
                    .clip(cardShape)
                    .background(DockFrostCardBrush)
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFFFD54F).copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.18f),
                                Color.White.copy(alpha = 0.05f),
                                Color(0xFFFFD54F).copy(alpha = 0.18f),
                            ),
                        ),
                        cardShape,
                    )
                    .clickable(onClick = onBuyPremium)
                    .padding(18.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFD54F).copy(alpha = 0.15f))
                                .border(0.8.dp, Color(0xFFFFD54F).copy(alpha = 0.30f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "฿",
                                color = Color(0xFFFFD54F),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.NorthEast,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Top Up",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Top up for APNG frames & exclusive cosmetics",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }

        // ── BENTO TILE 3: Redeem Promo Code (Dynamic Glass Surface) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = 0.50f),
                    spotColor = Color.Black.copy(alpha = 0.75f),
                )
                .clip(cardShape)
                .background(DockFrostCardBrush)
                .border(1.dp, DockFrostBorderBrush, cardShape)
                .padding(20.dp),
        ) {
            Column {
                Text(
                    "Redeem Promo Code",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Enter a code to add Berries instantly to your account.",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.redeemCodeDraft,
                        onValueChange = onCodeChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("LAUNCH-2026", color = Color.White.copy(alpha = 0.40f), fontSize = 13.sp) },
                        singleLine = true,
                        enabled = !uiState.isRedeemingCode,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            cursorColor = AppColors.accent,
                            focusedContainerColor = Color.White.copy(alpha = 0.10f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                        ),
                    )
                    Button(
                        onClick = onRedeem,
                        enabled = uiState.redeemCodeDraft.isNotBlank() && !uiState.isRedeemingCode,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.accent,
                            contentColor = AppColors.onAccent,
                            disabledContainerColor = Color.White.copy(alpha = 0.12f),
                            disabledContentColor = Color.White.copy(alpha = 0.40f),
                        ),
                        modifier = Modifier.height(48.dp),
                    ) {
                        if (uiState.isRedeemingCode) {
                            CircularProgressIndicator(
                                color = AppColors.onAccent,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text("Redeem", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
