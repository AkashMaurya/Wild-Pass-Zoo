package com.example.data.catalog

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ZoneArcticColor
import com.example.ui.theme.ZoneDinoColor
import com.example.ui.theme.ZoneOceanColor
import com.example.ui.theme.ZoneRainforestColor
import com.example.ui.theme.ZoneReptileColor
import com.example.ui.theme.ZoneSavannaColor

enum class MusicThemeId(val displayTitle: String, val moodTag: String) {
    DINO_ADVENTURE("Prehistoric Valley Overture", "Epic Strings & Timpani"),
    SAVANNA_GROOVE("Golden Plains Rhythm", "Marimba & Djembe"),
    RAINFOREST_CHIMES("Emerald Canopy Breeze", "Ambient Chimes & Flute"),
    OCEAN_SWELLS("Coral Lagoon Drift", "Reef Pads & Harp"),
    ARCTIC_CRYSTAL("Northern Frost Echoes", "Crystalline Bells"),
    REPTILE_PULSE("Nocturnal Ember Pulse", "Desert Drone & Clicks")
}

data class MapPoint(val x: Float, val y: Float)

data class ZooZone(
    val id: String,
    val defaultName: String,
    val musicTheme: MusicThemeId,
    val accentColor: Color,
    val center: MapPoint,
    val width: Float,
    val height: Float,
    val gateName: String,
    @DrawableRes val imageRes: Int? = null
)

data class SpeciesCategory(
    val id: String,
    val zoneId: String,
    val defaultTitle: String,
    val defaultSubtitle: String,
    val sampleAdultPriceCents: Long,
    val badgeTag: String,
    val accentColor: Color,
    val gateName: String,
    @DrawableRes val imageRes: Int? = null,
    val keywords: List<String> = emptyList()
)

data class ZooAnimal(
    val id: String,
    val categoryId: String,
    val zoneId: String,
    val defaultName: String,
    val scientificName: String,
    val defaultDescription: String,
    val conservationStatus: String,
    val habitatLabel: String,
    val emoji: String,
    val patrolWaypoints: List<MapPoint>,
    val patrolSpeed: Float = 0.08f,
    val keywords: List<String> = emptyList()
)

object ZooCatalog {

    val zones: List<ZooZone> = listOf(
        ZooZone(
            id = "dino_valley",
            defaultName = "Prehistoric Dino Valley",
            musicTheme = MusicThemeId.DINO_ADVENTURE,
            accentColor = ZoneDinoColor,
            center = MapPoint(0.27f, 0.25f),
            width = 0.42f,
            height = 0.30f,
            gateName = "Amber Valley Gate A",
            imageRes = R.drawable.img_zone_dino_1798614029071
        ),
        ZooZone(
            id = "savanna_plains",
            defaultName = "African Savanna Plains",
            musicTheme = MusicThemeId.SAVANNA_GROOVE,
            accentColor = ZoneSavannaColor,
            center = MapPoint(0.73f, 0.26f),
            width = 0.42f,
            height = 0.30f,
            gateName = "Golden Kopje Gate B",
            imageRes = R.drawable.img_zone_savanna_1798614027087
        ),
        ZooZone(
            id = "rainforest",
            defaultName = "Emerald Rainforest",
            musicTheme = MusicThemeId.RAINFOREST_CHIMES,
            accentColor = ZoneRainforestColor,
            center = MapPoint(0.26f, 0.56f),
            width = 0.40f,
            height = 0.25f,
            gateName = "Canopy Falls Gate C",
            imageRes = R.drawable.img_zone_rainforest_1798614030303
        ),
        ZooZone(
            id = "deep_ocean",
            defaultName = "Deep Coral Ocean",
            musicTheme = MusicThemeId.OCEAN_SWELLS,
            accentColor = ZoneOceanColor,
            center = MapPoint(0.74f, 0.56f),
            width = 0.40f,
            height = 0.25f,
            gateName = "Lagoon Dome Gate D",
            imageRes = R.drawable.img_zone_ocean_1798614030263
        ),
        ZooZone(
            id = "arctic_tundra",
            defaultName = "Frozen Arctic Tundra",
            musicTheme = MusicThemeId.ARCTIC_CRYSTAL,
            accentColor = ZoneArcticColor,
            center = MapPoint(0.28f, 0.83f),
            width = 0.40f,
            height = 0.20f,
            gateName = "Glacier Ridge Gate E",
            imageRes = null
        ),
        ZooZone(
            id = "reptile_house",
            defaultName = "Nocturnal Reptile House",
            musicTheme = MusicThemeId.REPTILE_PULSE,
            accentColor = ZoneReptileColor,
            center = MapPoint(0.73f, 0.83f),
            width = 0.40f,
            height = 0.20f,
            gateName = "Ember Terrarium Gate F",
            imageRes = null
        )
    )

