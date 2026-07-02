package com.iquldev.titlemenufix.client.widget

import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.SpriteIconButton
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.TextAlignment
import net.minecraft.network.chat.Component

class TextRenderingSpriteIconButton(
    width: Int,
    height: Int,
    message: Component,
    private val mySpriteWidth: Int,
    private val mySpriteHeight: Int,
    private val mySpriteOffsetX: Int,
    private val mySpriteOffsetY: Int,
    sprite: WidgetSprites,
    onPress: Button.OnPress,
    tooltip: Component?,
    narration: Button.CreateNarration?,
    switchToLoadingAfterPress: Boolean,
    val hidden: Boolean = false
) : SpriteIconButton.CenteredIcon(
    width, height, message, mySpriteWidth, mySpriteHeight,
    mySpriteOffsetX, mySpriteOffsetY, sprite, onPress,
    tooltip, narration, switchToLoadingAfterPress
) {
    override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        if (hidden) return
        if (extractLoadingStateIfLoading(graphics)) return

        extractDefaultSprite(graphics)

        val iconPadding = 4
        val iconX = x + iconPadding + mySpriteOffsetX
        val iconY = y + (height - mySpriteHeight) / 2 + mySpriteOffsetY
        extractSprite(graphics, iconX, iconY)

        val textStartX = iconX + mySpriteWidth + iconPadding
        val availableWidth = width - (textStartX - x) - iconPadding
        val textCenterX = textStartX + availableWidth / 2
        val textCenterY = y + height / 2

        val textCollector = graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE)
        textCollector.acceptScrolling(message, textCenterX, textStartX, textStartX + availableWidth, y, y + height)
    }
}
