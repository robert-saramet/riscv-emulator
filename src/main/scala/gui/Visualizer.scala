package gui

import processing.core._
import core._
import config.Config.GUI._
import config.Config.GUI.Execution._
import config.Config.GUI.StatusMessage._
import config.Config.GUI.Window._

import java.io.File
import scala.util.{Failure, Success}

object Visualizer {
  var initialProgramFile: String = _
}

/**
 * Interactive Processing-based GUI for RISC-V emulator.
 *
 * Features:
 * - Step-by-step execution with history
 * - Register and memory visualization
 * - Breakpoint support
 * - Console I/O for syscalls
 * - Live assembly/hex program loading
 */
class Visualizer extends PApplet {
  // Controllers
  var execution: ExecutionController = _
  var ui: UIState = _
  var debug: DebugState = _

  // Program tracking
  var currentProgramFile: String = _
  var currentProgramName: String = _

  // I/O handler for syscalls
  val ioHandler = new GUIIOHandler()

  // View components
  var registerView: RegisterView = _
  var memoryView: MemoryView = _
  var helpOverlayView: HelpOverlayView = _
  var consoleView: ConsoleView = _

  // UI elements (still need these for Processing)
  var buttons: Vector[Button] = Vector.empty

  val colors = colorScheme

  def formatValue(value: Int): String = {
    if (ui.showDecimal) f"$value%d"
    else f"0x$value%08X"
  }

  def formatAddress(addr: Int): String = {
    if (ui.showDecimal) f"$addr%d:"
    else f"0x$addr%04X:"
  }

  override def settings(): Unit = {
    size((displayWidth * WIDTH_FRACTION).toInt, (displayHeight * HEIGHT_FRACTION).toInt)
    pixelDensity(displayDensity())
  }

  override def setup(): Unit = {
    surface.setResizable(true)
    surface.setTitle("RISC-V Graphical Emulator")

    registerView = new RegisterView(this, colors)
    memoryView = new MemoryView(this, colors)
    helpOverlayView = new HelpOverlayView(this, colors)
    consoleView = new ConsoleView(this, colors)

    // Initialize with empty state first
    resetState(Memory())

    // Load the initial program
    loadProgram(Visualizer.initialProgramFile)
  }

  /** Centralized program loading - handles success/failure and status messages */
  def loadProgram(filePath: String): Unit = {
    Loader.fromFile(filePath) match {
      case Success(memory) =>
        currentProgramFile = filePath
        currentProgramName = new File(filePath).getName
        resetState(memory)
        ui = ui.setStatus(s"Loaded: $currentProgramName", frameCount)

      case Failure(exception) =>
        ui = ui.setStatus(s"Error: ${exception.getMessage}", frameCount, ERROR_DURATION_FRAMES)
    }
  }

  def resetState(memory: Memory): Unit = {
    val cpu = CPU(memory = memory, ioHandler = ioHandler)
    execution = ExecutionController(cpu)
    ui = UIState()
    debug = DebugState()
    ConsoleBuffer.clear()
    ConsoleBuffer.clearInputBuffer()
  }

  override def draw(): Unit = {
    background(colors.background)

    val layout = Layout(width * 0.01f, width * 0.016f, width, height)
    initializeButtons(layout)

    registerView.draw(execution.cpu, layout, formatValue)
    registerView.drawPC(execution.cpu, layout, formatValue)
    drawButtons(layout)

    // Auto-scroll memory view to follow PC
    ui = ui.autoScrollToPC(execution.cpu.pc, layout.memoryAutoScrollTargetRow, layout.memoryVisibleRows)

    val stackPointer = execution.cpu.readReg(Register.SP)
    memoryView.draw(execution.cpu, layout, ui.memoryScrollOffset, formatValue, formatAddress, debug.breakpoints, stackPointer)

    // Draw console panel
    val console = layout.console
    consoleView.draw(layout, console.x, console.y, console.w, console.h, execution.cpu.isWaitingForInput, frameCount, currentProgramName)

    // Draw status message if present
    ui.statusMessage.foreach { msg =>
      if (frameCount < msg.expireFrame) {
        val bannerHeight = layout.fontSize * 2f
        val bannerY = layout.padding * 0.5f

        // Semi-transparent background
        fill(colors.panel, 200)
        noStroke()
        rect(width * 0.25f, bannerY, width * 0.5f, bannerHeight, layout.fontSize * 0.3f)

        // Message text
        textSize(layout.fontSize * 0.9f)
        textAlign(PConstants.CENTER, PConstants.CENTER)
        fill(colors.text)
        text(msg.text, width / 2, bannerY + bannerHeight / 2)
      }
    }
    ui = ui.clearExpiredStatus(frameCount)

    // Execute step if running
    if (execution.isRunning && frameCount % FRAMES_PER_STEP == 0) {
      execution = execution.stepForward()

      // Check for pause conditions
      val (newExec, pauseReason) = execution.handlePause(debug.breakpoints)
      execution = newExec

      pauseReason.foreach {
        case PauseReason.Halted =>
          ui = ui.setStatus("Program halted (exit syscall)", frameCount)
        case PauseReason.WaitingForInput =>
          ui = ui.setStatus("Waiting for input...", frameCount)
        case PauseReason.Breakpoint =>
          ui = ui.setStatus("Hit breakpoint", frameCount)
      }
    }

    // Draw help overlay on top of everything
    if (ui.showHelpOverlay) {
      helpOverlayView.draw(layout, width, height)
    }
  }

