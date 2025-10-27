package gui

import config.Config.GUI.MemoryView._

/**
 * Calculates layout dimensions for all GUI panels.
 *
 * Dynamically computes positions and sizes for:
 * - Register panel (left side)
 * - Memory panel (right side)
 * - Console panel (bottom)
 * - Control buttons (inside register panel)
 *
 * All dimensions scale with window size.
 */
case class Layout(padding: Float, fontSize: Float, width: Int, height: Int) {
  val gapBetweenPanels: Float = padding
  val memPanelWidth: Float = width * 0.25f
  val regPanelWidth: Float = width - padding * 2 - gapBetweenPanels - memPanelWidth
  val consoleHeight: Float = height * 0.2f
  val mainPanelsHeight: Float = height - padding * 3 - consoleHeight
  val panelHeight: Float = mainPanelsHeight * 1f // Keep original name for compatibility
  val titleHeight: Float = fontSize * 3
  val controlAreaHeight: Float = fontSize * 6
  val cornerRadius: Float = fontSize * 0.3f

  // Memory view constants
  val memoryVisibleRows: Int = VISIBLE_ROWS
  val memoryAutoScrollTargetRow: Int = AUTO_SCROLL_TARGET_ROW

  case class RegPanel() {
    val x: Float = padding
    val y: Float = padding
    val w: Float = regPanelWidth
    val h: Float = panelHeight

    val gridX: Float = x + padding
    val gridY: Float = y + padding + titleHeight
    val availableWidth: Float = w - padding * 2
    val availableHeight: Float = h - titleHeight - padding * 2 - controlAreaHeight
    val cellW: Float = (availableWidth - padding * 7) / 8
    val cellH: Float = (availableHeight - padding * 3) / 4

    def cellPosition(index: Int): (Float, Float) = {
      val col = index % 8
      val row = index / 8
      (gridX + col * (cellW + padding), gridY + row * (cellH + padding))
    }
  }

  case class MemPanel() {
    val x: Float = padding + regPanelWidth + gapBetweenPanels
    val y: Float = padding
    val w: Float = memPanelWidth
    val h: Float = panelHeight
  }

  case class Controls() {
    val y: Float = padding + panelHeight - padding - fontSize * 2.5f
    val buttonW: Float = width * 0.08f
    val buttonH: Float = fontSize * 2f
    val spacing: Float = padding * 0.6f
    val totalWidth: Float = buttonW * 6 + spacing * 5
    val startX: Float = padding + regPanelWidth - padding - totalWidth

    def buttonX(index: Int): Float = startX + index * (buttonW + spacing)
  }

  case class Console() {
    val x: Float = padding
    val y: Float = padding * 2 + panelHeight
    val w: Float = width - padding * 2
    val h: Float = consoleHeight
  }

  val reg = RegPanel()
  val mem = MemPanel()
  val controls = Controls()
  val console = Console()
}
