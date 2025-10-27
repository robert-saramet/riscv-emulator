package gui

/**
 * Named constants for keyboard keyCodes not exposed by Processing.
 *
 * Processing provides `key` (the character) and `keyCode` (the raw code),
 * but doesn't expose named constants for special keys like ENTER, BACKSPACE, etc.
 */
object KeyCode {
  val ENTER = 10
  val RETURN = 13
  val BACKSPACE = 8

  /** First printable ASCII character (space) */
  val PRINTABLE_START = 32

  /** Last printable ASCII character (tilde) */
  val PRINTABLE_END = 127

  def isPrintable(code: Char): Boolean = {
    code >= PRINTABLE_START && code < PRINTABLE_END
  }
}
