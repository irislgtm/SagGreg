def toPascalCase = { String snakeCase ->
    snakeCase.split('_')
            .findAll { !it.isEmpty() }
            .collect { it.substring(0, 1).toUpperCase() + it.substring(1) }
            .join('')
}

def oreDust = { String materialName ->
    ore("dust${toPascalCase(materialName)}")
}

def metaDust = { String materialName ->
    metaitem("dust${toPascalCase(materialName)}")
}

def registerMixerRecipe = { Map recipe ->
    def builder = mods.gregtech.mixer.recipeBuilder()

    (recipe.inputs as List).each { String input ->
        builder.inputs(oreDust(input))
    }

    builder.outputs(metaDust(recipe.output as String) * ((recipe.outputCount ?: 1) as int))
            .duration((recipe.duration ?: 200) as int)
            .EUt((recipe.eut ?: 120) as int)
            .buildAndRegister()
}

def MIXER_RECIPES = [
    [
        inputs: ['obsidian', 'darmstadtium'],
        output: 'just_obsidian',
        outputCount: 2,
        duration: 200,
        eut: 510
    ]
]

MIXER_RECIPES.each(registerMixerRecipe)
