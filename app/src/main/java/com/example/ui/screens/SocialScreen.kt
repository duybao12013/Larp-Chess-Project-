package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.EloRanks
import com.example.data.AvatarCodec
import com.example.data.FriendRequest
import com.example.data.Friendship
import com.example.data.PublicProfile
import com.example.ui.LarpStrings
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.BlunderRed
import com.example.ui.theme.ChampGold
import com.example.ui.theme.NeonGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SocialScreen(
    strings: LarpStrings,
    isSignedIn: Boolean,
    currentUid: String,
    leaderboard: List<PublicProfile>,
    friendships: List<Friendship> = emptyList(),
    friendRequests: List<FriendRequest> = emptyList(),
    onSendFriendRequest: (PublicProfile) -> Unit = {},
    onAcceptFriendRequest: (FriendRequest) -> Unit = {},
    onDeclineOrCancelRequest: (FriendRequest) -> Unit = {},
    onRemoveFriend: (Friendship) -> Unit = {},
    onChallengeOnline: () -> Unit = {},
    loadProfile: suspend (String) -> PublicProfile? = { null },
    onSaveProfileCard: suspend (caption: String, avatarB64: String) -> Boolean = { _, _ -> false },
    initialTab: Int = 0,
    onRequireSignIn: () -> Unit
) {
    val isVi = strings.isVi
    val accent = MaterialTheme.colorScheme.primary
    var tab by remember { mutableIntStateOf(initialTab) } // 0=Friends, 1=Requests, 2=Ranking
    var query by remember { mutableStateOf("") }
    var viewing by remember { mutableStateOf<PublicProfile?>(null) }
    var editing by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }
    var me by remember { mutableStateOf<PublicProfile?>(null) }
    var secondsSinceUpdate by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentUid, reload) { if (currentUid.isNotBlank()) me = loadProfile(currentUid) }
    LaunchedEffect(leaderboard) {
        secondsSinceUpdate = 0
        while (true) {
            delay(1000)
            secondsSinceUpdate++
        }
    }

    val byUid = remember(leaderboard) { leaderboard.associateBy { it.userId } }
    val friendUids = friendships.map { it.friendUidFor(currentUid) }.toSet()
    val incoming = friendRequests.filter { it.toUid == currentUid && it.status == "PENDING" }
    val outgoing = friendRequests.filter { it.fromUid == currentUid && it.status == "PENDING" }
    val q = query.trim().lowercase().removePrefix("@")
    val matches = if (q.isEmpty()) leaderboard else leaderboard.filter { it.usernameLower.contains(q) }

    val addButton: @Composable (PublicProfile) -> Unit = { p ->
        val request = incoming.firstOrNull { it.fromUid == p.userId }
        when {
            p.userId == currentUid || p.userId in friendUids -> {}
            request != null -> IconButton(onClick = { onAcceptFriendRequest(request) }) {
                Icon(Icons.Rounded.Check, contentDescription = "Accept", tint = NeonGreen)
            }
            outgoing.any { it.toUid == p.userId } -> Text(if (isVi) "Đã gửi" else "Sent", fontSize = 11.sp, color = accent)
            else -> IconButton(onClick = { onSendFriendRequest(p) }, modifier = Modifier.testTag("add_friend_${p.usernameLower}")) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Add friend", tint = accent)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("social_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text(strings.navSocial, style = MaterialTheme.typography.headlineLarge) }

        if (!isSignedIn) {
            item {
                Card {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.signInRequired)
                        Button(onClick = onRequireSignIn) { Text(strings.signInWithGoogle, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            return@LazyColumn
        }

        me?.let { mine ->
            item {
                PlayerRow(mine, border = accent, subtitle = mine.caption.ifBlank { if (isVi) "Chạm ✎ để thêm caption" else "Tap ✎ to add a caption" }, onClick = { viewing = mine }) {
                    IconButton(onClick = { editing = true }, modifier = Modifier.testTag("edit_profile_button")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = accent)
                    }
                }
            }
        }

        item {
            val titles = listOf(
                if (isVi) "Bạn bè (${friendships.size})" else "Friends (${friendships.size})",
                (if (isVi) "Lời mời" else "Requests") + if (incoming.isNotEmpty()) " (${incoming.size})" else "",
                if (isVi) "Xếp hạng" else "Ranking"
            )
            TabRow(selectedTabIndex = tab, containerColor = Color.Transparent) {
                titles.forEachIndexed { index, title ->
                    Tab(
                        selected = tab == index,
                        onClick = { tab = index },
                        text = { Text(title, maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("social_tab_$index")
                    )
                }
            }
        }

        if (tab != 1) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text(strings.searchPlayersHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("social_search_input")
                )
            }
        }

        when (tab) {
            0 -> {
                if (q.isNotEmpty()) {
                    val found = matches.filter { it.userId != currentUid && it.userId !in friendUids }
                    if (found.isNotEmpty()) item { Text(if (isVi) "Người chơi khác" else "Other players", fontWeight = FontWeight.Bold) }
                    items(found, key = { "s_${it.userId}" }) { p ->
                        PlayerRow(p, onClick = { viewing = p }) { addButton(p) }
                    }
                }
                if (friendships.isEmpty()) {
                    item { Empty(if (isVi) "Chưa có bạn bè. Tìm @username ở trên để kết bạn." else "No friends yet. Search an @username above.") }
                }
                items(friendships, key = { it.docId }) { friendship ->
                    val uid = friendship.friendUidFor(currentUid)
                    val p = byUid[uid] ?: PublicProfile(userId = uid, username = friendship.friendUsernameFor(currentUid))
                    if (q.isEmpty() || p.username.lowercase().contains(q)) {
                        PlayerRow(p, onClick = { viewing = p }) {
                            IconButton(onClick = onChallengeOnline) {
                                Icon(Icons.Rounded.SportsEsports, contentDescription = if (isVi) "Đấu" else "Play", tint = accent)
                            }
                            IconButton(onClick = { onRemoveFriend(friendship) }) {
                                Icon(Icons.Rounded.PersonRemove, contentDescription = if (isVi) "Hủy kết bạn" else "Remove friend", tint = BlunderRed)
                            }
                        }
                    }
                }
            }

            1 -> {
                if (incoming.isEmpty() && outgoing.isEmpty()) {
                    item { Empty(if (isVi) "Không có lời mời nào." else "No friend requests.") }
                }
                items(incoming, key = { "in_${it.docId}" }) { request ->
                    Card {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ProfileAvatar(request.fromUsername, byUid[request.fromUid]?.avatarB64.orEmpty())
                            Spacer(Modifier.width(10.dp))
                            Text("@${request.fromUsername}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onAcceptFriendRequest(request) }) {
                                Icon(Icons.Rounded.Check, contentDescription = "Accept", tint = NeonGreen)
                            }
                            IconButton(onClick = { onDeclineOrCancelRequest(request) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Decline", tint = BlunderRed)
                            }
                        }
                    }
                }
                items(outgoing, key = { "out_${it.docId}" }) { request ->
                    Card {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "@${request.toUsername} • " + if (isVi) "đang chờ" else "pending",
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = { onDeclineOrCancelRequest(request) }) { Text(if (isVi) "Hủy" else "Cancel") }
                        }
                    }
                }
            }

            else -> {
                item {
                    Text(
                        if (isVi) "Cập nhật mỗi 1 phút • ${secondsSinceUpdate}s trước" else "Refreshes every minute • ${secondsSinceUpdate}s ago",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (matches.isEmpty()) item { Empty(if (isVi) "Chưa có người chơi." else "No players yet.") }
                itemsIndexed(matches, key = { _, p -> p.userId }) { _, p ->
                    val place = leaderboard.indexOf(p) + 1
                    val medal = when (place) {
                        1 -> ChampGold
                        2 -> Color(0xFFC0C7D1)
                        3 -> Color(0xFFCD7F32)
                        else -> null
                    }
                    PlayerRow(p, place = place, border = medal, onClick = { viewing = p }) {
                        Image(
                            painterResource(EloRanks.forElo(p.rapidRating.toInt()).iconRes),
                            contentDescription = EloRanks.forElo(p.rapidRating.toInt()).label,
                            modifier = Modifier.size(40.dp)
                        )
                        addButton(p)
                    }
                }
            }
        }
    }

    viewing?.let { PlayerProfileCard(it, isVi) { viewing = null } }
    if (editing) {
        me?.let { mine ->
            EditProfileDialog(mine, isVi, onSaveProfileCard, onSaved = { reload++; editing = false }) { editing = false }
        }
    }
}

@Composable
private fun Card(border: Color? = null, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val stroke = BorderStroke(if (border != null) 1.5.dp else 1.dp, border ?: MaterialTheme.colorScheme.outline)
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = MaterialTheme.colorScheme.surface, border = stroke, modifier = Modifier.fillMaxWidth(), content = content)
    } else {
        Surface(shape = shape, color = MaterialTheme.colorScheme.surface, border = stroke, modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun Empty(text: String) {
    Card { Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(18.dp)) }
}

@Composable
private fun PlayerRow(
    p: PublicProfile,
    place: Int? = null,
    border: Color? = null,
    subtitle: String? = null,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Card(border, onClick) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (place != null) {
                Text("#$place", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = border ?: MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(34.dp))
            }
            ProfileAvatar(p.username, p.avatarB64)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    EloRanks.tag(p.username, p.rapidRating.toInt()) + if (p.proBadge) " ★" else "",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle ?: p.caption.ifBlank { "W ${p.wins} • L ${p.losses} • D ${p.draws}" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            trailing()
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: PublicProfile,
    isVi: Boolean,
    onSave: suspend (String, String) -> Boolean,
    onSaved: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var caption by remember { mutableStateOf(profile.caption) }
    var avatar by remember { mutableStateOf(profile.avatarB64) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            val encoded = withContext(Dispatchers.IO) { AvatarCodec.encode(context, uri) }
            if (encoded != null) avatar = encoded
            else error = if (isVi) "Không đọc được ảnh này" else "Could not read that image"
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isVi) "Sửa hồ sơ" else "Edit profile") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ProfileAvatar(profile.username, avatar, size = 96.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { picker.launch("image/*") }) { Text(if (isVi) "Chọn ảnh" else "Choose photo") }
                    if (avatar.isNotBlank()) TextButton(onClick = { avatar = "" }) { Text(if (isVi) "Xóa" else "Remove") }
                }
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it.take(80) },
                    label = { Text("Caption (${caption.length}/80)") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = BlunderRed, fontSize = 12.sp) }
                Spacer(Modifier.height(2.dp))
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    saving = true
                    scope.launch {
                        if (onSave(caption, avatar)) onSaved()
                        else error = if (isVi) "Lưu thất bại. Server chưa cho phép (cần cập nhật Firestore rules)." else "Save failed. The server did not allow it (Firestore rules need updating)."
                        saving = false
                    }
                }
            ) { Text(if (isVi) "Lưu" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (isVi) "Hủy" else "Cancel") } }
    )
}