  def initializeButtons(layout: Layout): Unit = {
    val ctrl = layout.controls
    buttons = Vector(
      Button(ctrl.buttonX(0), ctrl.y, ctrl.buttonW, ctrl.buttonH, "BACK", () => stepBackward(), enabled = () => execution.canStepBackward),
      Button(ctrl.buttonX(1), ctrl.y, ctrl.buttonW, ctrl.buttonH, "STEP", () => stepForward()),
      Button(ctrl.buttonX(2), ctrl.y, ctrl.buttonW, ctrl.buttonH, if (execution.isRunning) "STOP" else "RUN", () => toggleRunning()),
      Button(ctrl.buttonX(3), ctrl.y, ctrl.buttonW, ctrl.buttonH, "RESET", () => loadProgram(currentProgramFile)),
      Button(ctrl.buttonX(4), ctrl.y, ctrl.buttonW, ctrl.buttonH, "LOAD", () => loadProgramFromFile()),
      Button(ctrl.buttonX(5), ctrl.y, ctrl.buttonW, ctrl.buttonH, if (ui.showDecimal) "HEX" else "DEC", () => toggleDisplayMode())
    )
  }

  def drawButtons(layout: Layout): Unit = {
    buttons.foreach(_.draw(this, colors, layout.fontSize))
  }

  override def mouseMoved(): Unit = {
    buttons.foreach(button => button.setHovered(button.contains(mouseX, mouseY)))
  }

  override def mousePressed(): Unit = {
    // Check for button clicks first
    val buttonClicked = buttons.find(_.contains(mouseX, mouseY))
    if (buttonClicked.isDefined) {
      buttonClicked.get.onClick()
      return
    }

    // Check for clickable address clicks (section headers)
    val addressClicked = memoryView.clickableAddresses.find(_.contains(mouseX, mouseY))
    if (addressClicked.isDefined) {
      ui = ui.setMemoryScroll(addressClicked.get.addr / 4)
      return
    }

    // Check for breakpoint toggles
    val breakpointToggled = memoryView.clickableBreakpoints.find(_.contains(mouseX, mouseY))
    if (breakpointToggled.isDefined) {
      debug = debug.toggleBreakpoint(breakpointToggled.get.addr)
      return
    }
  }

  override def mouseWheel(event: processing.event.MouseEvent): Unit = {
    val layout = Layout(width * 0.01f, width * 0.016f, width, height)
    val mem = layout.mem

    // Check if mouse is over memory panel
    if (
      mouseX >= mem.x && mouseX <= mem.x + mem.w &&
      mouseY >= mem.y && mouseY <= mem.y + mem.h
    ) {
      ui = ui.scrollMemory(event.getCount)
    }
  }

  override def keyPressed(): Unit = {
    // If waiting for input, handle input capture
    if (execution.cpu.isWaitingForInput) {
      if (keyCode == KeyCode.ENTER || keyCode == KeyCode.RETURN) {
        submitInput()
      } else if (keyCode == KeyCode.BACKSPACE) {
        ConsoleBuffer.deleteLastInputChar()
      } else if (KeyCode.isPrintable(key)) {
        ConsoleBuffer.appendInput(key)
      }
      return
    }

    // Normal keyboard shortcuts when not waiting for input
    key match {
      case 's' | 'S'       => stepForward()
      case 'b' | 'B'       => stepBackward()
      case 'r' | 'R'       => toggleRunning()
      case 'd' | 'D'       => toggleDisplayMode()
      case ' ' | 'h' | 'H' => toggleHelpOverlay()
      case _               => // Do nothing
    }
  }

  // Command methods
  def stepForward(): Unit = {
    execution = execution.stepForward()
  }

  def stepBackward(): Unit = {
    execution = execution.stepBackward()
  }

  def toggleRunning(): Unit = {
    execution = execution.toggleRunning()
  }

  def toggleDisplayMode(): Unit = {
    ui = ui.toggleDisplayMode()
  }

  def toggleHelpOverlay(): Unit = {
    ui = ui.toggleHelpOverlay()
  }

  def submitInput(): Unit = {
    val input = ConsoleBuffer.submitInput()

    InputController.submitInput(execution.cpu, input) match {
      case InputController.InputAccepted(updatedCpu) =>
        execution = execution.resumeFromInput(updatedCpu)

      case InputController.InputRejected(reason) =>
        ui = ui.setStatus(reason, frameCount)
    }
  }

  def loadProgramFromFile(): Unit = {
    selectInput("Select a .hex or .asm file to load", "fileSelected")
  }

  def fileSelected(selection: File): Unit = {
    if (selection != null) {
      loadProgram(selection.getAbsolutePath)
    }
  }
}
