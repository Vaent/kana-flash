package uk.vaent.kanaflash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import uk.vaent.kanaflash.config.FlashCardOptions
import uk.vaent.kanaflash.kana.Hiragana
import uk.vaent.kanaflash.kana.Kana
import uk.vaent.kanaflash.kana.Katakana
import uk.vaent.kanaflash.kana.Seion

class KanaWithVisibility (
    val kanaString: String,
    val fontFamily: FontFamily
) {
    val visibilityState = MutableTransitionState(false).apply { targetState = true }
}

@Composable
fun FlashCardsScreen(
    options: MutableState<FlashCardOptions>,
    showOptions: () -> Unit,
    showHomeScreen: () -> Unit
) {
    val (hiragana, katakana, printed, calligraphic, includeDakuon, includeHandakuon, includeObsolete) = options.value

    val selectedKanaName = getSelectedKanaName(hiragana, katakana)
    val candidateKana = getCandidateKana(hiragana, katakana, includeObsolete, includeDakuon, includeHandakuon)
    val fontFamily = getFontFamilyPicker(printed, calligraphic)

    val currentKanaString = rememberSaveable { mutableStateListOf(
        KanaWithVisibility(candidateKana.random().value, fontFamily())
    ) }

    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LazyRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            items(currentKanaString) { kana ->
                AnimatedVisibility(
                    kana.visibilityState,
                    enter = slideInHorizontally(initialOffsetX = { it })
                            + expandHorizontally(clip = false, expandFrom = Alignment.Start),
                    exit = slideOutHorizontally(targetOffsetX = { -it })
                            + shrinkHorizontally(clip = false, shrinkTowards = Alignment.End)
                ) {
                    Box(
                        Modifier
                            .size(240.dp)
                            .border(
                                Dp.Hairline,
                                MaterialTheme.colorScheme.onSurface,
                                RoundedCornerShape(10.dp)
                            ),
                        Alignment.Center
                    ) {
                        Text(
                            kana.kanaString,
                            Modifier.offset(y = (-20).dp),
                            fontSize = 40.em,
                            fontFamily = kana.fontFamily
                        )
                    }
                }
            }
        }
        NextKanaButton(selectedKanaName) { getNextKana(candidateKana, currentKanaString, fontFamily) }
        Row(Modifier.padding(20.dp)) {
            Button(onClick = { showOptions() }) {
                Text("Back to options")
            }
        }
        Row(Modifier.padding(20.dp)) {
            Button(onClick = { showHomeScreen() }) {
                Text("Back to home screen")
            }
        }
    }
}

@Composable
private fun NextKanaButton(
    selectedKanaName: String?,
    nextKanaPicker: () -> Unit
) {
    Row(Modifier.padding(20.dp)) {
        Button(onClick = nextKanaPicker) {
            Text("Show another $selectedKanaName")
        }
    }
}

private fun getSelectedKanaName(hiragana: Boolean, katakana: Boolean): String? =
    if (hiragana && !katakana) Hiragana.javaClass.simpleName
    else if (katakana && !hiragana) Katakana.javaClass.simpleName
    else "${Hiragana.javaClass.simpleName}/${Katakana.javaClass.simpleName}"

private fun getCandidateKana(
    hiragana: Boolean,
    katakana: Boolean,
    includeObsolete: Boolean,
    includeDakuon: Boolean,
    includeHandakuon: Boolean
): List<Kana> {
    val candidateKana = mutableListOf<Kana>()
    fun addKanaFor(seion: Seion) {
        candidateKana.addAll(seion.getAllKana(includeObsolete))
        if (includeDakuon) candidateKana.addAll(seion.getDakuon())
        if (includeHandakuon) candidateKana.addAll(seion.getHandakuon())
    }
    if (hiragana) addKanaFor(Hiragana)
    if (katakana) addKanaFor(Katakana)
    return candidateKana
}

private fun getFontFamilyPicker(printed: Boolean, calligraphic: Boolean): () -> FontFamily =
    if (printed && !calligraphic) ({ FontFamily.SansSerif })
    else if (calligraphic && !printed) ({ FontFamily.Serif })
    else ({ arrayOf(FontFamily.Serif, FontFamily.SansSerif).random() })

private fun getNextKana(
    candidateKana: List<Kana>,
    currentKanaString: SnapshotStateList<KanaWithVisibility>,
    fontFamily: () -> FontFamily
) {
    var nextKana = candidateKana.random()
    while (nextKana.value == currentKanaString.last().kanaString) nextKana = candidateKana.random()
    currentKanaString.last().visibilityState.targetState = false
    currentKanaString.add(KanaWithVisibility(nextKana.value, fontFamily()))
}
