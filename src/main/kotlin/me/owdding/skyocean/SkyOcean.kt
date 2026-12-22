package me.owdding.skyocean

import com.mojang.serialization.Codec
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen
import com.teamresourceful.resourcefulconfig.api.loader.Configurator
import me.owdding.ktmodules.AutoCollect
import me.owdding.ktmodules.Module
import me.owdding.lib.compat.RemoteConfig
import me.owdding.lib.compat.meowdding.MeowddingConfigTranslationChecker
import me.owdding.lib.events.FinishRepoLoadingEvent
import me.owdding.lib.overlays.EditOverlaysScreen
import me.owdding.lib.utils.MeowddingUpdateChecker
import me.owdding.lib.utils.mod.MeowddingMod
import me.owdding.lib.utils.unsafeCast
import me.owdding.repo.RemoteRepo
import me.owdding.skyocean.config.Config
import me.owdding.skyocean.events.RegisterSkyOceanCommandEvent
import me.owdding.skyocean.generated.SkyOceanApiDebug
import me.owdding.skyocean.generated.SkyOceanCodecs
import me.owdding.skyocean.generated.SkyOceanDevModules
import me.owdding.skyocean.generated.SkyOceanLateInitModules
import me.owdding.skyocean.generated.SkyOceanModules
import me.owdding.skyocean.generated.SkyOceanPreInitModules
import me.owdding.skyocean.helpers.MixinHelper
import me.owdding.skyocean.utils.LateInitLoader
import me.owdding.skyocean.utils.chat.ChatUtils.sendWithPrefix
import me.owdding.skyocean.utils.debug.DebugBuilder
import me.owdding.skyocean.utils.debug.RegisterSkyOceanDebugEvent
import me.owdding.skyocean.utils.debugToggle
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.core.HolderLookup
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import tech.thatgravyboat.repolib.api.RepoAPI
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.repo.RepoEvent
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.Text.send
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.hover
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.url
import kotlin.jvm.optionals.getOrNull
import kotlin.reflect.KType

@Module
object SkyOcean : MeowddingMod("skyocean") {

    private var meowddingRepo: Boolean = false
    private var apiRepo: Boolean = false
    private var alreadyRepoInit: Boolean = false

    //~ if >= 26.3 'createLookup' -> 'createWorldLookup'
    val registryLookup: HolderLookup.Provider by lazy { VanillaRegistries.createWorldLookup() }
    val DATAGEN_SELF by lazy { FabricLoader.getInstance().getModContainer("skyocean-datagen").getOrNull() }
    val SBAPI by lazy { FabricLoader.getInstance().getModContainer(SkyBlockAPI.MOD_ID).get() }
    const val DISCORD = "https://meowdd.ing/discord"

    init {
        SkyOceanPreInitModules.init {
            SkyBlockAPI.eventBus.register(it)
        }
    }

    val configurator = Configurator("skyocean")
    val config = Config.register(configurator)

    private val devModules by debugToggle("dev_modules", "Forces loading dev modules even when not in dev env. Needs a restart to work")

    override fun onInitializeClient() {
        MixinHelper.isStarted = true
        if (!McClient.isDev) RemoteConfig.lockConfig(Config.register(configurator), "https://remote-configs.owdding.me/skyocean.json", SELF)
        MeowddingUpdateChecker("dIczrQAR", SELF, ::sendUpdateMessage)

        registerEvents(SkyOceanModules.collected)

        if (devModules || McClient.isDev) {
            registerEvents(SkyOceanDevModules.collected)
        }

        apiRepo = RepoAPI.isInitialized()
        meowddingRepo = RemoteRepo.isInitialized()

        MeowddingConfigTranslationChecker.addModToWarn(MOD_ID)

        onRepoReady()
    }

    @Subscription
    context(_: RepoEvent.Status)
    private fun repoReady() {
        apiRepo = true
        onRepoReady()
    }

    @Subscription
    context(_: FinishRepoLoadingEvent)
    private fun repoReady() {
        meowddingRepo = true
        onRepoReady()
    }

    fun onRepoReady() {
        if (!apiRepo || !meowddingRepo) return
        SkyOceanLateInitModules.collected.forEach {
            if (!alreadyRepoInit) SkyBlockAPI.eventBus.register(it)
            if (it is LateInitLoader) {
                it.load()
            }
        }
        alreadyRepoInit = true
    }

    fun sendUpdateMessage(link: String, current: String, new: String) {
        fun MutableComponent.withLink() = this.apply {
            this.url = link
            this.hover = Text.of(link).withColor(TextColor.GRAY)
        }

        McClient.runNextTick {
            Text.of().send()
            Text.join(
                "New version found! (",
                Text.of(current, TextColor.RED),
                Text.of(" -> ", TextColor.GRAY),
                Text.of(new, TextColor.GREEN),
                ")",
            ).withLink().sendWithPrefix()
            Text.of("Click to download.").withLink().sendWithPrefix()
            Text.of().send()
        }
    }

    @Subscription
    private fun onSkyOceanCommand(event: RegisterSkyOceanCommandEvent) {
        event.registerWithCallback("version") {
            Text.of("Version: $VERSION").withColor(TextColor.GRAY).sendWithPrefix()
        }

        event.registerWithCallback("discord") {
            Text.of("Join the Meowdding Discord!").apply {
                this.url = DISCORD
                this.hover = Text.of(DISCORD).withColor(TextColor.GRAY)
            }.sendWithPrefix()
        }

        event.registerWithCallback("overlays") {
            McClient.setScreenAsync { EditOverlaysScreen(MOD_ID) }
        }

        event.registerBaseCallback {
            McClient.setScreenAsync { ResourcefulConfigScreen.getFactory("skyocean").apply(null) }
        }
    }


    @Subscription
    private fun registerDebugs(event: RegisterSkyOceanDebugEvent) {
        SkyOceanApiDebug.collected.forEach {
            val debug = it.annotations.filterIsInstance<ApiDebug>().first()
            val name = debug.name
            val commandName = debug.commandName.takeUnless(String::isEmpty) ?: name.lowercase().replace(" ", "_")

            event.oceanRegister(name, commandName) {
                it.invoke(this)
            }
        }
    }

    override fun <T : Any> getCodec(type: KType): Codec<T> = SkyOceanCodecs.getCodec(type).unsafeCast()
    //? if < 26.4
    //@Deprecated("unused") override fun <T : Any> getCodec(clazz: Class<T>): Codec<T> = SkyOceanCodecs.getCodec(clazz).unsafeCast()

    fun minecraft(path: String): Identifier = Identifier.withDefaultNamespace(path)
    fun olympus(path: String): Identifier = Identifier.fromNamespaceAndPath("olympus", path)

    @ApiDebug("General Info", commandName = "general")
    internal fun debug(builder: DebugBuilder) = with(builder) {
        field("Version", VERSION)
        field("Modules Loaded", SkyOceanModules.collected.size)
        field("Meowdding Repo", meowddingRepo)
        field("Api Repo", apiRepo)
    }
}

@AutoCollect
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
internal annotation class ApiDebug(
    val name: String,
    val commandName: String = "",
)

@AutoCollect("DevModules")
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS)
internal annotation class DevModule
