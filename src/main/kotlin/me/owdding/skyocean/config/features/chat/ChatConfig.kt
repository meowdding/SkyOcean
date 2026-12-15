package me.owdding.skyocean.config.features.chat

import com.teamresourceful.resourcefulconfigkt.api.CategoryKt
import me.owdding.skyocean.config.defaultEnabledMessage
import me.owdding.skyocean.features.chat.ConfigChatPrefix
import me.owdding.skyocean.utils.Utils.unaryPlus
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI

object ChatConfig : CategoryKt("chat") {
    override val name = Translated("skyocean.config.chat")
    override val baseTranslation: String = name.translation

    var enableProfileInChat by defaultEnabledMessage(
        boolean(true) {
            translation = "profile_in_chat"
        },
        { +"skyocean.config.chat.profile_in_chat.warning" },
        "profile_in_chat",
        predicate = { LocationAPI.isOnSkyBlock },
    )

    var whiteNonMessage by boolean(false) {
        searchTerms += "non"
        translation = "white_non_message"
    }

    var piggyRepairHelper by boolean(true) {
        translation = "piggy_repair_helper"
    }

    var replyBoop by boolean(true) {
        translation = "reply_boop"
    }

    var hideBlazetekkMessages by boolean(false) {
        translation = "hide_blazetekk"
    }

    init {
        separator {
            title = "stylized_chat_prefixes.title"
        }
    }

    var enableStylizedChatPrefixes by boolean(false) {
        searchTerms += ConfigChatPrefix.searchTerms
        translation = "stylized_chat_prefixes"
    }

    var allowedStylizedChatPrefixes by select(*ConfigChatPrefix.default.toTypedArray()) {
        searchTerms += ConfigChatPrefix.searchTerms
        translation = "allowed_stylized_chat_prefixes"
    }

    init {
        separator {
            title = "bridge_formatter.title"
        }
    }

    var enableBridgeFormatter by boolean(false) {
        translation = "bridge_formatter"
    }

    var bridgeFormatterIgn by string("") {
        translation = "bridge_formatter_ign"
    }

    var bridgeFormatterStylizedChatPrefix by boolean(false) {
        translation = "bridge_formatter_stylized_chat_prefix"
    }

    init {
        separator {
            title = "sack_notification"
        }
    }

    var enableSackNotification by boolean(true) {
        translation = "sack_notification"
    }

    var sackNotificationItems by strings("Glossy Gemstone") {
        translation = "sack_notification_items"
    }

    init {
        // Allow for Text replacement config options as well probably
        separator {
            title = "text_modification"
        }
    }

    var markdownChat by boolean(false) {
        searchTerms += "md"
        translation = "markdown_chat"
    }

    var allowUnderscoreItalic by boolean(false) {
        translation = "markdown_chat.underscore_italic"
    }
}
