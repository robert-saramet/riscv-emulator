package gui

import processing.core._
import PConstants._

/**
 * Shared drawing utilities for all views.
 * Provides a consistent abstraction over Processing primitives.
 */
trait DrawingHelpers {
  val p: PApplet
  val colors: ColorScheme

  /** Draw text with alignment and alpha */
  def drawText(
    text: String,
    x: Float,
    y: Float,
    size: Float,
    textColor: Int,
    align: (Int, Int) = (LEFT, TOP),
    alpha: Int = 255
  ): Unit = {
    p.textSize(size)
    p.textAlign(align._1, align._2)
    p.fill(p.color(textColor, alpha))
    p.text(text, x, y)
  }

  /** Draw a filled rectangle */
  def drawRect(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    fillColor: Int,
    alpha: Int = 255,
    cornerRadius: Float = 0
  ): Unit = {
    p.fill(p.color(fillColor, alpha))
    p.noStroke()
    if (cornerRadius > 0) p.rect(x, y, w, h, cornerRadius)
    else p.rect(x, y, w, h)
  }

  /** Draw a line */
  def drawLine(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    strokeColor: Int,
    weight: Float = 1,
    alpha: Int = 255
  ): Unit = {
    p.stroke(p.color(strokeColor, alpha))
    p.strokeWeight(weight)
    p.line(x1, y1, x2, y2)
  }

  /** Draw clickable text with hover effect */
  def drawClickableText(
    text: String,
    x: Float,
    y: Float,
    size: Float,
    baseColor: Int,
    hoverColor: Int,
    isHovered: Boolean,
    align: (Int, Int) = (LEFT, CENTER)
  ): Unit = {
    val color = if (isHovered) hoverColor else baseColor
    drawText(text, x, y, size, color, align)

    if (isHovered) {
      val lineY = y + size * 0.5f
      val textWidth = p.textWidth(text)
      drawLine(x, lineY, x + textWidth, lineY, hoverColor)
    }
  }

  /** Draw centered text */
  def drawCenteredText(
    text: String,
    centerX: Float,
    centerY: Float,
    size: Float,
    textColor: Int,
    alpha: Int = 255
  ): Unit = {
    drawText(text, centerX, centerY, size, textColor, (CENTER, CENTER), alpha)
  }

  /** Draw a panel background with rounded corners */
  def drawPanel(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    cornerRadius: Float = 0
  ): Unit = {
    drawRect(x, y, w, h, colors.panel, cornerRadius = cornerRadius)
  }
}
