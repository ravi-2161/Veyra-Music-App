package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.VeyraBackground
import com.example.ui.theme.VeyraBorderGlass
import com.example.ui.theme.VeyraOnPrimaryContainer
import com.example.ui.theme.VeyraOnSurface
import com.example.ui.theme.VeyraOnSurfaceVariant
import com.example.ui.theme.VeyraPrimary
import com.example.ui.theme.VeyraPrimaryContainer
import com.example.ui.theme.VeyraSurfaceContainer
import com.example.ui.theme.VeyraSurfaceContainerHigh
import com.example.ui.theme.VeyraSurfaceContainerLow
import com.example.ui.theme.VeyraSpacing

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeScript: String,
    val initialLetter: String,
    val subtitle: String,
    val isPrimary: Boolean = false
)

@Composable
fun LanguageSelectionScreen(
    currentLanguage: String,
    onBack: () -> Unit,
    onSaveLanguage: (String) -> Unit,
    onShowToast: (String) -> Unit
) {
    var selectedLang by remember { mutableStateOf(currentLanguage.ifBlank { "Tamil" }) }

    val languages = listOf(
        LanguageOption("ta", "Tamil", "தமிழ்", "த", "தமிழ் • South Asian Heritage", isPrimary = true),
        LanguageOption("hi", "Hindi", "हिन्दी", "हि", "हिन्दी • Bollywood & Classical"),
        LanguageOption("en", "English", "English", "EN", "Global Pop & Electronic"),
        LanguageOption("te", "Telugu", "తెలుగు", "తె", "తెలుగు • Tollywood & Melodies"),
        LanguageOption("ml", "Malayalam", "മലയാളം", "മ", "മലയാളം • Soulful Acoustics")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeyraBackground)
            .padding(horizontal = VeyraSpacing.screenHorizontalPadding, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
            .testTag("screen_language_selection")
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VeyraSurfaceContainerLow)
                        .border(1.dp, VeyraBorderGlass, CircleShape)
                        .testTag("btn_back_language")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = VeyraOnSurface
                    )
                }

                Column {
                    Text(
                        text = "Select Language",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "AUDIO & INTERFACE",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VeyraSurfaceContainerLow)
                    .border(1.dp, VeyraBorderGlass, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Translate,
                    contentDescription = null,
                    tint = VeyraPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Heritage Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(VeyraSurfaceContainerLow.copy(alpha = 0.7f))
                .border(1.dp, VeyraBorderGlass, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=200&q=80",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, VeyraBorderGlass, RoundedCornerShape(12.dp))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(VeyraPrimaryContainer.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(VeyraPrimary)
                        )
                        Text(
                            text = "ACOUSTIC SOUL",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = VeyraPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "மொழி தேர்வு",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = VeyraOnSurface
                    )
                    Text(
                        text = "Personalize recommendations & lyrics",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 11.sp,
                        color = VeyraOnSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Language Radiogroup
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            languages.forEach { lang ->
                val isSelected = selectedLang.equals(lang.name, ignoreCase = true)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) VeyraSurfaceContainer else VeyraSurfaceContainerLow.copy(alpha = 0.5f))
                        .border(
                            1.dp,
                            if (isSelected) VeyraPrimary.copy(alpha = 0.6f) else VeyraBorderGlass,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedLang = lang.name }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) VeyraPrimaryContainer.copy(alpha = 0.2f) else VeyraSurfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lang.initialLetter,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isSelected) VeyraPrimary else VeyraOnSurfaceVariant
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = lang.name,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) VeyraPrimary else VeyraOnSurface
                                )
                                if (lang.isPrimary) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(VeyraPrimary.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Primary",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = VeyraPrimary
                                        )
                                    }
                                }
                            }
                            Text(
                                text = lang.subtitle,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 11.sp,
                                color = VeyraOnSurfaceVariant
                            )
                        }
                    }

                    // Radio indicator
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(VeyraPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = VeyraOnPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, VeyraOnSurfaceVariant.copy(alpha = 0.4f), CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save Language Button
        Button(
            onClick = {
                onSaveLanguage(selectedLang)
                onShowToast("Language set to $selectedLang!")
                onBack()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = VeyraPrimaryContainer,
                contentColor = VeyraOnPrimaryContainer
            ),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_save_language")
        ) {
            Text(
                text = "Apply Language",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(VeyraSpacing.screenBottomSpacing))
    }
}
