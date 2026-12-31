package com.example.data.model

import com.example.data.local.AchievementRuleEntity

data class UniverseCharacter(
    val id: String,
    val displayName: String,
    val universe: UniverseTheme
) {
    val storageKey: String
        get() = "${universe.name}:$id"

    fun spriteAssetPath(stage: Int): String {
        val clamped = stage.coerceIn(0, 3)
        return "sprites/${universe.assetFolder}/${id}_$clamped.png"
    }
}

enum class UniverseTheme(
    val displayName: String,
    val shortName: String,
    val assetFolder: String,
    val defaultCharacterId: String,
    val tagline: String,
    val xpUnit: String,
    val ranks: List<String>
) {
    LOTR(
        displayName = "El Señor de los Anillos",
        shortName = "Tierra Media",
        assetFolder = "lotr",
        defaultCharacterId = "frodo",
        tagline = "Un anillo de constancia para guiarlos a todos",
        xpUnit = "XP",
        ranks = listOf(
            "Viajero de la Comarca",
            "Explorador de Bree",
            "Montaraz del Norte",
            "Guardián de Rivendel",
            "Caballero de Gondor",
            "Leyenda de la Tierra Media"
        )
    ),
    DC(
        displayName = "DC Superhéroes",
        shortName = "DC",
        assetFolder = "dc",
        defaultCharacterId = "batman",
        tagline = "Disciplina inquebrantable cada día",
        xpUnit = "XP",
        ranks = listOf(
            "Vigilante Novato",
            "Protector de Gotham",
            "Centinela de Metrópolis",
            "Estratega de la Atalaya",
            "Campeón de la Justicia",
            "Mito de la Liga"
        )
    ),
    HARRY_POTTER(
        displayName = "Harry Potter",
        shortName = "Mundo Mágico",
        assetFolder = "harry_potter",
        defaultCharacterId = "harry_potter",
        tagline = "Cada hábito cumplido es un hechizo de constancia",
        xpUnit = "PTS",
        ranks = listOf(
            "Aprendiz de Primer Año",
            "Buscador de la Casa",
            "Prefecto del Castillo",
            "Maestro de Encantamientos",
            "Auror de Élite",
            "Gran Mago Supremo"
        )
    ),
    DOCTOR_WHO(
        displayName = "Doctor Who",
        shortName = "Doctor Who",
        assetFolder = "doctor_who",
        defaultCharacterId = "doctor_10",
        tagline = "Más grande por dentro, más constante cada día",
        xpUnit = "XP",
        ranks = listOf(
            "Acompañante Curioso",
            "Piloto de la Cabina",
            "Viajero Estelar",
            "Crononauta Sónico",
            "Defensor de Gallifrey",
            "Señor del Tiempo"
        )
    ),
    DRAGON_BALL(
        displayName = "Dragon Ball",
        shortName = "Dragon Ball",
        assetFolder = "dragon_ball",
        defaultCharacterId = "goku",
        tagline = "Supera tus límites cada jornada",
        xpUnit = "KI",
        ranks = listOf(
            "Discípulo de la Tortuga",
            "Luchador del Torneo",
            "Guerrero Z",
            "Super Guerrero",
            "Maestro del Ki Divino",
            "Ultra Instinto"
        )
    ),
    STAR_TREK(
        displayName = "Star Trek",
        shortName = "Star Trek",
        assetFolder = "star_trek",
        defaultCharacterId = "kirk",
        tagline = "Larga vida, constancia y prosperidad",
        xpUnit = "XP",
        ranks = listOf(
            "Cadete de la Flota",
            "Alférez de Puente",
            "Teniente Científico",
            "Comandante de Flota",
            "Capitán Estelar",
            "Almirante de la Federación"
        )
    ),
    BUD_TERENCE(
        displayName = "Bud Spencer & Terence Hill",
        shortName = "Bud & Terence",
        assetFolder = "bud_terence",
        defaultCharacterId = "bud_spencer",
        tagline = "Constancia imbatible a base de mamporros de 16 bits",
        xpUnit = "XP",
        ranks = listOf(
            "Forastero del Oeste",
            "Compañero de Saloon",
            "Mano Rápida",
            "Puño de Hierro",
            "Dúo Invencible",
            "Leyenda del Spaghetti Western"
        )
    ),
    STREET_FIGHTER(
        displayName = "Street Fighter",
        shortName = "Street Fighter",
        assetFolder = "street_fighter",
        defaultCharacterId = "ryu",
        tagline = "La respuesta está en el corazón de cada combate diario",
        xpUnit = "KO",
        ranks = listOf(
            "Aspirante de Dojo",
            "Luchador Callejero",
            "Artista Marcial",
            "Campeón del Torneo",
            "Gran Maestro",
            "World Warrior"
        )
    );

    val characters: List<UniverseCharacter>
        get() = when (this) {
            LOTR -> listOf(
                UniverseCharacter("frodo", "Frodo", this),
                UniverseCharacter("sam", "Sam", this),
                UniverseCharacter("aragorn", "Aragorn", this),
                UniverseCharacter("gandalf", "Gandalf", this),
                UniverseCharacter("legolas", "Legolas", this),
                UniverseCharacter("gimli", "Gimli", this),
                UniverseCharacter("boromir", "Boromir", this),
                UniverseCharacter("gollum", "Gollum", this),
                UniverseCharacter("sauron", "Sauron", this)
            )
            DC -> listOf(
                UniverseCharacter("batman", "Batman", this),
                UniverseCharacter("superman", "Superman", this),
                UniverseCharacter("wonder_woman", "Wonder Woman", this),
                UniverseCharacter("the_flash", "The Flash", this),
                UniverseCharacter("green_lantern", "Green Lantern", this),
                UniverseCharacter("aquaman", "Aquaman", this),
                UniverseCharacter("robin", "Robin", this),
                UniverseCharacter("the_joker", "The Joker", this),
                UniverseCharacter("harley_quinn", "Harley Quinn", this)
            )
            HARRY_POTTER -> listOf(
                UniverseCharacter("harry_potter", "Harry Potter", this),
                UniverseCharacter("hermione", "Hermione", this),
                UniverseCharacter("ron_weasley", "Ron Weasley", this),
                UniverseCharacter("dumbledore", "Dumbledore", this),
                UniverseCharacter("snape", "Snape", this),
                UniverseCharacter("voldemort", "Voldemort", this),
                UniverseCharacter("draco_malfoy", "Draco Malfoy", this),
                UniverseCharacter("hagrid", "Hagrid", this),
                UniverseCharacter("dobby", "Dobby", this)
            )
            DOCTOR_WHO -> listOf(
                UniverseCharacter("doctor_4", "4th Doctor", this),
                UniverseCharacter("doctor_10", "10th Doctor", this),
                UniverseCharacter("doctor_11", "11th Doctor", this),
                UniverseCharacter("doctor_12", "12th Doctor", this),
                UniverseCharacter("rose_tyler", "Rose Tyler", this),
                UniverseCharacter("k9", "K-9", this),
                UniverseCharacter("dalek", "Dalek", this),
                UniverseCharacter("cyberman", "Cyberman", this),
                UniverseCharacter("weeping_angel", "Weeping Angel", this)
            )
            DRAGON_BALL -> listOf(
                UniverseCharacter("goku", "Goku", this),
                UniverseCharacter("vegeta", "Vegeta", this),
                UniverseCharacter("gohan", "Gohan", this),
                UniverseCharacter("piccolo", "Piccolo", this),
                UniverseCharacter("trunks", "Trunks", this),
                UniverseCharacter("krillin", "Krillin", this),
                UniverseCharacter("frieza", "Frieza", this),
                UniverseCharacter("cell", "Cell", this),
                UniverseCharacter("majin_buu", "Majin Buu", this)
            )
            STAR_TREK -> listOf(
                UniverseCharacter("kirk", "Captain Kirk", this),
                UniverseCharacter("spock", "Mr. Spock", this),
                UniverseCharacter("picard", "Captain Picard", this),
                UniverseCharacter("data", "Data", this),
                UniverseCharacter("worf", "Worf", this),
                UniverseCharacter("mccoy", "Dr. McCoy", this),
                UniverseCharacter("uhura", "Uhura", this),
                UniverseCharacter("khan", "Khan", this),
                UniverseCharacter("borg", "Borg Drone", this)
            )
            BUD_TERENCE -> listOf(
                UniverseCharacter("bud_spencer", "Bud Spencer", this),
                UniverseCharacter("terence_hill", "Terence Hill", this)
            )
            STREET_FIGHTER -> listOf(
                UniverseCharacter("ryu", "Ryu", this),
                UniverseCharacter("ken", "Ken", this),
                UniverseCharacter("chun_li", "Chun-Li", this),
                UniverseCharacter("guile", "Guile", this),
                UniverseCharacter("blanka", "Blanka", this),
                UniverseCharacter("zangief", "Zangief", this),
                UniverseCharacter("e_honda", "E. Honda", this),
                UniverseCharacter("dhalsim", "Dhalsim", this),
                UniverseCharacter("m_bison", "M. Bison", this)
            )
        }

    fun characterById(id: String?): UniverseCharacter {
        return characters.firstOrNull { it.id == id }
            ?: characters.firstOrNull { it.id == defaultCharacterId }
            ?: characters.first()
    }

    fun rankForLevel(level: Int): String {
        val index = ((level - 1) / 2).coerceIn(0, ranks.lastIndex)
        return ranks[index]
    }

    companion object {
        const val MAX_CHARACTER_LEVEL = 7

        fun fromKey(key: String?): UniverseTheme =
            entries.firstOrNull { it.name == key } ?: LOTR

        /** Maps hero level to one of the 4 visual evolution stages (0..3). */
        fun evolutionStageForLevel(level: Int): Int = when {
            level >= MAX_CHARACTER_LEVEL -> 3
            level >= 5 -> 2
            level >= 3 -> 1
            else -> 0
        }

        val stageLabels: List<String> = listOf("Fase 1 · Inicio", "Fase 2 · Avance", "Fase 3 · Ataque", "Fase 4 · Especial")
        val stageMinLevels: List<Int> = listOf(1, 3, 5, MAX_CHARACTER_LEVEL)
    }
}

