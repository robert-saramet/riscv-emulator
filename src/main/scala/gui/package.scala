/**
 * Interactive GUI for the RISC-V emulator, built with Processing.
 *
 * Architecture follows MVC with immutable state controllers:
 *
 * '''Controllers:'''
 * - [[ExecutionController]]: CPU execution, stepping, history
 * - [[UIState]]: Display settings, memory scroll, status messages
 * - [[DebugState]]: Breakpoint management
 * - [[InputController]]: Console input handling
 *
 * '''Views:'''
 * - [[RegisterView]]: Register grid with highlighting
 * - [[MemoryView]]: Memory view with sections, breakpoints, indicators
 * - [[ConsoleView]]: Console I/O panel with program name
 * - [[HelpOverlayView]]: Keyboard shortcut help
 *
 * '''Main:'''
 * - [[Visualizer]]: Main PApplet that orchestrates all views and controllers
 *
 * All controllers use immutable case classes for state management,
 * making the GUI predictable and easy to reason about.
 */
package object gui {}
