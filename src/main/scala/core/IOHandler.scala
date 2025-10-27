package core

/**
 * Abstraction for I/O operations used by syscalls.
 * Decouples the core emulator from GUI/console implementation.
 */
trait IOHandler {
  /** Write text to output */
  def writeOutput(text: String): Unit

  /** Read an integer from input (blocking) */
  def readInt(): Int

  /** Read a single character from input (blocking) */
  def readChar(): Char

  /** Read a string from input (blocking), up to maxLength characters */
  def readString(maxLength: Int): String
}

/**
 * Simple implementation that uses stdin/stdout.
 * Useful for testing and CLI usage.
 */
class ConsoleIOHandler extends IOHandler {
  def writeOutput(text: String): Unit = print(text)

  def readInt(): Int = {
    print("> ")
    scala.io.StdIn.readInt()
  }

  def readChar(): Char = {
    print("> ")
    val line = scala.io.StdIn.readLine()
    if (line.nonEmpty) line.charAt(0) else 0.toChar
  }

  def readString(maxLength: Int): String = {
    print("> ")
    val line = scala.io.StdIn.readLine()
    line.take(maxLength - 1) // Leave room for null terminator
  }
}

/**
 * Null implementation for testing or headless execution.
 */
class NullIOHandler extends IOHandler {
  def writeOutput(text: String): Unit = ()
  def readInt(): Int = 0
  def readChar(): Char = 0.toChar
  def readString(maxLength: Int): String = ""
}
