import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

def MATERIAL_DEFS = [
    [
        id: 32000,
        name: 'just_obsidian',
        forms: ['ingot', 'liquid'],
        color: 0x2596be,
        flags: ['generate_plate', 'generate_rod', 'generate_gear', 'decomposition_by_centrifuging'],
        components: [
            [material: 'obsidian', amount: 1],
            [material: 'darmstadtium', amount: 1]
        ],
        cable: [670, 12, 10],
        tool: [3.0d, 2.0d, 500, 3, 1.2d, 67]
    ],
    [
        id: 32001,
        name: 'certificate',
        forms: ['ingot', 'liquid'],
        color: 0xAB8D55,
        flags: ['generate_plate', 'generate_rod', 'generate_gear', 'generate_frame'],
        components: [
            [material: 'obsidian', amount: 1],
            [material: 'darmstadtium', amount: 1]
        ],
        cable: [128, 12, 10],
        tool: [3.0d, 2.0d, 500, 3, 1.2d, 67]
    ]
]

def toDisplayName = { String snakeCase ->
    snakeCase.split('_')
            .findAll { !it.isEmpty() }
            .collect { it.substring(0, 1).toUpperCase() + it.substring(1) }
            .join(' ')
}

def syncMaterialLangEntries = { List<Map> materials ->
    Path langPath = Paths.get('groovy', 'assets', 'saggreg', 'lang', 'en_us.lang')
    if (!Files.exists(langPath.parent)) {
        Files.createDirectories(langPath.parent)
    }

    List<String> existingLines = Files.exists(langPath)
            ? Files.readAllLines(langPath, StandardCharsets.UTF_8)
            : []

    Map<String, String> materialEntries = [:]
    existingLines.each { String line ->
        if (!line || line.startsWith('#') || !line.contains('=')) {
            return
        }
        int splitIndex = line.indexOf('=')
        String key = line.substring(0, splitIndex)
        String value = line.substring(splitIndex + 1)
        if (key.startsWith('saggreg.material.')) {
            materialEntries[key] = value
        }
    }

    materials.each { Map mat ->
        String key = "saggreg.material.${mat.name}"
        materialEntries[key] = toDisplayName(mat.name as String)
    }

    List<String> outLines = existingLines.findAll { String line ->
        !line.startsWith('saggreg.material.')
    }

    materialEntries.keySet().toList().sort().each { String key ->
        outLines << "${key}=${materialEntries[key]}"
    }

    Files.write(langPath, outLines, StandardCharsets.UTF_8)
}

def buildMaterial = { Map mat ->
    def builder = materialBuilder(mat.id as int, mat.name as String)

    (mat.forms ?: []).each { String form ->
        builder."${form}"()
    }

    if (mat.color != null) {
        builder.color(mat.color as int)
    }

    if (mat.flags) {
        builder.flags(*((mat.flags as List).collect { it as String }))
    }

    if (mat.components) {
        def componentStacks = (mat.components as List).collect { Map part ->
            material(part.material as String) * (part.amount as int)
        }
        builder.components(*componentStacks)
    }

    if (mat.cable) {
        builder.cableProperties(*(mat.cable as List))
    }

    if (mat.tool) {
        List t = mat.tool as List
        def tool = toolBuilder(t[0] as double, t[1] as double, t[2] as int, t[3] as int)
                .attackSpeed(t[4] as double)
                .durabilityMultiplier(t[5] as int)
        builder.toolStats(tool)
    }

    builder.build()
}

mods.gregtech.materialEvent {
    MATERIAL_DEFS.each(buildMaterial)
}

syncMaterialLangEntries(MATERIAL_DEFS)