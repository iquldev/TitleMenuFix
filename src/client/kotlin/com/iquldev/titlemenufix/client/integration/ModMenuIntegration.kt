package com.iquldev.titlemenufix.client.integration

import com.iquldev.titlemenufix.config.TitleMenuFixConfigManager
import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class ModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
        return ConfigScreenFactory { parent -> createConfigScreen(parent) }
    }

    private fun createConfigScreen(parent: Screen): Screen {
        return YetAnotherConfigLib.createBuilder()
            .title(Component.literal("Title Menu Fix Config"))
            .category(
                ConfigCategory.createBuilder()
                    .name(Component.literal("General"))
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide All Buttons"))
                            .description(
                                OptionDescription.of(
                                    Component.literal("Completely hide the icon button row on the title screen.")
                                )
                            )
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideAllButtons },
                                { v -> TitleMenuFixConfigManager.update(TitleMenuFixConfigManager.config.copy(hideAllButtons = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Friends Button"))
                            .description(
                                OptionDescription.of(
                                    Component.literal("Hide the friends button.")
                                )
                            )
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideFriends },
                                { v -> TitleMenuFixConfigManager.update(TitleMenuFixConfigManager.config.copy(hideFriends = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Language Button"))
                            .description(
                                OptionDescription.of(
                                    Component.literal("Hide the language button.")
                                )
                            )
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideLanguage },
                                { v -> TitleMenuFixConfigManager.update(TitleMenuFixConfigManager.config.copy(hideLanguage = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Accessibility Button"))
                            .description(
                                OptionDescription.of(
                                    Component.literal("Hide the accessibility button.")
                                )
                            )
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideAccessibility },
                                { v -> TitleMenuFixConfigManager.update(TitleMenuFixConfigManager.config.copy(hideAccessibility = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .build()
            )
            .build()
            .generateScreen(parent)
    }
}
