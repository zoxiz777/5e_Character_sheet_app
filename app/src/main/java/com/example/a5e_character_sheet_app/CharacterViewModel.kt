package com.example.a5e_character_sheet_app

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.toObjects
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.ceil


class CharacterViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth
    var isReady by mutableStateOf(false)
        private set
    var state by mutableStateOf(CharacterSheetState())
        private set
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true // ładny format
    }
    init {
        signInAnonymously()
    }

    private fun signInAnonymously() {
        auth.signInAnonymously()
            .addOnSuccessListener { result ->
                Log.d("AUTH", "Zalogowano pomyślnie!")
                fetchAllData()
            }
            .addOnFailureListener { exception ->
                Log.e("AUTH", "Błąd logowania: ${exception.message}", exception)
            }
    }

    private fun fetchAllData() {
        viewModelScope.launch {
            try {
                val attrs = db.collection("ability-scores").orderBy("full_name").get().await().toObjects<AttributeFromDb>()
                val skills = db.collection("skills").orderBy("name").get().await().toObjects<SkillFromDb>()
                val classes = db.collection("classes").orderBy("name").get().await().toObjects<ClassFromDb>()
                val subclasses = db.collection("subclasses").orderBy("name").get().await().toObjects<SubclassFromDb>()
                val spells = db.collection("spells").orderBy("level").get().await().toObjects<SpellFromDb>()
                val alignments = db.collection("alignments").orderBy("name").get().await().toObjects<AlignmentFromDb>()
                val races = db.collection("races").orderBy("name").get().await().toObjects<RaceFromDb>()
                val subraces = db.collection("subraces").orderBy("name").get().await().toObjects<SubraceFromDb>()
                val backgrounds = db.collection("backgrounds").orderBy("name").get().await().toObjects<BackgroundFromDb>()
                val currentScores = state.attributeScores.toMutableMap()
                if (currentScores.isEmpty()) {
                    attrs.forEach { currentScores[it.id] = 10 }
                }

                state = state.copy(
                    allAttributes = attrs,
                    allSkills = skills,
                    allClasses = classes,
                    allSubclasses = subclasses,
                    attributeScores = currentScores,
                    allSpellsDb = spells,
                    allAlignments = alignments,
                    allRaces = races,
                    allSubraces = subraces,
                    allBackgrounds = backgrounds
                )
                isReady = true
            } catch (e: Exception) {
                Log.e("FIRESTORE", "Błąd pobierania danych: ${e.message}", e)
            }
        }
    }
    // helper do folderu
    fun  getDirectory(context: Context): File {
        val dir = File(context.filesDir, "saved_characters")
        if (!dir.exists()){
            dir.mkdirs()
        }
        return dir
    }
    //zapis
    fun saveCharacter(context: Context, filename: String){
        try {
            val finalName = if (filename.endsWith(".json")) filename else "$filename.json"
            val file = File(getDirectory(context), finalName)
            //Serializacja
            val jsonString = json.encodeToString(state)
            file.writeText(jsonString)
            Log.d("SAVE", "Zapisano w: ${file.absolutePath}")
        }
        catch (e: Exception){
            e.printStackTrace()
        }
    }
    // lista plików
    fun getSavedFiles(context: Context): List<String>{
        val dir = getDirectory(context)
        Log.d("DEBUG_FILES", "Szukam plików w folderze: ${dir.absolutePath}")
        Log.d("DEBUG_FILES", "Znaleziono łącznie plików: ${dir.listFiles()?.size}")
        Log.d("DEBUG_FILES", "Po przefiltrowaniu zwracam: ${dir.listFiles()
            ?.filter{ it.extension == "json"}
            ?.map { it.name.removeSuffix(".json") }
            ?: emptyList()}")
        return dir.listFiles()
            ?.filter{ it.extension == "json"}
            ?.map { it.name.removeSuffix(".json") }
            ?: emptyList()
    }
    //wczytaj postać
    fun loadCharacter(context: Context, filename: String){
        try {
            val finalName = if (filename.endsWith(".json")) filename else "$filename.json"
            val file = File(getDirectory(context), finalName)
            if (file.exists()){
                val jsonString = file.readText()
                val loadedState = json.decodeFromString<CharacterSheetState>(jsonString)
                // łączenie plików
                state = loadedState.copy(
                    allAttributes = state.allAttributes,
                    allSkills = state.allSkills,
                    allClasses = state.allClasses,
                    allSubclasses = state.allSubclasses,
                    allSpellsDb = state.allSpellsDb
                )
                Log.d("LOAD", "Wczytano: $finalName")
            }
        } catch (e: Exception){
            e.printStackTrace()
        }
    }
    // metoda do aktualizacji stanu z UI
    fun updateState(newState: CharacterSheetState) {
        state = newState
    }

    fun updateScore(attrId: String, value: Int) {
        val newMap = state.attributeScores.toMutableMap()
        newMap[attrId] = value
        state = state.copy(attributeScores = newMap)
    }

    fun toggleProficiency(skillId: String) {
        val newProfs = state.proficiencies.toMutableSet()
        val newExperts = state.expertises.toMutableSet()
        if (newProfs.contains(skillId)) {newProfs.remove(skillId)
            newExperts.remove(skillId)
        } else newProfs.add(skillId)
        state = state.copy(proficiencies = newProfs, expertises = newExperts)
    }

    fun toggleExpertise(skillId: String) {
        val newSet = state.expertises.toMutableSet()
        if (newSet.contains(skillId)) newSet.remove(skillId) else newSet.add(skillId)
        state = state.copy(expertises = newSet)
    }
    fun toggleKnownSpell(spellId: String){
        val newSet = state.knownSpellsIds.toMutableSet()
        if (newSet.contains(spellId)) newSet.remove(spellId) else newSet.add(spellId)
        state = state.copy(knownSpellsIds = newSet)
    }
    fun useSlot(level: Int){
        val current = state.spellSlotsUsed[level] ?: 0
        val max = state.spellSlotsUsed[level] ?: 0
        if (current < max){
            val newMap = state.spellSlotsUsed.toMutableMap()
            newMap[level] = current + 1
            state = state.copy(spellSlotsUsed = newMap)
        }
    }
    fun restoreSlots(level: Int){
        val newMap = state.spellSlotsUsed.toMutableMap()
        newMap[level] = 0
        state = state.copy(spellSlotsUsed = newMap)
    }
    //bronie
    fun addOrUpdateWeapon(weapon: WeaponData){
        val list = state.weapons.toMutableList()
        val index = list.indexOfFirst { it.id == weapon.id }
        if (index>= 0){
            list[index] = weapon
        } else {
            list.add(weapon)
        }
        state = state.copy(weapons = list.toList())
    }
    fun deleteWeapon(weapon: WeaponData){
        val list = state.weapons.toMutableList()
        list.remove(weapon)
        updateState(state.copy(weapons = list))
    }
    fun addOrUpdateItem(item: InventoryItem){
        val list = state.inventory.toMutableList()
        val index = list.indexOfFirst { it.id == item.id }
        if (index >= 0) list[index] = item else list.add(item)
        updateState(state.copy(inventory = list))
    }
    fun deleteItem(item: InventoryItem){
        val list = state.inventory.toMutableList()
        list.remove(item)
        updateState(state.copy(inventory = list))
    }
    fun changeHitDiceUsed(delta: Int) {
        val newUsed = (state.hitDieCount + delta).coerceIn(0, state.level)
        state = state.copy(hitDieCount = newUsed)
    }
    fun updateMoney(type: String, value: Int) {
        val currentMoney = state.money
        val newMoney = when (type) {
            "cp" -> currentMoney.copy(cp = value)
            "sp" -> currentMoney.copy(sp = value)
            "ep" -> currentMoney.copy(ep = value)
            "gp" -> currentMoney.copy(gp = value)
            "pp" -> currentMoney.copy(pp = value)
            else -> currentMoney
        }
        updateState(state.copy(money = newMoney))
    }
    fun deleteCharacterFile(context: Context, filename: String) {
        try {
            val dir = getDirectory(context)
            val finalName = if (filename.endsWith(".json")) filename else "$filename.json"
            val file = File(dir, finalName)

            if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    android.util.Log.d("DELETE", "Usunięto postać: $finalName")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
object SpellSlotsTable {
    // Mapa: Efektywny Poziom -> Mapa (Krąg -> Ilość)
    private val masterSlotsTable = mapOf(
        1 to mapOf(1 to 2),
        2 to mapOf(1 to 3),
        3 to mapOf(1 to 4, 2 to 2),
        4 to mapOf(1 to 4, 2 to 3),
        5 to mapOf(1 to 4, 2 to 3, 3 to 2),
        6 to mapOf(1 to 4, 2 to 3, 3 to 3),
        7 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 1),
        8 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 2),
        9 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 1),
        10 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2),
        11 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1),
        12 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1),
        13 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1),
        14 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1),
        15 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1, 8 to 1),
        16 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1, 8 to 1),
        17 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1, 8 to 1, 9 to 1),
        18 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 1, 7 to 1, 8 to 1, 9 to 1),
        19 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 2, 7 to 1, 8 to 1, 9 to 1),
        20 to mapOf(1 to 4, 2 to 3, 3 to 3, 4 to 3, 5 to 2, 6 to 2, 7 to 2, 8 to 1, 9 to 1)
    )

    fun calculateSlots(characterLevel: Int, progressionType: String?, selectedClass: String? = null): Map<Int, Int>{
        if (progressionType == null || progressionType == "none") return emptyMap()
        if (progressionType == "pact"){
            val (pactLevel, pactCount) = getWarlockSlots(characterLevel)
            val slots = mutableMapOf(pactLevel to pactCount)
            if (characterLevel >= 11) slots[6] = 1
            if (characterLevel >= 13) slots[7] = 1
            if (characterLevel >= 15) slots[8] = 1
            if (characterLevel >= 17) slots[9] = 1
            return slots
        }

        val effectiveLevel = when(progressionType){
            "full" -> characterLevel
            "half" -> if(selectedClass == "artificer" && characterLevel < 2) characterLevel  else if (characterLevel < 2) 0 else ceil(characterLevel/2.0).toInt()
            "third" -> if (characterLevel < 3) 0 else ceil(characterLevel/3.0).toInt()
            else -> 0
        }
        if (effectiveLevel<1) return emptyMap()
        return masterSlotsTable[effectiveLevel.coerceAtMost(20)] ?: emptyMap()
    }

    // Warlock (Pact Magic)
    fun getWarlockSlots(level: Int): Pair<Int, Int> {
        return when (level) {
            1 -> 1 to 1
            2 -> 1 to 2
            3, 4 -> 2 to 2
            5, 6 -> 3 to 2
            7, 8 -> 4 to 2
            9, 10 -> 5 to 2
            in 11..16 -> 5 to 3
            else -> 5 to 4
        }
    }
}