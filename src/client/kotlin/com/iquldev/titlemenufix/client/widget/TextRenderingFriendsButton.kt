package com.iquldev.titlemenufix.client.widget

import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.FriendsButton
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.TextAlignment
import net.minecraft.network.chat.Component

class TextRenderingFriendsButton(
    width: Int,
    onPress: Button.OnPress,
    friendsAvailable: Boolean,
    private val mySpriteWidth: Int,
    private val mySpriteHeight: Int,
    private val mySpriteOffsetX: Int,
    private val mySpriteOffsetY: Int,
    sprite: WidgetSprites,
    val hidden: Boolean = false
) : FriendsButton(width, onPress, friendsAvailable) {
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

    override fun isActive(): Boolean = if (hidden) false else super.isActive()
}
