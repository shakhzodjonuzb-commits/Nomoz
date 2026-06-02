package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.api.PrayerTimesResponse
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import com.example.data.model.PostureType
import com.example.data.model.StaticPrayerData
import com.example.data.repository.PrayerTimesState
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppLanguage as VMLanguage
import com.example.ui.viewmodel.AppGender as VMGender
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.NomozViewModel

// --- Custom focus outline modifier to implement beautiful D-pad highlight highlights on Android TV ---
fun Modifier.tvFocusBorder(
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    backgroundColor: Color = Color.Transparent
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { isFocused = it.isFocused }
        .background(
            color = if (isFocused) CardSurface.copy(alpha = 0.9f) else backgroundColor,
            shape = shape
        )
        .border(
            width = if (isFocused) 3.dp else 1.dp,
            color = if (isFocused) FocusHighlight else Color(0xFF233A2B),
            shape = shape
        )
        .padding(if (isFocused) 2.dp else 4.dp)
}

@Composable
fun DashboardScreen(viewModel: NomozViewModel) {
    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val gender by viewModel.selectedGender.collectAsStateWithLifecycle()
    val region by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val prayerState by viewModel.prayerState.collectAsStateWithLifecycle()

    val isLatin = language == VMLanguage.LATIN

    // Background gradient
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(EbonyBackground, Color(0xFF060B08))
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding()
        ) {
            // 1. Left Navigation Sidebar
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF070E0A))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Brand Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = "Mosque",
                        tint = GoldAccent,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "NOMOZ",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = TextIvory,
                        letterSpacing = 2.sp
                    )
                }

                // Nav Tabs
                val tabList = listOf(
                    Triple(AppTab.CLOCK, if (isLatin) "Sajda (Vaqtlar)" else "Сажда (Вақтлар)", Icons.Default.AccessTime),
                    Triple(AppTab.LEARN, if (isLatin) "Namozo'rganish" else "Намоз ўрганиш", Icons.Default.MenuBook),
                    Triple(AppTab.TASBIH, if (isLatin) "Tasbih" else "Тасбеҳ", Icons.Default.Lens),
                    Triple(AppTab.QURAN, if (isLatin) "Qur'on & Duolar" else "Қуръон & Дуолар", Icons.Default.MenuBook),
                    Triple(AppTab.AI_SCHOLAR, if (isLatin) "Nomoz AI" else "Номоз АИ", Icons.Default.AutoAwesome)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tabList) { item ->
                        val tab = item.first
                        val label = item.second
                        val icon = item.third
                        val isSelected = currentTab == tab
                        Surface(
                            onClick = { viewModel.setTab(tab) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .tvFocusBorder(RoundedCornerShape(10.dp))
                                .testTag("nav_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) EmeraldDeep else Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) GoldAccent else TextOlive,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = label,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) TextIvory else TextOlive,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Divider
                HorizontalDivider(color = Color(0xFF1E3526), modifier = Modifier.padding(vertical = 12.dp))

                // Bottom Language Toggles & Genders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Language clicker
                    Button(
                        onClick = { viewModel.toggleLanguage() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF132A1D)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .tvFocusBorder(RoundedCornerShape(8.dp))
                            .testTag("lang_toggle_button"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (isLatin) "Kirillcha" else "Lotincha",
                            fontSize = 12.sp,
                            color = GoldAccent
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Gender Switcher
                    Button(
                        onClick = {
                            viewModel.setGender(
                                if (gender == VMGender.MALE) VMGender.FEMALE else VMGender.MALE
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF132A1D)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .tvFocusBorder(RoundedCornerShape(8.dp))
                            .testTag("gender_toggle_button"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (gender == VMGender.MALE) {
                                if (isLatin) "Erkak" else "Эркак"
                            } else {
                                if (isLatin) "Ayol" else "Аёл"
                            },
                            fontSize = 12.sp,
                            color = TextIvory
                        )
                    }
                }
            }

            // Divider vertical
            VerticalDivider(color = Color(0xFF12231A))

            // 2. Right Content dashboard
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(24.dp)
            ) {
                Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        AppTab.CLOCK -> ClockTab(viewModel, prayerState, isLatin, region)
                        AppTab.LEARN -> LearnTab(viewModel, gender, isLatin)
                        AppTab.TASBIH -> TasbihTab(viewModel, isLatin)
                        AppTab.QURAN -> QuranTab(isLatin)
                        AppTab.AI_SCHOLAR -> AIScholarTab(viewModel, isLatin)
                    }
                }
            }
        }
    }
}

