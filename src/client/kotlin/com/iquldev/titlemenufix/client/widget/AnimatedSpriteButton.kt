package com.iquldev.titlemenufix.client.widget

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.SpriteIconButton
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.network.chat.Component

class AnimatedSpriteButton(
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
) : SpriteIconButton.CenteredIcon(
    width, height, message, mySpriteWidth, mySpriteHeight,
    mySpriteOffsetX, mySpriteOffsetY, sprite, onPress,
    tooltip, narration, switchToLoadingAfterPress
) {
    private val collapsedWidth: Int = 20

    val animState = AnimatedButtonState(
        collapsedWidth,
        collapsedWidth + 6 + mySpriteWidth + 4 + Minecraft.getInstance().font.width(message) + 4
    )

    override fun getWidth(): Int = animState.currentWidth

    override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
        return isActive() && mouseX >= x && mouseY >= y
                && mouseX < x + animState.collapsedWidth && mouseY < y + height
    }

    override fun extractContents(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        if (extractLoadingStateIfLoading(graphics)) return

        extractDefaultSprite(graphics)

        val currentW = getWidth()
        val progress = animState.progress

        val collapsedCenterX = mySpriteOffsetX + x + collapsedWidth / 2 - mySpriteWidth / 2
        val expandedLeftX = mySpriteOffsetX + x + 4
        val iconX = (collapsedCenterX + (expandedLeftX - collapsedCenterX) * progress).toInt()
        val iconY = mySpriteOffsetY + y + height / 2 - mySpriteHeight / 2
        extractSprite(graphics, iconX, iconY)

        if (progress > 0.01f) {
            val textStartX = x + 4 + mySpriteWidth + 4
            val textEndX = x + currentW - 4
            if (textEndX > textStartX) {
                val textCollector = graphics.textRendererForWidget(
                    this, GuiGraphicsExtractor.HoveredTextEffects.NONE
                )
                animState.renderText(graphics, textCollector, message, textStartX, textEndX, y, y + height)
            }
        }
    }
}
