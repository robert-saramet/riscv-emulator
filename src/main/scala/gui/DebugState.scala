package gui

/**
 * Manages debugging state like breakpoints.
 * Immutable for easier testing and reasoning.
 */
case class DebugState(
  breakpoints: Set[Int] = Set.empty
) {
  /** Toggle a breakpoint at an address */
  def toggleBreakpoint(address: Int): DebugState = {
    if (breakpoints.contains(address)) {
      copy(breakpoints = breakpoints - address)
    } else {
      copy(breakpoints = breakpoints + address)
    }
  }

  /** Add a breakpoint */
  def addBreakpoint(address: Int): DebugState = {
    copy(breakpoints = breakpoints + address)
  }

  /** Remove a breakpoint */
  def removeBreakpoint(address: Int): DebugState = {
    copy(breakpoints = breakpoints - address)
  }

  /** Clear all breakpoints */
  def clearAll(): DebugState = copy(breakpoints = Set.empty)

  /** Check if an address has a breakpoint */
  def hasBreakpoint(address: Int): Boolean = breakpoints.contains(address)
}