// ==========================================
// COLUMN 1: SAJDA CLOCK HOME GRID
// ==========================================
@Composable
fun ClockTab(
    viewModel: NomozViewModel,
    prayerState: PrayerTimesState,
    isLatin: Boolean,
    region: String
) {
    val currentTime by viewModel.currentTimeText.collectAsStateWithLifecycle()
    val hijriDate by viewModel.hijriDateText.collectAsStateWithLifecycle()
    val gregorianDate by viewModel.gregorianDateText.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayerName.collectAsStateWithLifecycle()
    val countdown by viewModel.countdownRemainder.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ticker and Countdown Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF1D3526)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left part: Region, Gregorian & Hijri Date
                    Column {
                        // Region Selector Horizontal Flow
                        Text(
                            text = if (isLatin) "Namoz Vaqti: $region" else "Намоз Вақти: ${viewModel.regionsMap[region] ?: region}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = gregorianDate, fontSize = 16.sp, color = TextIvory)
                        Text(text = hijriDate, fontSize = 14.sp, color = TextOlive)

                        Spacer(modifier = Modifier.height(14.dp))
                        // Region selection chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(viewModel.regionsMap.keys.toList()) { rName ->
                                val isRegSelected = region == rName
                                Surface(
                                    onClick = { viewModel.setRegion(rName) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (isRegSelected) EmeraldPrimary else Color(0xFF10281C),
                                    modifier = Modifier.tvFocusBorder(RoundedCornerShape(20.dp))
                                ) {
                                    Text(
                                        text = if (isLatin) rName else viewModel.regionsMap[rName] ?: rName,
                                        fontSize = 12.sp,
                                        color = TextIvory,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Middle/Right: Giant TV Clock and Dynamic Countdown
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = currentTime,
                            fontSize = 48.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = FocusHighlight,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.HourglassEmpty,
                                contentDescription = "",
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLatin) "Keyingi Namoz: $nextPrayer" else "Кейинги Намоз: $nextPrayer",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextIvory
                            )
                        }
                        Text(
                            text = "-$countdown",
                            fontSize = 22.sp,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Times Grid
        item {
            when (prayerState) {
                is PrayerTimesState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                    }
                }
                is PrayerTimesState.Success -> {
                    val times = prayerState.info.times
                    val timeList = listOf(
                        Pair(if (isLatin) "Tong (Saharlik)" else "Тонг (Саҳарлик)", times.tongSaharlik),
                        Pair(if (isLatin) "Quyosh" else "Қуёш", times.quyosh),
                        Pair(if (isLatin) "Peshin" else "Пешин", times.peshin),
                        Pair(if (isLatin) "Asr" else "Аср", times.asr),
                        Pair(if (isLatin) "Shom (Iftor)" else "Шом (Ифтор)", times.shomIftor),
                        Pair(if (isLatin) "Hufton" else "Ҳуфтон", times.hufton)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        timeList.forEach { (pLabel, pTime) ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .tvFocusBorder(RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = pLabel,
                                        fontSize = 12.sp,
                                        color = TextOlive,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = pTime,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }
                    }
                }
                is PrayerTimesState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF331418)),
                        border = BorderStroke(1.dp, Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isLatin) "Ma'lumot olishda xato yuz berdi" else "Маълумот олишда хато юз берди",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = prayerState.message, color = TextIvory, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // TV App Tip/Welcome banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1911)),
                border = BorderStroke(1.dp, Color(0xFF1E3F2A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tv,
                        contentDescription = "TV Mod",
                        tint = FocusHighlight,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = if (isLatin) "Android TV Rejimi Faol" else "Android ТВ Режими Фаол",
                            color = TextIvory,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isLatin) {
                                "Pult yo'nalish tugmalari (D-pad) orqali interfeyslarni oson boshqaring va ekranda yorug' yashil fokus chegaralaridan yo'nalish oling."
                            } else {
                                "Пульт йўналиш тугмалари (D-pad) орқали интерфейсларни осон бошқаринг ва экранда ёруғ яшил фокус чегараларидан йўналиш олинг."
                            },
                            color = TextOlive,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// COLUMN 2: NAMOZ LEARNING CAROUSEL
// ==========================================
@Composable
fun LearnTab(viewModel: NomozViewModel, gender: VMGender, isLatin: Boolean) {
    val prayers = StaticPrayerData.prayerTypes
    var activePrayer by remember { mutableStateOf(prayers.first()) }
    var activeStepIdx by remember { mutableStateOf(0) }

    val activeStep = activePrayer.steps.getOrNull(activeStepIdx) ?: activePrayer.steps.first()

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Column list of Prayers to choose from
        Column(
            modifier = Modifier
                .width(200.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isLatin) "Namozlar" else "Намозлар",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent
            )

            prayers.forEach { pr ->
                val isPSelected = pr.id == activePrayer.id
                Surface(
                    onClick = {
                        activePrayer = pr
                        activeStepIdx = 0
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPSelected) EmeraldDeep else Color(0xFF101C14),
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusBorder(RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isLatin) pr.nameLatin else pr.nameCyrillic,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextIvory
                        )
                        Text(
                            text = if (isLatin) pr.rakatsLatin else pr.rakatsCyrillic,
                            fontSize = 12.sp,
                            color = TextOlive
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Center Area: Main Step Interactive Guide with beautiful canvas drawing
        Card(
            modifier = Modifier.weight(1.0f).fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF1D3526))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header (Progress Indicator)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLatin) activeStep.titleLatin else activeStep.titleCyrillic,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    Text(
                        text = "${activeStepIdx + 1} / ${activePrayer.steps.size}",
                        fontSize = 14.sp,
                        color = TextOlive,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Left 35%: Beautiful custom procedural Canvas posture visualizer
                    Box(
                        modifier = Modifier
                            .weight(0.35f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F1B14))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PostureVisualizerCanvas(activeStep.posture, gender)
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Right 65%: Arabic Text, Transliteration, Translation and description
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .fillMaxHeight()
                    ) {
                        // Recitation Box (with big Arabic font)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.5f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF09120D))
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Column {
                                Text(
                                    text = activeStep.arabic,
                                    fontSize = 24.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth(),
                                    lineHeight = 36.sp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isLatin) activeStep.translitLatin else activeStep.translitCyrillic,
                                    fontSize = 14.sp,
                                    color = TextIvory,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Actions and Posture details box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.5f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF101B14))
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = if (isLatin) activeStep.descLatin else activeStep.descCyrillic,
                                fontSize = 13.sp,
                                color = TextOlive,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Navigation Controls (Prey & Next) with TV Focus states
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { if (activeStepIdx > 0) activeStepIdx-- },
                        enabled = activeStepIdx > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3626)),
                        modifier = Modifier
                            .width(130.dp)
                            .tvFocusBorder(RoundedCornerShape(8.dp))
                            .testTag("prev_step_button")
                    ) {
                        Text(text = if (isLatin) "Ortga" else "Ортга", color = TextIvory)
                    }

                    // Simple slider visualization
                    LinearProgressIndicator(
                        progress = { (activeStepIdx + 1).toFloat() / activePrayer.steps.size },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 24.dp)
                            .height(6.dp)
                            .clip(CircleShape),
                        color = FocusHighlight,
                        trackColor = Color(0xFF182E20)
                    )

                    Button(
                        onClick = { if (activeStepIdx < activePrayer.steps.size - 1) activeStepIdx++ },
                        enabled = activeStepIdx < activePrayer.steps.size - 1,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3626)),
                        modifier = Modifier
                            .width(130.dp)
                            .tvFocusBorder(RoundedCornerShape(8.dp))
                            .testTag("next_step_button")
                    ) {
                        Text(text = if (isLatin) "Keyingi" else "Кейинги", color = TextIvory)
                    }
                }
            }
        }
    }
}