enum class BodyZone(val label: String, val shortLabel: String) {
    COLUMNA("Columna (Cervical / Lumbar)", "Columna"),
    HOMBRO("Hombro", "Hombro"),
    CODO_MANO("Codo y Muñeca / Mano", "Codo/Mano"),
    CADERA("Cadera", "Cadera"),
    RODILLA("Rodilla", "Rodilla"),
    TOBILLO_PIE("Tobillo y Pie", "Tobillo/Pie"),
    GENERAL("General / Movilidad", "General");

    companion object {
        fun fromKey(key: String?): BodyZone =
            entries.firstOrNull { it.name == key } ?: GENERAL

        fun inferFromText(text: String): BodyZone {
            val lower = text.lowercase()
            return when {
                lower.contains("cervical") || lower.contains("lumbar") || lower.contains("dorsal") || lower.contains("columna") || lower.contains("espalda") || lower.contains("osteoporosis") -> COLUMNA
                lower.contains("hombro") || lower.contains("manguito") || lower.contains("subacromial") || lower.contains("capsulitis") -> HOMBRO
                lower.contains("codo") || lower.contains("muñeca") || lower.contains("muneca") || lower.contains("mano") || lower.contains("epicondil") || lower.contains("epitrocle") -> CODO_MANO
                lower.contains("cadera") || lower.contains("coxartrosis") || lower.contains("aductor") || lower.contains("troc") -> CADERA
                lower.contains("rodilla") || lower.contains("rotul") || lower.contains("femoropatelar") || lower.contains("iliotibial") || lower.contains("gonartrosis") -> RODILLA
                lower.contains("tobillo") || lower.contains("pie") || lower.contains("esguince") || lower.contains("aquil") || lower.contains("fascitis") -> TOBILLO_PIE
                else -> GENERAL
            }
        }
    }
}

