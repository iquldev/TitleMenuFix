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
                    .name(Component.literal("Icon Buttons"))
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Friends Button"))
                            .description(OptionDescription.of(
                                Component.literal("Hide the friends button.")))
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideFriends },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(hideFriends = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Language Button"))
                            .description(OptionDescription.of(
                                Component.literal("Hide the language button.")))
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideLanguage },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(hideLanguage = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Accessibility Button"))
                            .description(OptionDescription.of(
                                Component.literal("Hide the accessibility button.")))
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideAccessibility },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(hideAccessibility = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Disable Hover Animation"))
                            .description(OptionDescription.of(
                                Component.literal("Disable the hover expand animation. Buttons remain as small icons without text expansion.")))
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.disableAnimation },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(disableAnimation = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .build()
            )
            .category(
                ConfigCategory.createBuilder()
                    .name(Component.literal("Realms"))
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Hide Realms Button"))
                            .description(OptionDescription.of(
                                Component.literal("Completely remove the Realms button from the title screen.")))
                            .binding(
                                false,
                                { TitleMenuFixConfigManager.config.hideRealms },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(hideRealms = v)) }
                            )
                            .controller(TickBoxControllerBuilder::create)
                            .build()
                    )
                    .option(
                        Option.createBuilder<Boolean>()
                            .name(Component.literal("Group Realms with Multiplayer"))
                            .description(OptionDescription.of(
                                Component.literal("Place the Realms button on the same row as Multiplayer.")))
                            .binding(
                                true,
                                { TitleMenuFixConfigManager.config.realmsGroupWithMultiplayer },
                                { v -> TitleMenuFixConfigManager.update(
                                    TitleMenuFixConfigManager.config.copy(realmsGroupWithMultiplayer = v)) }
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
