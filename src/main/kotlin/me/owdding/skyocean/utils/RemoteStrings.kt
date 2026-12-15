package me.owdding.skyocean.utils

import me.owdding.ktmodules.Module
import me.owdding.lib.utils.MeowddingLogger
import me.owdding.lib.utils.MeowddingLogger.Companion.featureLogger
import me.owdding.lib.utils.strings.BaseRemoteStrings
import me.owdding.lib.utils.strings.CompletedDelegate
import me.owdding.skyocean.SkyOcean

@Module
object RemoteStrings : BaseRemoteStrings("skyocean/strings.json"), MeowddingLogger by SkyOcean.featureLogger() {
    override fun onRegister(delegate: CompletedDelegate<*>) {
        debug("Registering ${delegate.key}")
    }
}