enum class EffortLevel(val value: Int, val label: String) {
    LIGHT(1, "Suave"),
    MEDIUM(2, "Medio"),
    INTENSE(3, "Intenso");

    companion object {
        fun fromValue(value: Int): EffortLevel =
            entries.firstOrNull { it.value == value } ?: MEDIUM
    }
}

/**
 * General-purpose, user-configurable achievement criteria (not exercise-only).
 */
enum class AchievementMetricType(
    val label: String,
    val unitLabel: String,
    val iconKey: String
) {
    STREAK_DAYS("Racha de días seguidos", "días", "flame"),
    DOUBLE_EFFORT_COUNT("Sesiones con doble esfuerzo (×2)", "sesiones ×2", "bolt"),
    TOTAL_SESSIONS("Sesiones completadas", "sesiones", "trophy"),
    COMMENTED_SESSIONS("Sesiones con comentario", "comentarios", "scroll"),
    CHARACTER_MAX_LEVEL("Personajes al nivel máximo (Nv. 7)", "personajes", "star"),
    THEME_ALL_MAX_LEVEL("Tema completo (todos al Nv. 7)", "temas", "crown");

    fun defaultRequirementText(target: Int): String = when (this) {
        STREAK_DAYS -> "Mantén una racha de $target días seguidos"
        DOUBLE_EFFORT_COUNT -> if (target == 1) "Completa 1 sesión con doble esfuerzo (×2)" else "Completa $target sesiones con doble esfuerzo (×2)"
        TOTAL_SESSIONS -> if (target == 1) "Completa tu primera sesión de cualquier hábito" else "Completa $target sesiones en total"
        COMMENTED_SESSIONS -> "Escribe notas o comentarios en $target sesiones"
        CHARACTER_MAX_LEVEL -> if (target == 1) "Lleva 1 personaje al nivel máximo (Nv. 7)" else "Lleva $target personajes al nivel máximo (Nv. 7)"
        THEME_ALL_MAX_LEVEL -> if (target == 1) "Lleva todos los personajes de un mismo tema al nivel máximo (Nv. 7)" else "Completa al nivel máximo $target temas enteros"
    }

    companion object {
        fun fromKey(key: String?): AchievementMetricType =
            entries.firstOrNull { it.name == key } ?: STREAK_DAYS
    }
}

