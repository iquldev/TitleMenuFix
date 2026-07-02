package com.iquldev.titlemenufix.client.mixin

import com.iquldev.titlemenufix.client.widget.TextRenderingFriendsButton
import com.iquldev.titlemenufix.client.widget.TextRenderingSpriteIconButton
import com.iquldev.titlemenufix.config.TitleMenuFixConfigManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.FriendsButton
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.resources.Identifier
import net.minecraft.client.gui.components.SpriteIconButton
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(TitleScreen::class)
abstract class TitleScreenMixin {
    @Shadow
    private var friends: FriendsButton? = null

    private fun getSpriteField(btn: SpriteIconButton, name: String): Any? {
        return try {
            val f = SpriteIconButton::class.java.getDeclaredField(name)
            f.isAccessible = true
            f.get(btn)
        } catch (_: Exception) { null }
    }

    @Inject(method = ["init"], at = [At("RETURN")])
    private fun onInitReturn(ci: CallbackInfo) {
        val screen = this as Screen
        val config = TitleMenuFixConfigManager.config

        val sprites = mutableListOf<AbstractWidget>()
        for (child in screen.children()) {
            if (child is SpriteIconButton || child is FriendsButton) {
                sprites.add(child as AbstractWidget)
            }
        }
        if (sprites.isEmpty()) return

        val removeWidget = Screen::class.java.getDeclaredMethod("removeWidget", GuiEventListener::class.java)
        removeWidget.isAccessible = true
        val addRendWidget = Screen::class.java.getDeclaredMethod("addRenderableWidget", GuiEventListener::class.java)
        addRendWidget.isAccessible = true

        val font = Minecraft.getInstance().font
        val newButtons = mutableListOf<AbstractButton>()

        for (widget in sprites) {
            removeWidget.invoke(screen, widget)

            val msg = widget.message
            val spritePath = getSpriteField(widget as SpriteIconButton, "enabledSprite")?.toString() ?: ""
            val fullSpritePath = getSpriteField(widget, "sprite")?.let { s ->
                try {
                    val sf = s::class.java.getMethod("enabled")
                    sf.invoke(s)?.toString()
                } catch (_: Exception) { null }
            } ?: ""

            val hideAll = config.hideAllButtons
            val hide = when {
                hideAll -> true
                "icon/friends" in (fullSpritePath + spritePath) -> config.hideFriends
                "icon/language" in (fullSpritePath + spritePath) -> config.hideLanguage
                "icon/accessibility" in (fullSpritePath + spritePath) -> config.hideAccessibility
                else -> false
            }
            if (hide) {
                if (widget is FriendsButton) friends = null
                continue
            }

            val onPressField = Button::class.java.getDeclaredField("onPress")
            onPressField.isAccessible = true
            val onPress = onPressField.get(widget) as Button.OnPress

            val sw = (getSpriteField(widget, "spriteWidth") as? Int) ?: 15
            val sh = (getSpriteField(widget, "spriteHeight") as? Int) ?: 15
            val sox = (getSpriteField(widget, "spriteOffsetX") as? Int) ?: 0
            val soy = (getSpriteField(widget, "spriteOffsetY") as? Int) ?: 0
            val ws = (getSpriteField(widget, "sprite") as? WidgetSprites)
                ?: WidgetSprites(Identifier.withDefaultNamespace("icon/empty"))

            val tooltipComp = try {
                val tooltipField = AbstractWidget::class.java.getDeclaredField("tooltip")
                tooltipField.isAccessible = true
                val t = tooltipField.get(widget) as? Tooltip
                t?.let {
                    val msgField = Tooltip::class.java.getDeclaredField("message")
                    msgField.isAccessible = true
                    msgField.get(it) as? Component
                }
            } catch (_: Exception) { null }

            val nb: AbstractButton = when {
                widget is FriendsButton -> {
                    val fb = TextRenderingFriendsButton(
                        widget.width, onPress, widget.active,
                        sw, sh, sox, soy, ws, false
                    )
                    friends = fb
                    fb
                }
                else -> {
                    val sb = TextRenderingSpriteIconButton(
                        widget.width, widget.height, msg,
                        sw, sh, sox, soy, ws, onPress,
                        tooltipComp,
                        Button.CreateNarration { Component.literal(msg.string) as MutableComponent },
                        false, false
                    )
                    if (tooltipComp != null) sb.setTooltip(Tooltip.create(tooltipComp))
                    sb
                }
            }
            addRendWidget.invoke(screen, nb)
            newButtons.add(nb)
        }

        if (newButtons.isEmpty()) return

        val rowSpacing = 4
        val maxPerRow = 3
        val rows = mutableListOf<MutableList<AbstractButton>>()

        var currentRow = mutableListOf<AbstractButton>()
        for (btn in newButtons) {
            if (currentRow.size >= maxPerRow) {
                rows.add(currentRow)
                currentRow = mutableListOf()
            }
            currentRow.add(btn)
        }
        if (currentRow.isNotEmpty()) rows.add(currentRow)

        val origIconBase = sprites.minOf { it.y }
        val rowHeight = 20

        for ((rowIndex, row) in rows.withIndex()) {
            val rowTotalWidth = row.sumOf { btn ->
                4 + 15 + 4 + font.width(btn.message) + 4
            } + (row.size - 1) * rowSpacing
            var startX = screen.width / 2 - rowTotalWidth / 2
            for (btn in row) {
                val btnWidth = 4 + 15 + 4 + font.width(btn.message) + 4
                btn.setWidth(btnWidth)
                btn.x = startX
                btn.y = origIconBase + rowIndex * (rowHeight + rowSpacing)
                startX += btnWidth + rowSpacing
            }
        }

        if (rows.size > 1) {
            val shift = (rows.size - 1) * (rowHeight + rowSpacing)
            val iconRowBottom = origIconBase + rowHeight
            for (child in screen.children()) {
                val w = child as? AbstractWidget ?: continue
                if (w in newButtons) continue
                if (w.y >= iconRowBottom) {
                    w.y += shift
                }
            }
        }
    }
}
