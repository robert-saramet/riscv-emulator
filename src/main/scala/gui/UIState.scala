package gui

import config.Config.GUI.MemoryView._
import config.Config.GUI.StatusMessage._

/**
 * Immutable UI state for display settings and UI elements.
 * Separates UI concerns from execution logic.
 */
case class UIState(
  memoryScrollOffset: Int = 0,
  showDecimal: Boolean = false,
  showHelpOverlay: Boolean = false,
  lastPc: Int = 0,  // Track PC changes for auto-scroll
  statusMessage: Option[StatusMessage] = None
) {
  /** Toggle between decimal and hexadecimal display */
  def toggleDisplayMode(): UIState = copy(showDecimal = !showDecimal)

  /** Toggle help overlay visibility */
  def toggleHelpOverlay(): UIState = copy(showHelpOverlay = !showHelpOverlay)

  /** Scroll memory view by delta */
  def scrollMemory(delta: Int, maxOffset: Int = MAX_SCROLL_OFFSET): UIState = {
    val newOffset = math.max(0, math.min(maxOffset, memoryScrollOffset + delta))
    copy(memoryScrollOffset = newOffset)
  }

  /** Set memory scroll to specific offset */
  def setMemoryScroll(offset: Int): UIState = {
    copy(memoryScrollOffset = math.max(0, offset))
  }

  /** Update tracked PC */
  def updateTrackedPC(pc: Int): UIState = copy(lastPc = pc)

  /** Set a status message */
  def setStatus(message: String, frameCount: Int, durationFrames: Int = DEFAULT_DURATION_FRAMES): UIState = {
    copy(statusMessage = Some(StatusMessage(message, frameCount + durationFrames)))
  }

  /** Clear expired status messages */
  def clearExpiredStatus(currentFrame: Int): UIState = {
    statusMessage match {
      case Some(msg) if currentFrame >= msg.expireFrame =>
        copy(statusMessage = None)
      case _ => this
    }
  }

  /** Auto-scroll memory to follow PC */
  def autoScrollToPC(
    currentPc: Int,
    targetRow: Int,
    visibleRows: Int
  ): UIState = {
    if (currentPc != lastPc) {
      val pcWordIndex = currentPc / 4
      val currentPcRow = pcWordIndex - memoryScrollOffset

      val newOffset =
        if (currentPcRow > targetRow) {
          // PC moved beyond target row, scroll to keep it there
          math.max(0, math.min(MAX_SCROLL_OFFSET - visibleRows, pcWordIndex - targetRow))
        } else if (currentPcRow < 0) {
          // PC jumped above visible area, re-center
          math.max(0, pcWordIndex - targetRow)
        } else {
          memoryScrollOffset
        }

      copy(memoryScrollOffset = newOffset, lastPc = currentPc)
    } else {
      this
    }
  }

  /** Reset UI state */
  def reset(): UIState = UIState()
}

case class StatusMessage(text: String, expireFrame: Int)
