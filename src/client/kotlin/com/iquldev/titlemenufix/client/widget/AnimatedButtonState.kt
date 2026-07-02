package com.iquldev.titlemenufix.client.widget

import net.minecraft.client.gui.ActiveTextCollector
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.util.Util
import kotlin.math.exp

class AnimatedButtonState(
    val collapsedWidth: Int,
    expandedWidth: Int,
    private val expandRate: Float = 6f
) {
    var expandedWidth: Int = expandedWidth.coerceAtLeast(collapsedWidth)

    var progress: Float = 0f
        private set
    var hoverLock: Boolean = false
    var currentWidth: Int = collapsedWidth
        private set
    var currentAlpha: Float = 1f
        private set
    var targetAlpha: Float = 1f

    private var lastUpdateMs: Long = -1L

    fun update(a: Float) {
        val now = Util.getMillis()
        if (lastUpdateMs < 0L) {
            lastUpdateMs = now
            return
        }
        val dt = ((now - lastUpdateMs) / 1000f).coerceAtMost(0.05f)
        lastUpdateMs = now
        if (dt <= 0f) return

        val target = if (hoverLock) 1f else 0f
        val lerpFactor = 1f - exp(-expandRate * dt)
        progress += (target - progress) * lerpFactor
        if (progress < 0.001f) progress = 0f
        if (progress > 0.999f) progress = 1f
        currentWidth = (collapsedWidth + (expandedWidth - collapsedWidth) * progress).toInt()

        val alphaFactor = 1f - exp(-6f * dt)
        currentAlpha += (targetAlpha - currentAlpha) * alphaFactor
        if (currentAlpha < 0.01f) currentAlpha = 0f
        if (currentAlpha > 0.99f) currentAlpha = 1f
    }

    fun snap() {
        val target = if (hoverLock) 1f else 0f
        progress = target
        currentWidth = if (hoverLock) expandedWidth else collapsedWidth
        currentAlpha = targetAlpha
    }

    fun reset() {
        hoverLock = false
        progress = 0f
        currentWidth = collapsedWidth
        targetAlpha = 1f
        currentAlpha = 1f
    }

    fun checkHover(widgetX: Int, widgetY: Int, widgetHeight: Int, mouseX: Int, mouseY: Int) {
        hoverLock = mouseX >= widgetX && mouseY >= widgetY
                && mouseX < widgetX + expandedWidth && mouseY < widgetY + widgetHeight
    }

    fun renderText(graphics: GuiGraphicsExtractor, textCollector: ActiveTextCollector,
                   message: Component, textStartX: Int, textEndX: Int, top: Int, bottom: Int) {
        if (progress <= 0.01f) return
        val textCenterX = (textStartX + textEndX) / 2
        val animParams = textCollector.defaultParameters().withOpacity(progress)
        textCollector.acceptScrolling(message, textCenterX, textStartX, textEndX, top, bottom, animParams)
    }
}