// Draw a beautiful procedural stylized silhouette illustration of the posture using Kotlin DrawScope vector drawing!
@Composable
fun PostureVisualizerCanvas(posture: PostureType, gender: VMGender) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val color = if (gender == VMGender.MALE) EmeraldPrimary else GoldAccent
        val strokeW = 4f

        when (posture) {
            PostureType.NIYAT, PostureType.QIYAM -> {
                // Draw a beautiful geometric standing prayer figure
                // Head
                drawCircle(color = color, radius = 15f, center = Offset(w / 2, h * 0.2f))
                // Neck to spine
                drawLine(color = color, start = Offset(w/2, h*0.25f), end = Offset(w/2, h*0.6f), strokeWidth = strokeW)
                // Folded Hands on the chest (Male vs Female)
                if (gender == VMGender.MALE) {
                    // Folded at navel (lower)
                    drawLine(color = color, start = Offset(w/2 - 25f, h*0.48f), end = Offset(w/2 + 25f, h*0.48f), strokeWidth = strokeW + 1f)
                    drawLine(color = color, start = Offset(w/2 - 25f, h*0.48f), end = Offset(w/2 - 25f, h*0.35f), strokeWidth = strokeW)
                    drawLine(color = color, start = Offset(w/2 + 25f, h*0.48f), end = Offset(w/2 + 25f, h*0.35f), strokeWidth = strokeW)
                } else {
                    // Folded at chest (higher)
                    drawLine(color = color, start = Offset(w/2 - 20f, h*0.38f), end = Offset(w/2 + 20f, h*0.38f), strokeWidth = strokeW + 1f)
                    drawLine(color = color, start = Offset(w/2 - 20f, h*0.38f), end = Offset(w/2 - 20f, h*0.32f), strokeWidth = strokeW)
                    drawLine(color = color, start = Offset(w/2 + 20f, h*0.38f), end = Offset(w/2 + 20f, h*0.32f), strokeWidth = strokeW)
                }
                // Legs (standing close)
                drawLine(color = color, start = Offset(w/2 - 10f, h*0.6f), end = Offset(w/2 - 10f, h*0.9f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 10f, h*0.6f), end = Offset(w/2 + 10f, h*0.9f), strokeWidth = strokeW)
            }
            PostureType.TAKBIR -> {
                // Standing with raised hands
                drawCircle(color = color, radius = 15f, center = Offset(w / 2, h * 0.2f))
                drawLine(color = color, start = Offset(w/2, h*0.25f), end = Offset(w/2, h*0.6f), strokeWidth = strokeW)
                // Hands raised to ears
                drawLine(color = color, start = Offset(w/2 - 35f, h*0.18f), end = Offset(w/2 - 35f, h*0.3f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 35f, h*0.18f), end = Offset(w/2 + 35f, h*0.3f), strokeWidth = strokeW)
                // Connect shoulders to hands
                drawLine(color = color, start = Offset(w/2, h*0.3f), end = Offset(w/2 - 35f, h*0.3f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2, h*0.3f), end = Offset(w/2 + 35f, h*0.3f), strokeWidth = strokeW)
                // Legs
                drawLine(color = color, start = Offset(w/2 - 12f, h*0.6f), end = Offset(w/2 - 12f, h*0.9f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 12f, h*0.6f), end = Offset(w/2 + 12f, h*0.9f), strokeWidth = strokeW)
            }
            PostureType.RUKU -> {
                // Bowed figure 90 deg (Male) vs 45 deg (Female)
                if (gender == VMGender.MALE) {
                    drawCircle(color = color, radius = 15f, center = Offset(w / 2 - 40f, h * 0.4f))
                    // Horizontal spine
                    drawLine(color = color, start = Offset(w/2 + 15f, h*0.42f), end = Offset(w/2 - 30f, h*0.42f), strokeWidth = strokeW)
                    // Arms reaching knees
                    drawLine(color = color, start = Offset(w/2 - 25f, h*0.42f), end = Offset(w/2 + 10f, h*0.65f), strokeWidth = strokeW)
                    // Legs straight
                    drawLine(color = color, start = Offset(w/2 + 15f, h*0.42f), end = Offset(w/2 + 15f, h*0.85f), strokeWidth = strokeW)
                } else {
                    // Less bowed
                    drawCircle(color = color, radius = 15f, center = Offset(w / 2 - 30f, h * 0.35f))
                    // Angled spine
                    drawLine(color = color, start = Offset(w/2 + 15f, h*0.48f), end = Offset(w/2 - 20f, h*0.38f), strokeWidth = strokeW)
                    // Arms
                    drawLine(color = color, start = Offset(w/2 - 15f, h*0.40f), end = Offset(w/2 + 10f, h*0.68f), strokeWidth = strokeW)
                    // Legs
                    drawLine(color = color, start = Offset(w/2 + 15f, h*0.48f), end = Offset(w/2 + 15f, h*0.85f), strokeWidth = strokeW)
                }
            }
            PostureType.QAVMAH -> {
                // Standing simple (Qavmah)
                drawCircle(color = color, radius = 15f, center = Offset(w / 2, h * 0.2f))
                drawLine(color = color, start = Offset(w/2, h*0.25f), end = Offset(w/2, h*0.6f), strokeWidth = strokeW)
                // Hands on the sides
                drawLine(color = color, start = Offset(w/2 - 15f, h*0.3f), end = Offset(w/2 - 15f, h*0.5f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 15f, h*0.28f), end = Offset(w/2 + 15f, h*0.5f), strokeWidth = strokeW)
                // Legs
                drawLine(color = color, start = Offset(w/2 - 8f, h*0.6f), end = Offset(w/2 - 8f, h*0.9f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 8f, h*0.6f), end = Offset(w/2 + 8f, h*0.9f), strokeWidth = strokeW)
            }
            PostureType.SAJDAH -> {
                // Bowed to ground fully
                // Ground line
                drawLine(color = Color(0xFF1E3526), start = Offset(w*0.1f, h*0.85f), end = Offset(w*0.9f, h*0.85f), strokeWidth = 3f)
                // Head on the ground (left)
                drawCircle(color = color, radius = 13f, center = Offset(w*0.28f, h*0.82f))
                // Chest rising slightly
                drawLine(color = color, start = Offset(w*0.28f, h*0.82f), end = Offset(w*0.48f, h*0.75f), strokeWidth = strokeW)
                // Shoulders-back arching down to hips
                drawLine(color = color, start = Offset(w*0.48f, h*0.75f), end = Offset(w*0.68f, h*0.72f), strokeWidth = strokeW)
                // Thighs to folded legs on the floor
                drawLine(color = color, start = Offset(w*0.68f, h*0.72f), end = Offset(w*0.8f, h*0.84f), strokeWidth = strokeW)
                // Arm representation (Male elevated vs Female close)
                if (gender == VMGender.MALE) {
                    drawLine(color = color, start = Offset(w*0.42f, h*0.77f), end = Offset(w*0.35f, h*0.83f), strokeWidth = strokeW)
                } else {
                    drawLine(color = color, start = Offset(w*0.45f, h*0.77f), end = Offset(w*0.38f, h*0.85f), strokeWidth = strokeW)
                }
            }
            PostureType.JALSAH, PostureType.QADAH -> {
                // Sitting on folded legs
                drawLine(color = Color(0xFF1E3526), start = Offset(w*0.2f, h*0.85f), end = Offset(w*0.8f, h*0.85f), strokeWidth = 3f)
                // Head
                drawCircle(color = color, radius = 15f, center = Offset(w/2, h*0.38f))
                // Straight sitting posture spine
                drawLine(color = color, start = Offset(w/2, h*0.43f), end = Offset(w/2, h*0.72f), strokeWidth = strokeW)
                // Hands details on knees
                drawLine(color = color, start = Offset(w/2, h*0.52f), end = Offset(w/2 - 25f, h*0.68f), strokeWidth = strokeW)
                // Folded thigh on floor
                drawLine(color = color, start = Offset(w/2, h*0.72f), end = Offset(w/2 + 30f, h*0.83f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 30f, h*0.83f), end = Offset(w/2 - 25f, h*0.83f), strokeWidth = strokeW)
            }
            PostureType.SALAM -> {
                // Sitting with rotated head for Taslim (Salam)
                drawLine(color = Color(0xFF1E3526), start = Offset(w*0.2f, h*0.85f), end = Offset(w*0.8f, h*0.85f), strokeWidth = 3f)
                // Head shifted slightly to the side (representing rotation)
                drawCircle(color = color, radius = 15f, center = Offset(w/2 + 10f, h*0.38f))
                drawLine(color = color, start = Offset(w/2, h*0.43f), end = Offset(w/2, h*0.72f), strokeWidth = strokeW)
                // Shoulder lines
                drawLine(color = color, start = Offset(w/2 - 15f, h*0.45f), end = Offset(w/2 + 15f, h*0.45f), strokeWidth = strokeW)
                // Folded legs
                drawLine(color = color, start = Offset(w/2, h*0.72f), end = Offset(w/2 + 25f, h*0.83f), strokeWidth = strokeW)
                drawLine(color = color, start = Offset(w/2 + 25f, h*0.83f), end = Offset(w/2 - 25f, h*0.83f), strokeWidth = strokeW)
            }
        }
    }
}

