package me.owdding.skyocean.utils.suggestions

import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import me.owdding.skyocean.utils.Utils.sanitizeForCommandInput
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
//~ if >= 26.4 'SharedSuggestionProvider as SuggestionContext' -> 'suggestions.SuggestionContext'
import net.minecraft.commands.suggestions.SuggestionContext

interface SkyOceanSuggestionProvider : SuggestionProvider<FabricClientCommandSource> {

    fun suggest(builder: SuggestionsBuilder, name: String) {
        val filtered = name.sanitizeForCommandInput()
        if (SuggestionContext.matchesSubStr(builder.remaining.lowercase(), filtered.lowercase())) {
            builder.suggest(filtered)
        }
    }

}