    val categories: List<SpeciesCategory> = listOf(
        SpeciesCategory(
            id = "dinosaurs",
            zoneId = "dino_valley",
            defaultTitle = "Dinosaurs",
            defaultSubtitle = "Walk among towering animatronic giants in a misty volcanic canyon with orchestral adventure music.",
            sampleAdultPriceCents = 2800L,
            badgeTag = "POPULAR",
            accentColor = ZoneDinoColor,
            gateName = "Amber Valley Gate A",
            imageRes = R.drawable.img_zone_dino_1798614029071,
            keywords = listOf("dino", "dinosaur", "dinosaurs", "t-rex", "trex", "jurassic", "raptor", "brachiosaurus", "डायनासोर", "dinosaurios", "dinosaure", "恐竜", "恐龙", "ديناصور", "dinosauri", "dinossauro")
        ),
        SpeciesCategory(
            id = "big_cats",
            zoneId = "savanna_plains",
            defaultTitle = "Big Cats & Savanna",
            defaultSubtitle = "Observe lions, giraffes, and elephants roaming wide golden grasslands under the warm sunset sky.",
            sampleAdultPriceCents = 2400L,
            badgeTag = "SAFARI ICON",
            accentColor = ZoneSavannaColor,
            gateName = "Golden Kopje Gate B",
            imageRes = R.drawable.img_zone_savanna_1798614027087,
            keywords = listOf("lion", "cat", "cats", "big cats", "tiger", "savanna", "giraffe", "elephant", "शेर", "león", "felin", "ライオン", "狮子", "أسد", "löwe", "leão", "leone")
        ),
        SpeciesCategory(
            id = "rainforest_birds",
            zoneId = "rainforest",
            defaultTitle = "Tropical Birds & Primates",
            defaultSubtitle = "Step beneath mossy waterfalls alive with scarlet macaws, toucans, and playful emerald monkeys.",
            sampleAdultPriceCents = 1900L,
            badgeTag = "CANOPY WALK",
            accentColor = ZoneRainforestColor,
            gateName = "Canopy Falls Gate C",
            imageRes = R.drawable.img_zone_rainforest_1798614030303,
            keywords = listOf("bird", "birds", "rainforest", "jungle", "monkey", "macaw", "toucan", "jaguar", "पक्षी", "selva", "forêt", "鳥", "热带雨林", "طيور", "regenwald", "ave", "uccelli")
        ),
        SpeciesCategory(
            id = "marine_ocean",
            zoneId = "deep_ocean",
            defaultTitle = "Marine & Reef Wonders",
            defaultSubtitle = "Glide through sunlit underwater tunnels alongside manta rays, sea turtles, and glowing reef fish.",
            sampleAdultPriceCents = 2200L,
            badgeTag = "AQUARIUM",
            accentColor = ZoneOceanColor,
            gateName = "Lagoon Dome Gate D",
            imageRes = R.drawable.img_zone_ocean_1798614030263,
            keywords = listOf("ocean", "sea", "marine", "fish", "turtle", "manta", "shark", "reef", "समुद्र", "océano", "océan", "海", "海洋", "محيط", "ozean", "oceano", "oceano")
        ),
        SpeciesCategory(
            id = "arctic_explorers",
            zoneId = "arctic_tundra",
            defaultTitle = "Arctic Explorers",
            defaultSubtitle = "Visit chilled ice coves home to polar bears, emperor penguins, and agile snowy arctic foxes.",
            sampleAdultPriceCents = 2100L,
            badgeTag = "ICE DOME",
            accentColor = ZoneArcticColor,
            gateName = "Glacier Ridge Gate E",
            imageRes = null,
            keywords = listOf("arctic", "polar", "bear", "penguin", "snow", "ice", "fox", "पेंगुइन", "ártico", "arctique", "ペンギン", "北极", "قطبي", "arktis", "ártico", "artico")
        ),
        SpeciesCategory(
            id = "reptiles",
            zoneId = "reptile_house",
            defaultTitle = "Reptiles & Amphibians",
            defaultSubtitle = "Enter the warm lantern-lit terrarium to discover Komodo dragons, emerald pythons, and chameleons.",
            sampleAdultPriceCents = 1600L,
            badgeTag = "NOCTURNAL",
            accentColor = ZoneReptileColor,
            gateName = "Ember Terrarium Gate F",
            imageRes = null,
            keywords = listOf("reptile", "snake", "lizard", "dragon", "komodo", "python", "chameleon", "frog", "साँप", "reptil", "reptile", "爬虫類", "爬行", "زواحف", "reptilien", "réptil", "rettili")
        )
    )