data class EvaluatedAchievement(
    val rule: AchievementRuleEntity,
    val currentValue: Int,
    val isUnlocked: Boolean
) {
    val metric: AchievementMetricType
        get() = AchievementMetricType.fromKey(rule.metricType)

    val requirementText: String
        get() = rule.description.ifBlank { metric.defaultRequirementText(rule.targetValue) }

    val progressFraction: Float
        get() = if (rule.targetValue <= 0) 1f else (currentValue.toFloat() / rule.targetValue.toFloat()).coerceIn(0f, 1f)
}

data class CharacterProgress(
    val characterKey: String,
    val totalXp: Int = 0,
    val level: Int = 1,
    val xpInCurrentLevel: Int = 0,
    val xpForNextLevel: Int = 100
) {
    val isMaxLevel: Boolean
        get() = level >= UniverseTheme.MAX_CHARACTER_LEVEL

    val evolutionStage: Int
        get() = UniverseTheme.evolutionStageForLevel(level)

    val levelFraction: Float
        get() = if (xpForNextLevel <= 0) 0f else (xpInCurrentLevel.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
}

data class HeroProgress(
    val totalXp: Int = 0,
    val globalTotalXp: Int = 0,
    val level: Int = 1,
    val xpInCurrentLevel: Int = 0,
    val xpForNextLevel: Int = 100,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val adherence30dPercent: Int = 0,
    val totalSessions: Int = 0,
    val doubleEffortSessions: Int = 0,
    val totalComments: Int = 0,
    val maxedCharactersTotal: Int = 0,
    val completedUniverses: Set<UniverseTheme> = emptySet(),
    val characterProgressMap: Map<String, CharacterProgress> = emptyMap()
) {
    val isMaxLevel: Boolean
        get() = level >= UniverseTheme.MAX_CHARACTER_LEVEL

    val levelFraction: Float
        get() = if (xpForNextLevel <= 0) 0f else (xpInCurrentLevel.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)

    val evolutionStage: Int
        get() = UniverseTheme.evolutionStageForLevel(level)

    fun progressFor(character: UniverseCharacter): CharacterProgress =
        characterProgressMap[character.storageKey] ?: CharacterProgress(character.storageKey)

    fun maxedCountFor(universe: UniverseTheme): Int =
        universe.characters.count { progressFor(it).isMaxLevel }
}

data class DailyActivityCell(
    val dateKey: String,
    val dayOfMonth: Int,
    val completedCount: Int,
    val scheduledCount: Int,
    val avgEffort: Float,
    val isToday: Boolean = false,
    val doubleEffortCount: Int = 0
) {
    val completionRatio: Float
        get() = when {
            completedCount <= 0 -> 0f
            scheduledCount <= 0 -> 1f
            else -> (completedCount.toFloat() / scheduledCount.toFloat()).coerceIn(0f, 1f)
        }
}

data class WeeklyEffortPoint(
    val weekLabel: String,
    val avgEffort: Float,
    val sessionCount: Int
)

data class CapturedSermefPage(
    val title: String,
    val url: String,
    val bodyZone: BodyZone,
    val hasVideo: Boolean,
    val snippet: String
)
