package config

/**
 * Centralized configuration for all constants in the emulator.
 *
 * Modify values here instead of hunting through the codebase.
 */
object Config {

  /** Memory configuration */
  object Memory {
    /** Total memory size in bytes (must be divisible by 4) */
    val SIZE_BYTES = 4096

    /** Total memory size in words (32-bit) */
    val SIZE_WORDS = SIZE_BYTES / 4

    /** Maximum length for string reads */
    val MAX_STRING_LENGTH = 1024

    /** Memory section boundaries (in bytes) */
    object Sections {
      val TEXT_START = 0x0000
      val TEXT_END = 0x03FF

      val DATA_START = 0x0400
      val DATA_END = 0x07FF

      val HEAP_START = 0x0800
      val HEAP_END = 0x0BFF

      val STACK_START = 0x0C00
      val STACK_END = 0x0FFF
    }

    /** Memory section colors for visualization */
    object SectionColors {
      val TEXT = 0xff2d4a5a   // Blueish - Instructions
      val DATA = 0xff4a3d2d   // Reddish - Static data
      val HEAP = 0xff4a2d4a   // Purpleish - Dynamic alloc
      val STACK = 0xff3d4a2d  // Greenish - Stack
    }
  }

  /** GUI configuration */
  object GUI {
    /** Default program to load on startup */
    val DEFAULT_PROGRAM = "examples/fib_print.asm"

    /** Color scheme for the entire GUI */
    val colorScheme = gui.ColorScheme(
      background = 0xff1a1a1a,
      panel = 0xff2a2a2a,
      text = 0xffe0e0e0,
      highlight = 0xffffd700,
      button = 0xff3a3a3a,
      buttonHover = 0xff4a4a4a,
      sourceReg = 0xff4a9eff,
      destReg = 0xff00ff7f
    )

    /** Additional colors not in ColorScheme */
    val BREAKPOINT_COLOR = 0xffff0000
    val STACK_POINTER_COLOR = 0xffffaa00

    /** Execution timing */
    object Execution {
      /** Frames between auto-steps in run mode */
      val FRAMES_PER_STEP = 30
    }

    /** Status message configuration */
    object StatusMessage {
      /** Default duration in frames (180 frames ≈ 3 seconds at 60fps) */
      val DEFAULT_DURATION_FRAMES = 180

      /** Duration for error messages in frames */
      val ERROR_DURATION_FRAMES = 300
    }

    /** Memory view configuration */
    object MemoryView {
      /** Number of visible rows in memory view */
      val VISIBLE_ROWS = 20

      /** Target row for auto-scroll (PC will be kept at this row) */
      val AUTO_SCROLL_TARGET_ROW = (VISIBLE_ROWS * 2) / 3

      /** Maximum scroll offset (in words) */
      val MAX_SCROLL_OFFSET = 1020
    }

    /** Console configuration */
    object Console {
      /** Maximum number of characters in console buffer */
      val MAX_BUFFER_SIZE = 50000

      /** Cursor blink rate in frames */
      val CURSOR_BLINK_FRAMES = 30
    }

    /** Window size as fraction of display */
    object Window {
      val WIDTH_FRACTION = 0.85f
      val HEIGHT_FRACTION = 0.75f
    }
  }
}