// ==========================================
// COLUMN 3: PERSISTENT TASBIH CLICKER
// ==========================================
@Composable
fun TasbihTab(viewModel: NomozViewModel, isLatin: Boolean) {
    val count by viewModel.tasbihCount.collectAsStateWithLifecycle()
    val goal by viewModel.tasbihGoal.collectAsStateWithLifecycle()
    val history by viewModel.tasbihHistory.collectAsStateWithLifecycle()

    Row(modifier = Modifier.fillMaxSize()) {
        // Left part: Giant beaded button clicker (60% weight)
        Column(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isLatin) "TASBEH" else "ТАСБЕҲ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GoldAccent,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Giant clickable bead with focus and border
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .clickable { viewModel.incrementTasbih() }
                    .tvFocusBorder(RoundedCornerShape(110.dp), CardSurface)
                    .testTag("tasbih_press_circle"),
                contentAlignment = Alignment.Center
            ) {
                // Draw rotating procedural beads outline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2.0f - 18f
                    drawCircle(
                        color = Color(0xFF1E3526),
                        radius = radius,
                        style = Stroke(width = 8f)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = count.toString(),
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusHighlight,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "/ $goal",
                        fontSize = 16.sp,
                        color = TextOlive,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Goals Switchers
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(33, 99, 100).forEach { gl ->
                    val isGoalSel = goal == gl
                    Button(
                        onClick = { viewModel.setTasbihGoal(gl) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isGoalSel) EmeraldPrimary else Color(0xFF132319)
                        ),
                        modifier = Modifier
                            .width(80.dp)
                            .tvFocusBorder(RoundedCornerShape(8.dp))
                            .testTag("goal_button_$gl")
                    ) {
                        Text(text = gl.toString(), color = TextIvory, fontSize = 14.sp)
                    }
                }

                // Reset button
                Button(
                    onClick = { viewModel.resetTasbih() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF331418)),
                    modifier = Modifier
                        .width(100.dp)
                        .tvFocusBorder(RoundedCornerShape(8.dp))
                        .testTag("reset_tasbih_button")
                ) {
                    Text(text = if (isLatin) "Nollash" else "Ноллаш", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Right part: Saved sqlite logs list (40% weight)
        Card(
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFF1D3526))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLatin) "Xotira Loglari" else "Хотира Логлари",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    TextButton(
                        onClick = { viewModel.clearAllTasbih() },
                        modifier = Modifier.tvFocusBorder(RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = if (isLatin) "Tozalash" else "Тозалаш",
                            color = Color(0xFFFF5252),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isLatin) {
                                "Hozircha saqlangan loglar mavjud emas.\nTasbeh tugallanganda loglar SQL bazaga avtomatik yoziladi."
                            } else {
                                "Ҳозирча сақланган логлар мавжуд эмас.\nТасбеҳ тугалланганда логлар SQL базага автоматик ёзилади."
                            },
                            color = TextOlive,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0C1911))
                                    .padding(10.dp)
                                    .tvFocusBorder(RoundedCornerShape(10.dp)),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = log.title, color = TextIvory, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = SimpleDateFormat("HH:mm | dd.MM.yyyy", Locale.US).format(Date(log.timestamp)),
                                        fontSize = 10.sp,
                                        color = TextOlive
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${log.count} x",
                                        color = FocusHighlight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteTasbih(log.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFFF5252),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COLUMN 4: QURAN & DUA TEXT SHELF
