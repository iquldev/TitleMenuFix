package com.iquldev.titlemenufix.client.mixin

import com.iquldev.titlemenufix.client.widget.AnimatedFriendsButton
import com.iquldev.titlemenufix.client.widget.AnimatedSpriteButton
import com.iquldev.titlemenufix.config.TitleMenuFixConfigManager
import net.minecraft.client.gui.components.Renderable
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
import org.spongepowered.asm.mixin.Unique
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(TitleScreen::class)
abstract class TitleScreenMixin {
    @Shadow
    private var friends: FriendsButton? = null

    @Unique
    private val titleMenuFixButtons = mutableListOf<AbstractButton>()

    @Unique
    private var titleMenuFixBaseY: Int = 0

    @Unique
    private var lastHoveredBtn: AbstractButton? = null

    @Unique
    private var renderablesField: java.lang.reflect.Field? = null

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

        val removeWidget = Screen::class.java.getDeclaredMethod("removeWidget", GuiEventListener::class.java)
        removeWidget.isAccessible = true
        val addRendWidget = Screen::class.java.getDeclaredMethod("addRenderableWidget", GuiEventListener::class.java)
        addRendWidget.isAccessible = true

        val sprites = mutableListOf<AbstractWidget>()
        for (child in screen.children()) {
            if (child is SpriteIconButton || child is FriendsButton) {
                sprites.add(child as AbstractWidget)
            }
        }

        titleMenuFixButtons.clear()

