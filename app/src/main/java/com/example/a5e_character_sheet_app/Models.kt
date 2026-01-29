package com.example.a5e_character_sheet_app

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.math.floor


@Serializable
data class AttributeFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val full_name: String = "",
    val sortOrder: Int = 0
)
@Serializable
data class RaceFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val speed: Int = 30,
    val age: String = "",
    val alignment: String = "",
    val size_description: String = "",
    val ability_bonuses: List<AbilityBonus> = emptyList(),
    val traits: List<ApiReference> = emptyList(),
    val languages: List<ApiReference> = emptyList()
)
@Serializable
@IgnoreExtraProperties
data class AbilityBonus(
    val ability_score: ApiReference = ApiReference(),
    val bonus: Int = 0
)
// Sposób na odczytanie zagnieżdoźonych danych w bazie
@Serializable
data class ApiReference (
    val index: String = "",
    val name: String = "",
    val url: String = ""
)
@Serializable
@IgnoreExtraProperties
data class AlignmentFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
)
@Serializable
@IgnoreExtraProperties
data class EquipmentEntry(
    val equipment: ApiReference = ApiReference(),
    val quantity: Int = 1
)
@Serializable
@IgnoreExtraProperties
data class SubraceFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val desc: String = "",

    @get:PropertyName("race")
    @set:PropertyName("race")
    var raceInfo: ApiReference = ApiReference(),
    val ability_bonuses: List<AbilityBonus> = emptyList(),
    val racial_traits: List<ApiReference> = emptyList()
)
@Serializable
@IgnoreExtraProperties
data class SpellFromDb(
    @DocumentId val id: String = "",
    val level: Int = 0,
    val school: ApiReference = ApiReference(),
    val desc: List<String> = emptyList(),
    val name: String = "",
    val classes: List<ApiReference> = emptyList(),
    val subclasses: List<ApiReference> = emptyList()

)
@Serializable
@IgnoreExtraProperties
data class SkillFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val ability_score: ApiReference = ApiReference()
)
@Serializable
@IgnoreExtraProperties
data class BackgroundFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val starting_equipment: List<EquipmentEntry> = emptyList(),
    val starting_proficiencies: List<ApiReference> = emptyList(), // TODO make it work
    val starting_equipment_options: List<EquipmentOption> = emptyList()
)
@Serializable
@IgnoreExtraProperties
data class EquipmentOption(
    val choose: Int = 1,
    val from: OptionDetail = OptionDetail(),
    val type: String = ""
)
@Serializable
@IgnoreExtraProperties
data class OptionDetail(
    val equipment_category: ApiReference? = null,
    val equipment: ApiReference? = null
)
@Serializable
@IgnoreExtraProperties
data class ClassFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    val hit_die: Int = 0,
    val caster_progression: String? = null,
    val spellcasting: SpellCastingReference = SpellCastingReference()
)
@Serializable
@IgnoreExtraProperties
data class SpellCastingReference(
    val spellcasting_ability: ApiReference = ApiReference()
)
@Serializable
data class WeaponData(
    val id: String = "",
    val name: String = "",
    val damageDice: String = "1d8",
    val damageType: String = "",
    val ability: String = "str",
    val isProficient: Boolean = true,
    val magicBonus: Int = 0
)
@Serializable
data class InventoryItem(
    val id: String = "",
    val name: String = "",
    val quantity: Int = 1,
    val description: String = ""
)
@Serializable
@IgnoreExtraProperties
data class SubclassFromDb(
    @DocumentId val id: String = "",
    val name: String = "",
    @get:PropertyName("class")
    @set:PropertyName("class")
    var classInfo: ApiReference = ApiReference(),
    val caster_progression: String? = null,
    val spellcasting_ability: String? = null
)
// Stan KP
@Serializable
data class CharacterSheetState(
    val level: Int = 1,
    val attributeScores: Map<String, Int> = emptyMap(),
    val proficiencies: Set<String> = emptySet(),
    val expertises: Set<String> = emptySet(),
    val selectedClass: ClassFromDb? = null,
    val selectedSubclass: SubclassFromDb? = null,
    val selectedRace: RaceFromDb? = null,
    val selectedSubrace: SubraceFromDb? = null,
    val selectedAlignment: AlignmentFromDb? = null,
    val selectedBackground: BackgroundFromDb? = null,
    @Transient val allAttributes: List<AttributeFromDb> = emptyList(),
    @Transient val allSkills: List<SkillFromDb> = emptyList(),
    @Transient val allClasses: List<ClassFromDb> = emptyList(),
    @Transient val allSubclasses: List<SubclassFromDb> = emptyList(),
    @Transient val allRaces: List<RaceFromDb> = emptyList(),
    @Transient val allAlignments: List<AlignmentFromDb> = emptyList(),
    @Transient val allSubraces: List<SubraceFromDb> = emptyList(),
    @Transient val allSpellsDb: List<SpellFromDb> = emptyList(),
    @Transient val allBackgrounds:List<BackgroundFromDb> = emptyList(),
    val hpMax: Int = 10,
    val hpCurrent: Int = 10,
    val tempHp: Int = 0,
    val speed: Int = 30,
    val armorName: String = "No armour",
    val armorBase: Int = 10,
    val armorMagicBonus: Int = 0,
    val shieldBonus: Int = 0,
    val miscArmorBonus: Int = 0,
    val armorMaxDexBonus: Int? = null,
    val knownSpellsIds: Set<String> = emptySet(),
    val spellSlotsMax: Map<Int, Int> = mapOf(1 to 2),
    val spellSlotsUsed: Map<Int, Int> = emptyMap(),
    val personalityTraits: String = "",
    val ideals: String = "",
    val bonds: String = "",
    val flaws: String = "",
    val backstory: String = "",
    val featuresAndsTraits: String = "",
    val characterName: String = "",
    val alignment: String = "",
    val background: String = "",
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val eyes: String = "",
    val skin: String = "",
    val hair: String = "",
    val hitDieCount: Int  = 0,
    val weapons: List<WeaponData> = emptyList(),
    val inventory: List<InventoryItem> = emptyList(),
    val money: Money = Money()
    ) {
    val proficiencyBonus: Int get() = (level - 1) / 4 + 2

    fun getModifier(attrId: String): Int {
        val score = attributeScores[attrId] ?: 10
        return floor((score - 10) / 2.0).toInt()
    }
    fun calculateSavingThrowTotal(attrId: String): Int {
        val mod = getModifier(attrId)
        val prof = if (proficiencies.contains(attrId)) proficiencyBonus else 0
        return mod + prof
    }
    // Liczenie całkowitego modyfikatora rzutu
    fun calculateSkillTotal(skillId: String): Int {
        val skillDef = allSkills.find { it.id == skillId } ?: return 0
        val baseMod = getModifier(skillDef.ability_score.index)
        val profBonus = proficiencyBonus
        val bonus = when {
            (expertises.contains(skillId) and proficiencies.contains(skillId)) -> profBonus * 2
            (expertises.contains(skillId) or proficiencies.contains(skillId)) -> profBonus
            else -> 0
        }
        return baseMod + bonus
    }
    fun getDexMod(): Int {
        val score = attributeScores["dex"] ?: 10
        return floor((score - 10) / 2.0).toInt()
    }
    val totalArmorClass: Int get() {
        var dexMod = getDexMod()
        val dexBonus = if (armorMaxDexBonus == null) {
            dexMod //
        } else if (armorMaxDexBonus == 0){
            0
        }
        else{
            dexMod.coerceAtMost(armorMaxDexBonus) //
        }
        return armorBase + dexBonus + armorMagicBonus + shieldBonus + miscArmorBonus
    }
    val spellcastingAbility: String get(){
        val subAbility = selectedSubclass?.spellcasting_ability
        if (!subAbility.isNullOrBlank()) return subAbility
        val mainAbility = selectedClass?.spellcasting?.spellcasting_ability?.index
        if (!mainAbility.isNullOrBlank()) return mainAbility
        return "int"
    }
    val spellSaveDC: Int get(){
        val mod = getModifier(spellcastingAbility)
        return 8 + proficiencyBonus + mod
    }
    val spellAttackBonus: Int get(){
        val mod = getModifier(spellcastingAbility)
        return proficiencyBonus + mod
    }
    val isCaster: Boolean
        get(){
            val subType = selectedSubclass?.caster_progression
            if (subType != null && subType != "none") return true
            val mainType = selectedClass?.caster_progression
            if (mainType  != null && mainType != "none") return true
            return false
        }
    val maxSpellSlots: Map<Int, Int>
        get(){
            val type = selectedSubclass?.caster_progression ?: selectedClass?.caster_progression ?: "none"
            return SpellSlotsTable.calculateSlots(level, type, selectedClass?.id)
        }
    val hitDieType: Int get() = selectedClass?.hit_die ?: 8
    fun calculateAttackBonus(weapon: WeaponData): Int{
        val attrId: String = if (weapon.ability == "finesse"){
            if (getModifier("dex") > getModifier("str")) "dex" else "str"
        } else{
            weapon.ability
        }
        val mod = if(attrId != "none") getModifier(attrId) else 0
        val prof = if (weapon.isProficient) proficiencyBonus else 0
        return mod + prof + weapon.magicBonus
    }
    fun calculateDamageBonus(weapon: WeaponData): Int{
        val attackBonus = calculateAttackBonus(weapon)
        if (weapon.isProficient){
            return attackBonus - proficiencyBonus
        } else{
            return attackBonus
        }
    }
}

@Serializable
data class Money(
    val cp: Int = 0, // Copper
    val sp: Int = 0, // Silver
    val ep: Int = 0, // Electrum We hate it here
    val gp: Int = 0, // Gold
    val pp: Int = 0  // Platinum
)