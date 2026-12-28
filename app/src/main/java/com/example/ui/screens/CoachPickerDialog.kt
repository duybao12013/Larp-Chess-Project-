package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.chess.CoachPack

@Composable
fun CoachPickerDialog(selectedId: String, isVi: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CoachPickerContent(selectedId, isVi, onSelect, onDismiss)
    }
}

@Composable
fun CoachPickerContent(selectedId: String, isVi: Boolean, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    var command by remember { mutableStateOf("") }
    var unknown by remember { mutableStateOf(false) }
    fun pick(id: String) {
        onSelect(id)
        onDismiss()
    }
    fun runCommand() {
        val found = CoachPack.fromCommand(command)
        if (found != null) pick(found.id) else unknown = true
    }
    Surface(Modifier.fillMaxSize(), color = LadderColors.Background, contentColor = Color.White) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(100.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.coach_botcoach),
                            contentDescription = "Bot Coach",
                            modifier = Modifier.width(90.dp).height(100.dp)
                        )
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("Bot Coach  •  Beta", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                if (isVi) "Chọn HLV đồng hành trong Ladder" else "Pick a coach for your Ladder games",
                                fontSize = 12.sp,
                                color = LadderColors.Muted
                            )
                            Text("${CoachPack.coaches.size} coaches", fontSize = 12.sp, color = LadderColors.Accent, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
                    }
                    OutlinedTextField(
                        value = command,
                        onValueChange = { command = it; unknown = false },
                        placeholder = { Text("/coach <name>", color = LadderColors.Muted) },
                        singleLine = true,
                        isError = unknown,
                        supportingText = if (unknown) {
                            { Text(if (isVi) "Không có coach này" else "No coach with that name") }
                        } else null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { runCommand() }),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = LadderColors.Accent,
                            unfocusedBorderColor = LadderColors.Border
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("coach_command")
                    )
                }
            }
            items(CoachPack.coaches, key = { it.id }) { coach ->
                val selected = coach.id == selectedId
                Surface(
                    onClick = { pick(coach.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = LadderColors.Card,
                    contentColor = Color.White,
                    border = BorderStroke(if (selected) 3.dp else 1.dp, if (selected) Color(0xFFFFC53D) else LadderColors.Border),
                    modifier = Modifier.testTag("coach_${coach.id}")
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Image(
                            painterResource(coach.baseAvatarRes),
                            contentDescription = coach.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                        Text(
                            coach.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().background(Color(0xCC180833)).padding(vertical = 3.dp)
                        )
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (isVi) "Nhân vật HLV trong game, không liên kết hay được các kỳ thủ ngoài đời xác nhận."
                    else "In-game coach characters, not affiliated with or endorsed by any real player.",
                    fontSize = 11.sp,
                    color = LadderColors.Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