        for (widget in sprites) {
            removeWidget.invoke(screen, widget)

            val si = widget as? SpriteIconButton ?: continue
            val msg = si.message

            val fullSpritePath = getSpriteField(si, "sprite")?.let { s ->
                try {
                    val sf = s::class.java.getMethod("enabled")
                    sf.invoke(s)?.toString()
                } catch (_: Exception) { null }
            } ?: ""

            val hide = when {
                widget is FriendsButton -> config.hideFriends
                "icon/language" in fullSpritePath -> config.hideLanguage
                "icon/accessibility" in fullSpritePath -> config.hideAccessibility
                else -> false
            }
            if (hide) {
                if (widget is FriendsButton) friends = null
                continue
            }

            val onPressField = Button::class.java.getDeclaredField("onPress")
            onPressField.isAccessible = true
            val onPress = onPressField.get(widget) as Button.OnPress

            val sw = (getSpriteField(si, "spriteWidth") as? Int) ?: 15
            val sh = (getSpriteField(si, "spriteHeight") as? Int) ?: 15
            val sox = (getSpriteField(si, "spriteOffsetX") as? Int) ?: 0
            val soy = (getSpriteField(si, "spriteOffsetY") as? Int) ?: 0
            val ws = (getSpriteField(si, "sprite") as? WidgetSprites)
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
                    val fb = AnimatedFriendsButton(
                        widget.width, onPress, widget.active,
                        sw, sh, sox, soy, ws
                    )
                    friends = fb
                    fb
                }
                else -> {
                    val sb = AnimatedSpriteButton(
                        widget.width, widget.height, msg,
                        sw, sh, sox, soy, ws, onPress,
                        tooltipComp,
                        Button.CreateNarration { Component.literal(msg.string) as MutableComponent },
                        false
                    )
                    if (tooltipComp != null) sb.setTooltip(Tooltip.create(tooltipComp))
                    sb
                }
            }
            addRendWidget.invoke(screen, nb)
            titleMenuFixButtons.add(nb)
        }

        val mainButtons = mutableListOf<AbstractButton>()
        for (child in screen.children()) {
            if (child is AbstractButton && child !is SpriteIconButton && child !is FriendsButton) {
                mainButtons.add(child)
            }
        }

        val isRealmsShifted = config.hideRealms || config.realmsGroupWithMultiplayer

        if (mainButtons.isNotEmpty()) {
            fun keyMatch(btn: AbstractButton, key: String): Boolean {
                return btn.message.string == Component.translatable(key).string
            }

            val realms = mainButtons.firstOrNull { keyMatch(it, "menu.online") }
            val multiplayer = mainButtons.firstOrNull { keyMatch(it, "menu.multiplayer") }
            val options = mainButtons.firstOrNull { keyMatch(it, "menu.options") }
            val quit = mainButtons.firstOrNull { keyMatch(it, "menu.quit") }

            if (config.hideRealms && realms != null) {
                removeWidget.invoke(screen, realms)
                options?.y -= 24
                quit?.y -= 24
            } else if (config.realmsGroupWithMultiplayer && multiplayer != null && realms != null) {
                removeWidget.invoke(screen, multiplayer)
                removeWidget.invoke(screen, realms)

                val onPressField = Button::class.java.getDeclaredField("onPress")
                onPressField.isAccessible = true
                val mpOnPress = onPressField.get(multiplayer) as Button.OnPress
                val realmsOnPress = onPressField.get(realms) as Button.OnPress

                val btnWidth = 98; val btnHeight = 20; val gap = 4
                val groupTotal = btnWidth * 2 + gap
                val groupX = screen.width / 2 - groupTotal / 2

                val mpBtn = Button.builder(multiplayer.message, mpOnPress)
                    .bounds(groupX, multiplayer.y, btnWidth, btnHeight).build()
                mpBtn.active = multiplayer.active
                addRendWidget.invoke(screen, mpBtn)

                val realmsBtn = Button.builder(realms.message, realmsOnPress)
                    .bounds(groupX + btnWidth + gap, multiplayer.y, btnWidth, btnHeight).build()
                realmsBtn.active = realms.active
                addRendWidget.invoke(screen, realmsBtn)

                options?.y -= 24
                quit?.y -= 24
            }
        }

        if (titleMenuFixButtons.isNotEmpty()) {
            titleMenuFixBaseY = (screen.height / 4 + 96) + (if (isRealmsShifted) 0 else 24)
            
            val rowSpacing = 4
            val collapsedTotal = titleMenuFixButtons.size * 20 + (titleMenuFixButtons.size - 1) * rowSpacing
            var startX = screen.width / 2 - collapsedTotal / 2
            for (btn in titleMenuFixButtons) {
                btn.x = startX
                btn.y = titleMenuFixBaseY
                startX += 20 + rowSpacing
            }
        }
    }

    @Inject(method = ["extractRenderState"], at = [At("HEAD")])
    private fun onBeforeRender(graphics: net.minecraft.client.gui.GuiGraphicsExtractor,
                               mouseX: Int, mouseY: Int, a: Float, ci: CallbackInfo) {
        val screen = this as Screen
        if (titleMenuFixButtons.isEmpty()) return

        val rowSpacing = 4

        val collapsedTotal = titleMenuFixButtons.size * 20 + (titleMenuFixButtons.size - 1) * rowSpacing
        var posX = screen.width / 2 - collapsedTotal / 2

        for (btn in titleMenuFixButtons) {
            btn.x = posX
            btn.y = titleMenuFixBaseY
            posX += 20 + rowSpacing
        }

        if (TitleMenuFixConfigManager.config.disableAnimation) {
            for (btn in titleMenuFixButtons) {
                btn.active = true
                btn.alpha = 1f
                animStateOf(btn)?.reset()
            }
            lastHoveredBtn = null
            return
        }

        val hoveredBtn = pickHoveredButton(mouseX, mouseY)

        if (hoveredBtn != null) {
            for (btn in titleMenuFixButtons) {
                val state = animStateOf(btn)
                btn.active = true
                if (btn == hoveredBtn) {
                    if (state != null) { state.hoverLock = true; state.targetAlpha = 1f }
                } else {
                    if (state != null) { state.hoverLock = false; state.targetAlpha = 0.3f }
                }
            }
            if (hoveredBtn != lastHoveredBtn) {
                val renderables = getRenderables(screen)
                if (renderables != null) {
                    val idx = renderables.indexOf(hoveredBtn)
                    if (idx >= 0 && idx < renderables.size - 1) {
                        renderables.removeAt(idx)
                        renderables.add(hoveredBtn)
                    }
                }
            }
            lastHoveredBtn = hoveredBtn
        } else {
            for (btn in titleMenuFixButtons) {
                btn.active = true
                val state = animStateOf(btn)
                if (state != null) { state.hoverLock = false; state.targetAlpha = 1f }
            }
            lastHoveredBtn = null
        }

        for (btn in titleMenuFixButtons) {
            val state = animStateOf(btn)
            state?.update(a * 1.5f)
            btn.alpha = state?.currentAlpha ?: 1f
        }
    }

    @Suppress("UNCHECKED_CAST")
    @Unique
    private fun getRenderables(screen: Screen): MutableList<Renderable>? {
        try {
            if (renderablesField == null) {
                val f = Screen::class.java.getDeclaredField("renderables")
                f.isAccessible = true
                renderablesField = f
            }
            return renderablesField!!.get(screen) as? MutableList<Renderable>
        } catch (_: Exception) { return null }
    }

    @Unique
    private fun animStateOf(btn: AbstractButton): com.iquldev.titlemenufix.client.widget.AnimatedButtonState? {
        return when (btn) {
            is AnimatedSpriteButton -> btn.animState
            is AnimatedFriendsButton -> btn.animState
            else -> null
        }
    }

    @Unique
    private fun pickHoveredButton(mouseX: Int, mouseY: Int): AbstractButton? {
        val rowSpacing = 4
        val collapsedTotal = titleMenuFixButtons.size * 20 + (titleMenuFixButtons.size - 1) * rowSpacing
        val screen = this as Screen
        val baseX = screen.width / 2 - collapsedTotal / 2

        var x = baseX
        for (btn in titleMenuFixButtons) {
            if (mouseY >= btn.y && mouseY < btn.y + btn.height && mouseX >= x && mouseX < x + 20) {
                return btn
            }
            x += 20 + rowSpacing
        }
        return null
    }
}