// ==========================================
@Composable
fun QuranTab(isLatin: Boolean) {
    var isDuaTabActive by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toggle header
        Row(
            modifier = Modifier.padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { isDuaTabActive = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isDuaTabActive) EmeraldDeep else Color(0xFF132319)
                ),
                modifier = Modifier
                    .tvFocusBorder(RoundedCornerShape(8.dp))
                    .testTag("quran_verses_subtab")
            ) {
                Text(text = if (isLatin) "Kun Oyati" else "Кун Ояти", color = TextIvory)
            }

            Button(
                onClick = { isDuaTabActive = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDuaTabActive) EmeraldDeep else Color(0xFF132319)
                ),
                modifier = Modifier
                    .tvFocusBorder(RoundedCornerShape(8.dp))
                    .testTag("prayer_duas_subtab")
            ) {
                Text(text = if (isLatin) "Duolar Kitobi" else "Дуолар Китоби", color = TextIvory)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (!isDuaTabActive) {
                // Show grid of daily Quran Offline quotes
                val verses = if (isLatin) StaticPrayerData.offlineVersesLatin else StaticPrayerData.offlineVersesCyrillic
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(verses) { vr ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF1D3526)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = vr,
                                    fontSize = 15.sp,
                                    color = TextIvory,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                // Duas drawer
                val duList = StaticPrayerData.regularDuas
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(duList) { (titleL, titleC, rawData) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF1D3526)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusBorder(RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = if (isLatin) titleL else titleC,
                                    fontSize = 16.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF09120D))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = rawData,
                                        fontSize = 14.sp,
                                        color = TextIvory,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COLUMN 5: ISLAMIC THEOLOGICAL SCHOLAR (AI)
// ==========================================
@Composable
fun AIScholarTab(viewModel: NomozViewModel, isLatin: Boolean) {
    val responseText by viewModel.aiScholarResponse.collectAsStateWithLifecycle()
    val loading by viewModel.aiScholarLoading.collectAsStateWithLifecycle()

    val quickQuestions = if (isLatin) listOf(
        "Tahoratning farzlari nimalar?",
        "Namozni qanday amallar buzadi?",
        "Musofir namozi qoidalari qanday?",
        "Sajdayi sahv qachon qilinadi?"
    ) else listOf(
        "Таҳоратнинг фарзлари нималар?",
        "Намозни қандай амаллар бузади?",
        "Мусофир намози қоидалари қандай?",
        "Саждаи саҳв қачон қилинади?"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = if (isLatin) {
                "Nomoz AI Scholar - Muhim diniy savollaringizga rasmiy matnli javob oling"
            } else {
                "Номоз АИ Ссҳолар - Муҳим диний саволларингизга расмий матнли жавоб олинг"
            },
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Predefined quick select queries
        Text(
            text = if (isLatin) "Tezkor Savollar:" else "Тезкор Саволлар:",
            fontSize = 12.sp,
            color = TextOlive,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickQuestions.forEach { query ->
                Surface(
                    onClick = { viewModel.askGemini(query) },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF13281E),
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .tvFocusBorder(RoundedCornerShape(10.dp))
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = query,
                            fontSize = 12.sp,
                            color = TextIvory,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat View Display pane
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0B1410))
                .border(BorderStroke(1.dp, Color(0xFF1D3526)), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            if (loading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = FocusHighlight)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isLatin) {
                            "Nomoz AI o'ylamoqda, kuting..."
                        } else {
                            "Номоз АИ ўйламоқда, кутинг..."
                        },
                        color = TextOlive,
                        fontSize = 14.sp
                    )
                }
            } else if (responseText.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "",
                        tint = GoldAccent,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isLatin) {
                            "Yuqoridagi tezkor savollardan birini bosing yoki so'rang.\nTavsiyalar Hanafi mazhabi manba'lari asosida taqdim etiladi."
                        } else {
                            "Юқоридаги тезкор саволлардан бирини босинг ёки сўранг.\nТавсиялар Ҳанафи мазҳаби манбаълари асосида тақдим этилади."
                        },
                        color = TextOlive,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "",
                            tint = FocusHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isLatin) "AI Scholar Javobi:" else "АИ Ссҳолар Жавоби:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                    Text(
                        text = responseText,
                        fontSize = 15.sp,
                        color = TextIvory,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}
