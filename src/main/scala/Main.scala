import processing.core._
import gui.Visualizer
import config.Config.GUI._

/**
 * Entry point for the RISC-V emulator GUI.
 * Launches Processing with the Visualizer applet.
 */
object Main {
  def main(args: Array[String]): Unit = {
    val programFile = if (args.length > 0) args(0) else DEFAULT_PROGRAM
    Visualizer.initialProgramFile = programFile

    PApplet.main("gui.Visualizer")
  }
}
