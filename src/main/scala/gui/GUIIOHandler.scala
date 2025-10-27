package gui

import core.IOHandler

/**
 * IOHandler implementation for the GUI.
 * Writes output to ConsoleBuffer and handles input via GUI state.
 *
 * Note: This implementation doesn't actually perform blocking reads,
 * since input is handled asynchronously by the GUI. The read methods
 * are not called directly - instead, the GUI detects waitingForInput
 * and handles input collection separately.
 */
class GUIIOHandler extends IOHandler {
  def writeOutput(text: String): Unit = {
    ConsoleBuffer.write(text)
  }

  // These are not used in GUI mode - input is handled via CPU state
  def readInt(): Int = {
    throw new UnsupportedOperationException("GUI input is handled asynchronously via CPU.waitingForInput")
  }

  def readChar(): Char = {
    throw new UnsupportedOperationException("GUI input is handled asynchronously via CPU.waitingForInput")
  }

  def readString(maxLength: Int): String = {
    throw new UnsupportedOperationException("GUI input is handled asynchronously via CPU.waitingForInput")
  }
}
