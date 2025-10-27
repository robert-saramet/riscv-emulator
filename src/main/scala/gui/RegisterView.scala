package gui

import processing.core._
import PConstants._
import core._

/**
 * Renders the register file view with 32 RISC-V registers.
 *
 * Displays registers in an 8x4 grid showing:
 * - ABI name (zero, ra, sp, a0, etc.)
 * - Register number (x0-x31)
 * - Current value (hex or decimal)
 * - Highlighting for source/destination registers of current instruction
 */
class RegisterView(val p: PApplet, val colors: ColorScheme) extends DrawingHelpers {

  case class RegisterCell(num: Int, value: Int, highlight: RegisterHighlight) {
    def draw(x: Float, y: Float, w: Float, h: Float, fontSize: Float, formatValue: Int => String): Unit = {
      // Background and border
      highlight(p, colors)
      p.rect(x, y, w, h, fontSize * 0.2f)

      // Register name (ABI name)
      val nameAlpha = if (num == 0) 100 else 255
      val abiName = core.Register.name(num)
      drawText(abiName, x + w * 0.05f, y + h * 0.1f, fontSize * 0.8f, colors.text, (LEFT, TOP), alpha = nameAlpha)

      // Register number (x notation)
      drawText(f"x$num%d", x + w * 0.95f, y + h * 0.1f, fontSize * 0.6f, colors.text, (RIGHT, TOP), alpha = nameAlpha)

      // Register value
      drawText(formatValue(value), x + w * 0.05f, y + h * 0.9f, fontSize * 0.7f, colors.text, (LEFT, BOTTOM))
    }
  }

  def draw(
      cpu: CPU,
      layout: Layout,
      formatValue: Int => String
  ): Unit = {
    val reg = layout.reg

    // Panel background
    p.fill(colors.panel)
    p.noStroke()
    p.rect(reg.x, reg.y, reg.w, reg.h, layout.cornerRadius)

    // Title
    drawText("Registers", reg.x + layout.padding, reg.y + layout.padding, layout.fontSize * 1.5f, colors.text)

    // Get current instruction for highlighting
    val currentInstr = Decoder.decode(cpu.memory.readWord(cpu.pc))

    // Draw register grid
    for (i <- 0 until 32) {
      val (cx, cy) = reg.cellPosition(i)
      val highlight = RegisterHighlight.forRegister(i, currentInstr)
      val cell = RegisterCell(i, cpu.readReg(i), highlight)
      cell.draw(cx, cy, reg.cellW, reg.cellH, layout.fontSize, formatValue)
    }
  }

  def drawPC(cpu: CPU, layout: Layout, formatValue: Int => String): Unit = {
    val y = layout.controls.y + layout.controls.buttonH / 2
    drawText(s"PC: ${formatValue(cpu.pc)}", layout.reg.x + layout.padding, y, layout.fontSize * 1.5f, colors.highlight, (LEFT, CENTER))
  }
}
