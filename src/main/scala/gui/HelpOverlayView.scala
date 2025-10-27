package gui

import processing.core._
import PConstants._

case class ShortcutSection(title: String, shortcuts: List[Shortcut])
case class Shortcut(key: String, description: String)

class HelpOverlayView(val p: PApplet, val colors: ColorScheme) extends DrawingHelpers {

  val sections = List(
    ShortcutSection("Execution", List(Shortcut("S", "Step forward"), Shortcut("B", "Step backward"), Shortcut("R", "Run / Stop"))),
    ShortcutSection("Display", List(Shortcut("D", "Toggle decimal/hex"), Shortcut("H", "Toggle this help"))),
    ShortcutSection(
      "Mouse",
      List(
        Shortcut("Click address", "Jump to location"),
        Shortcut("Click address (left)", "Toggle breakpoint"),
        Shortcut("Scroll in memory", "Navigate memory")
      )
    ),
    ShortcutSection("Buttons", List(Shortcut("LOAD", "Load .hex or .asm file"), Shortcut("RESET", "Reload current program")))
  )

  def draw(layout: Layout, width: Int, height: Int): Unit = {
    // Semi-transparent backdrop
    drawRect(0, 0, width, height, colors.background, alpha = 220)

    // Help panel dimensions
    val panelW = width * 0.6f
    val panelH = height * 0.75f
    val panelX = (width - panelW) / 2
    val panelY = (height - panelH) / 2

    // Panel background with border
    drawRect(panelX, panelY, panelW, panelH, colors.panel, cornerRadius = layout.cornerRadius)
    p.stroke(colors.highlight)
    p.strokeWeight(2)
    p.noFill()
    p.rect(panelX, panelY, panelW, panelH, layout.cornerRadius)

    // Title
    val titleSize = layout.fontSize * 1.8f
    drawText("Keyboard Shortcuts", width / 2, panelY + layout.padding * 2, titleSize, colors.highlight, (CENTER, TOP))

    // Content area
    val contentY = panelY + layout.padding * 2 + titleSize + layout.padding * 2
    val columnWidth = panelW / 2
    val lineHeight = layout.fontSize * 1.6f

    // Draw sections in two columns
    var leftY = contentY
    var rightY = contentY

    sections.zipWithIndex.foreach { case (section, idx) =>
      val isLeftColumn = idx % 2 == 0
      val x = if (isLeftColumn) panelX + layout.padding * 2 else panelX + columnWidth + layout.padding
      val y = if (isLeftColumn) leftY else rightY

      val sectionHeight = drawSection(section, x, y, columnWidth - layout.padding * 3, layout, lineHeight)

      if (isLeftColumn) leftY = y + sectionHeight
      else rightY = y + sectionHeight
    }

    // Footer
    drawText("Press Space or H to toggle this menu", width / 2, panelY + panelH - layout.padding * 1.5f,
             layout.fontSize * 0.85f, colors.text, (CENTER, BOTTOM), alpha = 150)
  }

  private def drawSection(section: ShortcutSection, x: Float, y: Float, maxWidth: Float, layout: Layout, lineHeight: Float): Float = {
    var currentY = y

    // Section title
    drawText(section.title, x, currentY, layout.fontSize * 1.1f, colors.highlight, (LEFT, TOP))
    currentY += lineHeight

    // Shortcuts
    section.shortcuts.foreach { shortcut =>
      // Key
      drawText(shortcut.key, x, currentY, layout.fontSize * 0.85f, colors.text, (LEFT, TOP))

      // Description
      drawText(shortcut.description, x + maxWidth * 0.45f, currentY, layout.fontSize * 0.85f, colors.text, (LEFT, TOP), alpha = 180)

      currentY += lineHeight * 0.85f
    }

    currentY += lineHeight * 0.5f // Extra spacing after section
    currentY - y // Return total height
  }
}
