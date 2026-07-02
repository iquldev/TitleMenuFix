package com.iquldev.titlemenufix.config

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.io.FileReader
import java.io.FileWriter

object TitleMenuFixConfigManager {
    private val LOGGER = LoggerFactory.getLogger("TitleMenuFixConfig")
    private val GSON = GsonBuilder().setPrettyPrinting().create()
    private val CONFIG_PATH = FabricLoader.getInstance().configDir.resolve("titlemenufix.json")

    @Volatile
    var config: TitleMenuFixConfig = TitleMenuFixConfig()
        private set

    fun load() {
        try {
            if (CONFIG_PATH.toFile().exists()) {
                FileReader(CONFIG_PATH.toFile()).use { reader ->
                    val type = object : TypeToken<TitleMenuFixConfig>() {}.type
                    config = GSON.fromJson(reader, type) ?: TitleMenuFixConfig()
                }
            } else {
                config = TitleMenuFixConfig()
                save()
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to load config, using defaults", e)
            config = TitleMenuFixConfig()
        }
    }

    fun save() {
        try {
            CONFIG_PATH.parent.toFile().mkdirs()
            FileWriter(CONFIG_PATH.toFile()).use { writer ->
                GSON.toJson(config, writer)
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to save config", e)
        }
    }

    fun update(newConfig: TitleMenuFixConfig) {
        config = newConfig
        save()
    }
}