    val animals: List<ZooAnimal> = listOf(
        // Dino Valley
        ZooAnimal(
            id = "rex_01", categoryId = "dinosaurs", zoneId = "dino_valley",
            defaultName = "Tyrannosaurus Rex", scientificName = "Tyrannosaurus rex",
            defaultDescription = "Our flagship valley titan stands 12 feet tall near the volcanic overlook with thunderous footsteps and motion-reactive roars.",
            conservationStatus = "Prehistoric Exhibit", habitatLabel = "Volcanic Ridge", emoji = "🦖",
            patrolWaypoints = listOf(MapPoint(0.14f, 0.21f), MapPoint(0.24f, 0.16f), MapPoint(0.29f, 0.24f), MapPoint(0.18f, 0.28f)),
            patrolSpeed = 0.09f, keywords = listOf("t-rex", "trex", "tyrannosaurus", "dino")
        ),
        ZooAnimal(
            id = "brachi_01", categoryId = "dinosaurs", zoneId = "dino_valley",
            defaultName = "Brachiosaurus Herd", scientificName = "Brachiosaurus altithorax",
            defaultDescription = "Gentle long-necked giants grazing towering tree ferns beside the shimmering turquoise valley lagoon.",
            conservationStatus = "Prehistoric Exhibit", habitatLabel = "Fern Lagoon", emoji = "🦕",
            patrolWaypoints = listOf(MapPoint(0.31f, 0.28f), MapPoint(0.39f, 0.22f), MapPoint(0.41f, 0.31f), MapPoint(0.30f, 0.33f)),
            patrolSpeed = 0.05f, keywords = listOf("brachiosaurus", "long neck", "sauropod", "dino")
        ),
        ZooAnimal(
            id = "raptor_01", categoryId = "dinosaurs", zoneId = "dino_valley",
            defaultName = "Velociraptor Pack", scientificName = "Velociraptor mongoliensis",
            defaultDescription = "Swift feathered hunters navigating our elevated bamboo canyon trail during scheduled ranger briefings.",
            conservationStatus = "Prehistoric Exhibit", habitatLabel = "Bamboo Canyon", emoji = "🦎",
            patrolWaypoints = listOf(MapPoint(0.16f, 0.33f), MapPoint(0.25f, 0.34f), MapPoint(0.22f, 0.26f)),
            patrolSpeed = 0.12f, keywords = listOf("raptor", "velociraptor", "dino")
        ),
        // Savanna Plains
        ZooAnimal(
            id = "lion_01", categoryId = "big_cats", zoneId = "savanna_plains",
            defaultName = "Atlas Lion Pride", scientificName = "Panthera leo",
            defaultDescription = "Watch the pride sunbathe atop mossy sandstone kopje rocks overlooking the tall golden savanna grass.",
            conservationStatus = "Vulnerable", habitatLabel = "Sunset Kopje", emoji = "🦁",
            patrolWaypoints = listOf(MapPoint(0.60f, 0.22f), MapPoint(0.71f, 0.17f), MapPoint(0.74f, 0.26f), MapPoint(0.63f, 0.28f)),
            patrolSpeed = 0.07f, keywords = listOf("lion", "pride", "big cat", "शेर", "león")
        ),
        ZooAnimal(
            id = "giraffe_01", categoryId = "big_cats", zoneId = "savanna_plains",
            defaultName = "Reticulated Giraffe", scientificName = "Giraffa reticulata",
            defaultDescription = "Towering browsers reaching fresh acacia leaves along the elevated wooden feeding bridge.",
            conservationStatus = "Endangered", habitatLabel = "Acacia Terrace", emoji = "🦒",
            patrolWaypoints = listOf(MapPoint(0.78f, 0.20f), MapPoint(0.87f, 0.24f), MapPoint(0.83f, 0.33f), MapPoint(0.76f, 0.29f)),
            patrolSpeed = 0.06f, keywords = listOf("giraffe", "acacia")
        ),
        ZooAnimal(
            id = "elephant_01", categoryId = "big_cats", zoneId = "savanna_plains",
            defaultName = "African Elephant", scientificName = "Loxodonta africana",
            defaultDescription = "Intelligent herd matriarchs splashing playfully in the warm mineral watering hole each afternoon.",
            conservationStatus = "Endangered", habitatLabel = "Red Earth Pool", emoji = "🐘",
            patrolWaypoints = listOf(MapPoint(0.66f, 0.33f), MapPoint(0.77f, 0.34f), MapPoint(0.86f, 0.30f)),
            patrolSpeed = 0.045f, keywords = listOf("elephant", "herd")
        ),
        // Rainforest
        ZooAnimal(
            id = "macaw_01", categoryId = "rainforest_birds", zoneId = "rainforest",
            defaultName = "Scarlet Macaw", scientificName = "Ara macao",
            defaultDescription = "Vibrant red, gold, and cobalt parrots soaring freely beneath the misty glass canopy dome.",
            conservationStatus = "Least Concern", habitatLabel = "Mist Canopy", emoji = "🦜",
            patrolWaypoints = listOf(MapPoint(0.14f, 0.51f), MapPoint(0.27f, 0.49f), MapPoint(0.35f, 0.56f), MapPoint(0.21f, 0.60f)),
            patrolSpeed = 0.13f, keywords = listOf("macaw", "parrot", "bird")
        ),
        ZooAnimal(
            id = "toucan_01", categoryId = "rainforest_birds", zoneId = "rainforest",
            defaultName = "Toco Toucan", scientificName = "Ramphastos toco",
            defaultDescription = "Iconic jewel-billed rainforest dwellers perched beside cascading waterfalls and wild fig branches.",
            conservationStatus = "Least Concern", habitatLabel = "Waterfall Deck", emoji = "🐦",
            patrolWaypoints = listOf(MapPoint(0.29f, 0.58f), MapPoint(0.38f, 0.53f), MapPoint(0.34f, 0.63f)),
            patrolSpeed = 0.09f, keywords = listOf("toucan", "bird")
        ),
        ZooAnimal(
            id = "jaguar_01", categoryId = "rainforest_birds", zoneId = "rainforest",
            defaultName = "Emerald Jaguar", scientificName = "Panthera onca",
            defaultDescription = "Sleek rosette-coated swimmer stalking dappled sunbeams along the mossy jungle riverbend.",
            conservationStatus = "Near Threatened", habitatLabel = "Riverbend Grotto", emoji = "🐆",
            patrolWaypoints = listOf(MapPoint(0.13f, 0.62f), MapPoint(0.23f, 0.64f), MapPoint(0.20f, 0.54f)),
            patrolSpeed = 0.08f, keywords = listOf("jaguar", "cat", "panther")
        ),
        // Deep Ocean
        ZooAnimal(
            id = "manta_01", categoryId = "marine_ocean", zoneId = "deep_ocean",
            defaultName = "Reef Manta Ray", scientificName = "Mobula alfredi",
            defaultDescription = "Graceful 14-foot wings gliding silently overhead through the 360-degree sunlit coral tunnel.",
            conservationStatus = "Vulnerable", habitatLabel = "Grand Reef Tunnel", emoji = "🦈",
            patrolWaypoints = listOf(MapPoint(0.60f, 0.52f), MapPoint(0.75f, 0.49f), MapPoint(0.86f, 0.55f), MapPoint(0.72f, 0.61f)),
            patrolSpeed = 0.07f, keywords = listOf("manta", "ray", "ocean")
        ),
        ZooAnimal(
            id = "turtle_01", categoryId = "marine_ocean", zoneId = "deep_ocean",
            defaultName = "Green Sea Turtle", scientificName = "Chelonia mydas",
            defaultDescription = "Ancient reef navigators resting gently near warm anemone shelves and seagrass lagoons.",
            conservationStatus = "Endangered", habitatLabel = "Kelp Lagoon", emoji = "🐢",
            patrolWaypoints = listOf(MapPoint(0.64f, 0.61f), MapPoint(0.78f, 0.63f), MapPoint(0.85f, 0.58f)),
            patrolSpeed = 0.04f, keywords = listOf("turtle", "sea turtle")
        ),
        ZooAnimal(
            id = "clownfish_01", categoryId = "marine_ocean", zoneId = "deep_ocean",
            defaultName = "Coral Reef School", scientificName = "Amphiprion ocellaris",
            defaultDescription = "Hundreds of shimmering orange, indigo, and golden reef species darting through living coral arches.",
            conservationStatus = "Protected Habitat", habitatLabel = "Anemone Garden", emoji = "🐠",
            patrolWaypoints = listOf(MapPoint(0.70f, 0.54f), MapPoint(0.79f, 0.52f), MapPoint(0.74f, 0.58f)),
            patrolSpeed = 0.11f, keywords = listOf("fish", "clownfish", "coral", "reef")
        ),
        // Arctic Tundra
        ZooAnimal(
            id = "polar_01", categoryId = "arctic_explorers", zoneId = "arctic_tundra",
            defaultName = "Polar Bear", scientificName = "Ursus maritimus",
            defaultDescription = "Powerful Arctic swimmers diving cleanly into deep glacial pools viewable from below the waterline.",
            conservationStatus = "Vulnerable", habitatLabel = "Glacier Bay", emoji = "🐻‍❄️",
            patrolWaypoints = listOf(MapPoint(0.15f, 0.79f), MapPoint(0.28f, 0.77f), MapPoint(0.32f, 0.85f), MapPoint(0.19f, 0.87f)),
            patrolSpeed = 0.06f, keywords = listOf("polar", "bear", "arctic")
        ),
        ZooAnimal(
            id = "penguin_01", categoryId = "arctic_explorers", zoneId = "arctic_tundra",
            defaultName = "Emperor Penguin", scientificName = "Aptenodytes forsteri",
            defaultDescription = "Playful tuxedoed colony tobogganing across crisp snowbanks and darting like rockets underwater.",
            conservationStatus = "Near Threatened", habitatLabel = "Iceberg Cove", emoji = "🐧",
            patrolWaypoints = listOf(MapPoint(0.32f, 0.80f), MapPoint(0.41f, 0.83f), MapPoint(0.36f, 0.88f)),
            patrolSpeed = 0.10f, keywords = listOf("penguin", "ice", "arctic")
        ),
        ZooAnimal(
            id = "fox_01", categoryId = "arctic_explorers", zoneId = "arctic_tundra",
            defaultName = "Snowy Arctic Fox", scientificName = "Vulpes lagopus",
            defaultDescription = "Agile tundra explorers sporting silky winter coats camouflaged against frosted boulder ridges.",
            conservationStatus = "Least Concern", habitatLabel = "Frost Ridge", emoji = "🦊",
            patrolWaypoints = listOf(MapPoint(0.18f, 0.88f), MapPoint(0.29f, 0.89f), MapPoint(0.24f, 0.82f)),
            patrolSpeed = 0.09f, keywords = listOf("fox", "snow", "arctic")
        ),
        // Reptile House
        ZooAnimal(
            id = "komodo_01", categoryId = "reptiles", zoneId = "reptile_house",
            defaultName = "Komodo Dragon", scientificName = "Varanus komodoensis",
            defaultDescription = "World's largest living lizard patrolling heated volcanic sands inside the amber glass conservatory.",
            conservationStatus = "Endangered", habitatLabel = "Ember Sands", emoji = "🦎",
            patrolWaypoints = listOf(MapPoint(0.59f, 0.81f), MapPoint(0.71f, 0.78f), MapPoint(0.76f, 0.86f), MapPoint(0.64f, 0.88f)),
            patrolSpeed = 0.05f, keywords = listOf("komodo", "dragon", "lizard", "reptile")
        ),
        ZooAnimal(
            id = "python_01", categoryId = "reptiles", zoneId = "reptile_house",
            defaultName = "Emerald Tree Boa", scientificName = "Corallus caninus",
            defaultDescription = "Jewel-green arboreal snakes coiled neatly across warm humid branches under golden skylight.",
            conservationStatus = "Least Concern", habitatLabel = "Canopy Terrarium", emoji = "🐍",
            patrolWaypoints = listOf(MapPoint(0.77f, 0.79f), MapPoint(0.86f, 0.82f), MapPoint(0.81f, 0.87f)),
            patrolSpeed = 0.03f, keywords = listOf("snake", "boa", "python", "reptile")
        ),
        ZooAnimal(
            id = "chameleon_01", categoryId = "reptiles", zoneId = "reptile_house",
            defaultName = "Panther Chameleon", scientificName = "Furcifer pardalis",
            defaultDescription = "Color-shifting masters balancing delicately with grasping feet inside the botanical mist atrium.",
            conservationStatus = "Least Concern", habitatLabel = "Mist Atrium", emoji = "🐸",
            patrolWaypoints = listOf(MapPoint(0.68f, 0.85f), MapPoint(0.75f, 0.89f), MapPoint(0.71f, 0.82f)),
            patrolSpeed = 0.04f, keywords = listOf("chameleon", "reptile")
        )
    )

    fun zoneById(id: String): ZooZone = zones.firstOrNull { it.id == id } ?: zones.first()
    fun categoryById(id: String): SpeciesCategory = categories.firstOrNull { it.id == id } ?: categories.first()
    fun animalById(id: String): ZooAnimal? = animals.firstOrNull { it.id == id }
    fun animalsInCategory(categoryId: String): List<ZooAnimal> = animals.filter { it.categoryId == categoryId }
    fun animalsInZone(zoneId: String): List<ZooAnimal> = animals.filter { it.zoneId == zoneId }
    fun categoriesInZone(zoneId: String): List<SpeciesCategory> = categories.filter { it.zoneId == zoneId }
}

fun formatSampleFare(cents: Long): String {
    val dollars = cents / 100
    val remainder = cents % 100
    return "$dollars.${remainder.toString().padStart(2, '0')}"
}
