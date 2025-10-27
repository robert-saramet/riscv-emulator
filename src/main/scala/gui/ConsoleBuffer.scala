package gui

import scala.collection.mutable.StringBuilder
import config.Config.GUI.Console._

/**
 * Global console buffer for output and input capture.
 *
 * Thread-safe singleton that manages:
 * - Output buffer for program console output (print syscalls)
 * - Input buffer for interactive input capture (read syscalls)
 *
 * Note: Uses mutable state for GUI integration with Processing.
 */
object ConsoleBuffer {
  private val buffer = new StringBuilder()
  private val inputBuffer = new StringBuilder()

  def write(text: String): Unit = synchronized {
    buffer.append(text)
    // Keep buffer bounded
    if (buffer.length > MAX_BUFFER_SIZE) {
      buffer.delete(0, buffer.length - MAX_BUFFER_SIZE)
    }
  }

  def writeLine(text: String): Unit = {
    write(text + "\n")
  }

  def getText: String = synchronized {
    buffer.toString()
  }

  def clear(): Unit = synchronized {
    buffer.clear()
  }

  // Input buffer methods
  def getInputBuffer: String = synchronized {
    inputBuffer.toString()
  }

  def appendInput(char: Char): Unit = synchronized {
    inputBuffer.append(char)
  }

  def deleteLastInputChar(): Unit = synchronized {
    if (inputBuffer.nonEmpty) {
      inputBuffer.deleteCharAt(inputBuffer.length - 1)
    }
  }

  def clearInputBuffer(): Unit = synchronized {
    inputBuffer.clear()
  }

  def submitInput(): String = synchronized {
    val input = inputBuffer.toString()
    inputBuffer.clear()
    input
  }
}
