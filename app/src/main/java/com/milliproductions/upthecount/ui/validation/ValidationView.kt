package com.milliproductions.upthecount.ui.validation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.milliproductions.upthecount.models.Category
import com.milliproductions.upthecount.models.CategoryType
import com.milliproductions.upthecount.models.Difficulty
import com.milliproductions.upthecount.models.PlayerIcon
import com.milliproductions.upthecount.ui.TagColor
import com.milliproductions.upthecount.ui.components.CategoryTypeBadge
import com.milliproductions.upthecount.ui.components.DifficultyBadge
import com.milliproductions.upthecount.ui.components.FlowLayout
import com.milliproductions.upthecount.ui.components.PlayfulBackground
import com.milliproductions.upthecount.ui.components.PrimaryButton
import com.milliproductions.upthecount.viewmodels.GameViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ValidationView(
    vm: GameViewModel,
    modifier: Modifier = Modifier
) {
    val currentRound by vm.currentRound.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()

    var searchText by remember { mutableStateOf("") }
    val confirmedAnswers = remember { mutableStateListOf<String>() }
    val confirmedSet = remember { mutableStateOf(setOf<String>()) }
    var showDuplicateWarning by remember { mutableStateOf(false) }

    var openCount by remember { mutableIntStateOf(0) }
    var showSeedList by remember { mutableStateOf(false) }
    var showRemainingList by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val colors = listOf(
        TagColor.pastelBlue, TagColor.pastelGreen, TagColor.pastelOrange,
        TagColor.pastelPink, TagColor.pastelYellow
    )

    val category = currentRound?.category ?: Category(
        name = "Unknown",
        type = CategoryType.open,
        difficulty = Difficulty.EASY,
        tags = emptyList(),
        answers = emptyList()
    )

    val bid = currentRound?.targetNumber ?: 0
    val activePlayerIndex = currentRound?.activePlayerIndex ?: 0
    val activePlayer = players.getOrNull(activePlayerIndex)
    val playerColor = colors[activePlayerIndex % colors.size]

    val currentCount = if (category.isSealed) confirmedAnswers.size else openCount
    val progressFraction = if (bid > 0) min(currentCount.toFloat() / bid.toFloat(), 1.0f) else 0f
    val isSweep = category.isSealed && category.totalCount != null && currentCount >= (category.totalCount ?: 0)

    val sortedAnswers = remember(category) { category.sortedAnswers }

    val remainingAnswers = remember(confirmedSet.value, sortedAnswers) {
        sortedAnswers.filter { !confirmedSet.value.contains(it) }
    }

    val suggestions = remember(searchText, sortedAnswers) {
        if (!category.isSealed || searchText.isEmpty()) emptyList()
        else {
            val query = searchText.trim()

            sortedAnswers
                .map { answer ->
                    val lower = answer.lowercase()
                    val q = query.lowercase()

                    val score = when {
                        lower.startsWith(q) -> 3      // highest relevance
                        lower.contains(" $q") -> 2     // word boundary match
                        lower.contains(q) -> 1         // fallback match
                        else -> 0
                    }

                    answer to score
                }
                .filter { it.second > 0 }
                .sortedWith(
                    compareByDescending<Pair<String, Int>> { it.second }
                        .thenBy { it.first } // tie-breaker (optional)
                )
                .map { it.first }
                .take(15)
        }
    }

    val confirmAnswer: (String) -> Unit = { answer ->
        if (confirmedSet.value.contains(answer)) {
            coroutineScope.launch {
                showDuplicateWarning = true
                delay(1500)
                showDuplicateWarning = false
            }
        } else {
            confirmedAnswers.add(answer)
            confirmedSet.value = confirmedSet.value + answer
            searchText = ""
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(Unit) {
        if (category.isSealed) {
            delay(400)
            focusRequester.requestFocus()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        PlayfulBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CategoryCardComponent(category = category)

            // Active Player Badge
            activePlayer?.let { player ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(32.dp).clip(CircleShape).background(playerColor)) {
                        Icon(imageVector = PlayerIcon.getIconForName(player.iconName), contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Text(text = "${player.name} is naming", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                }
            }

            ProgressSectionComponent(currentCount, bid, category.totalCount, isSweep, playerColor, progressFraction)

            if (category.isSealed) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Search Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(2.dp, playerColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Default.Search, null, tint = Color.Gray)
                        Spacer(modifier = Modifier.width(10.dp))
                        TextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            placeholder = { Text("Type an answer…") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                // On Done, only confirm if not already added
                                suggestions.firstOrNull { !confirmedSet.value.contains(it) }?.let { confirmAnswer(it) }
                            }),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                            modifier = Modifier.weight(1f).focusRequester(focusRequester)
                        )
                    }

                    // Suggestions Box (Scrollable)
                    if (suggestions.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .shadow(8.dp, RoundedCornerShape(18.dp))
                                .background(Color.White, RoundedCornerShape(18.dp))
                                .verticalScroll(rememberScrollState())
                        ) {
                            suggestions.forEachIndexed { index, answer ->
                                val isAlreadyAdded = confirmedSet.value.contains(answer)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { confirmAnswer(answer) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Text(
                                        text = highlightMatch(answer, searchText, if (isAlreadyAdded) Color.Gray else playerColor),
                                        fontSize = 15.sp,
                                        color = if (isAlreadyAdded) Color.Gray.copy(alpha = 0.6f) else Color.Unspecified,
                                        modifier = Modifier.weight(1f)
                                    )
                                    // 🎯 ADDED: Tick for already selected items
                                    if (isAlreadyAdded) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.Gray.copy(alpha = 0.6f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (index < suggestions.size - 1) HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
                            }
                        }
                    }

                    // Quick-Select Remaining Answers
                    if (remainingAnswers.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { showRemainingList = !showRemainingList }.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Visibility, null, tint = playerColor.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("See remaining (${remainingAnswers.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(imageVector = if (showRemainingList) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                            if (showRemainingList) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.3f))
                                FlowRow(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    remainingAnswers.forEach { ans ->
                                        Text(
                                            text = ans,
                                            fontSize = 11.sp,
                                            color = playerColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.White.copy(alpha = 0.8f))
                                                .clickable { confirmAnswer(ans) }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Confirmed Answers Flow
                    if (confirmedAnswers.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.85f)).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Confirmed ✓", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            FlowLayout(confirmedAnswers, spacing = 8.dp) { ans ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clip(CircleShape).background(playerColor.copy(alpha = 0.15f)).padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Check, null, tint = playerColor, modifier = Modifier.size(10.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(ans, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = playerColor)
                                }
                            }
                        }
                    }
                }
            } else {
                // --- OPEN COMPONENT ---
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                        Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(playerColor.copy(alpha = 0.12f)).border(3.dp, playerColor.copy(alpha = 0.25f), CircleShape))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(text = "$openCount", fontSize = 72.sp, fontWeight = FontWeight.Bold)
                            Text(text = "named", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ActionButton(label = "Wrong", icon = Icons.Default.Close, color = TagColor.pastelPink, onClick = { /* No action */ }, modifier = Modifier.weight(1f))
                        ActionButton(label = "Correct!", icon = Icons.Default.Check, color = TagColor.pastelGreen, onClick = { openCount += 1 }, modifier = Modifier.weight(1f))
                    }

                    if (openCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { openCount -= 1 }) {
                            Icon(imageVector = Icons.Default.Undo, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Undo last correct", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        }
                    }

                    if (category.answers.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.85f))) {
                            Row(modifier = Modifier.fillMaxWidth().clickable { showSeedList = !showSeedList }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Article, null, tint = playerColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reference list", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(if (showSeedList) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                            if (showSeedList) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                FlowRow(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    category.sortedAnswers.forEach { seedAnswer ->
                                        Text(text = seedAnswer, fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.fillMaxWidth(0.48f).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PrimaryButton(title = "End Round", onClick = { vm.finishRoundWithCount(currentCount) }, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
        }

        // Duplicate Toast
        AnimatedVisibility(visible = showDuplicateWarning, enter = slideInVertically(initialOffsetY = { it }) + fadeIn(), exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(), modifier = Modifier.padding(bottom = 28.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(CircleShape).background(TagColor.pastelOrange).shadow(8.dp, CircleShape).padding(horizontal = 24.dp, vertical = 14.dp)) {
                Icon(Icons.Default.Warning, null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Already named!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

// Sub-components stay exactly as provided in the last response
@Composable
private fun CategoryCardComponent(category: Category) {
    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(TagColor.pastelBlue.copy(alpha = 0.85f)).padding(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyBadge(difficulty = category.difficulty)
                CategoryTypeBadge(type = category.type)
                category.totalCount?.let { total ->
                    Text(text = "$total answers", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.8f)).padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            Text(text = category.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = Color.White)
        }
    }
}

@Composable
private fun ProgressSectionComponent(currentCount: Int, bid: Int, totalCount: Int?, isSweep: Boolean, playerColor: Color, progressFraction: Float) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.85f)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.CheckCircle, null, tint = if (isSweep) TagColor.pastelYellow else playerColor, modifier = Modifier.size(16.dp))
                Text(text = "$currentCount named", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isSweep) Color(0xFFC5A300) else playerColor)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "bid $bid", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
        Box(modifier = Modifier.fillMaxWidth().height(14.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.5f))) {
            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(progressFraction).clip(CircleShape).background(if (isSweep) TagColor.pastelYellow else playerColor))
        }
    }
}

@Composable
private fun ActionButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = color), shape = RoundedCornerShape(28.dp), modifier = modifier.fillMaxWidth().height(130.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.White.copy(alpha = 0.25f)))
                Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

private fun highlightMatch(text: String, query: String, highlightColor: Color): AnnotatedString {
    return buildAnnotatedString {
        val index = text.indexOf(query, ignoreCase = true)
        if (index == -1) append(text)
        else {
            append(text.substring(0, index))
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = highlightColor)) { append(text.substring(index, index + query.length)) }
            append(text.substring(index + query.length))
        }
    }
}