package gui

import processing.core._
import PConstants._
import config.Config.GUI.Console._

/**
 * Renders the console panel showing program output and input.
 *
 * Features:
 * - Scrolling console output (auto-scrolls to bottom)
 * - Current program name display
 * - Interactive input prompt with blinking cursor
 * - Multi-line text display with proper wrapping
 */
class ConsoleView(val p: PApplet, val colors: ColorScheme) extends DrawingHelpers {

  def draw(layout: Layout, consoleX: Float, consoleY: Float, consoleW: Float, consoleH: Float, waitingForInput: Boolean = false, frameCount: Int = 0, programName: String = ""): Unit = {
    // Panel background
    drawPanel(consoleX, consoleY, consoleW, consoleH, layout.cornerRadius)

    // Title
    drawText("Console", consoleX + layout.padding, consoleY + layout.padding, layout.fontSize * 1.5f, colors.text)

    // Program name (right-aligned)
    if (programName.nonEmpty) {
      drawText(s"[$programName]", consoleX + consoleW - layout.padding, consoleY + layout.padding, layout.fontSize * 0.9f, colors.text, (RIGHT, TOP), alpha = 180)
    }

    // Console content
    val text = ConsoleBuffer.getText
    val contentY = consoleY + layout.padding + layout.titleHeight
    val contentHeight = consoleH - layout.titleHeight - layout.padding * 2
    val lineHeight = layout.fontSize * 1.2f
    val maxVisibleLines = (contentHeight / lineHeight).toInt

    if (text.isEmpty && !waitingForInput) {
      // If no output yet, show hint
      p.fill(colors.text, 100)
      p.textAlign(CENTER, CENTER)
      p.textSize(layout.fontSize * 0.8f)
      p.text("Console output will appear here", consoleX + consoleW / 2, consoleY + consoleH / 2)
    } else {
      // Split by newlines - Processing's text() doesn't handle \n, so we must split manually
      val allLines = text.split("\\n")

      // Auto-scroll to show the most recent lines
      val startLine = math.max(0, allLines.length - maxVisibleLines)
      val visibleLines = allLines.slice(startLine, allLines.length)

      p.textSize(layout.fontSize * 0.85f)
      p.textAlign(LEFT, TOP)
      p.fill(colors.text)

      visibleLines.zipWithIndex.foreach { case (line, idx) =>
        val y = contentY + idx * lineHeight
        p.text(line, consoleX + layout.padding * 1.5f, y)
      }

      // Show input prompt if waiting for input
      if (waitingForInput) {
        val inputY = contentY + visibleLines.length * lineHeight
        val inputBuffer = ConsoleBuffer.getInputBuffer

        // Draw prompt with blinking cursor
        val showCursor = (frameCount / CURSOR_BLINK_FRAMES) % 2 == 0
        val cursor = if (showCursor) "_" else ""
        p.fill(colors.highlight)
        p.text("> " + inputBuffer + cursor, consoleX + layout.padding * 1.5f, inputY)
      }
    }
  }
}
