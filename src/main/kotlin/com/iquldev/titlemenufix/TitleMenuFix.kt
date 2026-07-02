package com.iquldev.titlemenufix

import com.iquldev.titlemenufix.config.TitleMenuFixConfigManager
import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier

object TitleMenuFix : ModInitializer {
    const val MOD_ID: String = "titlemenufix"

    override fun onInitialize() {
        TitleMenuFixConfigManager.load()
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)
}
