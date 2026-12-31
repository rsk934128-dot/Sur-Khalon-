package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.SUPPORTED_GEMINI_VOICES
import com.example.data.local.VoiceProfileEntity
import com.example.ui.AppLanguage
import com.example.ui.tr
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVoiceSheet(
    profile: VoiceProfileEntity,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (
        newName: String,
        newBaseVoice: String,
        newWarmth: Float,
        newPitchOffset: Int,
        newStyleEn: String,
        newTagsCsv: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(profile.id) { mutableStateOf(profile.name) }
    var baseVoice by remember(profile.id) { mutableStateOf(profile.baseVoiceName) }
    var warmth by remember(profile.id) { mutableFloatStateOf(profile.warmthLevel) }
    var pitchOffset by remember(profile.id) { mutableIntStateOf(profile.pitchOffsetSemitones) }
    var styleEn by remember(profile.id) { mutableStateOf(profile.styleInstructionEn) }
    var tagsCsv by remember(profile.id) { mutableStateOf(profile.tagsCsv) }
    val presetTags = listOf("পডকাস্ট", "সংবাদ", "গল্প", "বিজ্ঞাপন", "ভিডিও", "ক্লাস")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr(lang, "কণ্ঠ টিউনিং ও এডিট", "Edit Voice Tuning"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr(lang, "বন্ধ করুন", "Close"))
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr(lang, "কণ্ঠের নাম", "Voice Name")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_voice_name"),
            )

            Text(
                text = tr(lang, "বেস স্টুডিও ভয়েস", "Base Studio Voice"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SUPPORTED_GEMINI_VOICES.forEach { v ->
                    FilterChip(
                        selected = baseVoice == v,
                        onClick = { baseVoice = v },
                        label = { Text(v) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = tr(lang, "কণ্ঠের উষ্ণতা (Warmth)", "Warmth & Resonance"),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "${(warmth * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = warmth,
                onValueChange = { warmth = it },
                valueRange = 0f..1f,
                modifier = Modifier.testTag("edit_voice_warmth"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = tr(lang, "পিচ পরিবর্তন (Pitch Shift)", "Pitch Register Offset"),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = if (pitchOffset > 0) "+$pitchOffset" else "$pitchOffset",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Slider(
                value = pitchOffset.toFloat(),
                onValueChange = { pitchOffset = it.roundToInt() },
                valueRange = -4f..4f,
                steps = 7,
                modifier = Modifier.testTag("edit_voice_pitch"),
            )

            OutlinedTextField(
                value = styleEn,
                onValueChange = { styleEn = it },
                label = { Text(tr(lang, "ভয়েস স্টাইল নোট (English)", "Style Direction Notes")) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_voice_style"),
            )

            Text(
                text = tr(lang, "ট্যাগ (খোঁজার জন্য)", "Voice Tags"),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            val currentTags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presetTags.forEach { tag ->
                    val selected = tag in currentTags
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val updated = if (selected) currentTags - tag else currentTags + tag
                            tagsCsv = updated.joinToString(",")
                        },
                        label = { Text(tag) },
                    )
                }
            }
            OutlinedTextField(
                value = tagsCsv,
                onValueChange = { tagsCsv = it },
                label = { Text(tr(lang, "কাস্টম ট্যাগ (কমা দিয়ে লিখুন)", "Custom tags (comma-separated)")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_voice_tags"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { onSave(name, baseVoice, warmth, pitchOffset, styleEn, tagsCsv) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_edited_voice_button"),
            ) {
                Text(
                    text = tr(lang, "পরিবর্তন সংরক্ষণ করুন", "Save Changes"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
