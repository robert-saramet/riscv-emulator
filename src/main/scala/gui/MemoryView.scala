package gui

import processing.core._
import PConstants._
import core._
import config.Config.GUI._

/**
 * Renders the memory view with scrollable memory contents.
 *
 * Features:
 * - Labeled memory sections (TEXT, DATA, HEAP, STACK)
 * - PC indicator (current instruction highlighted)
 * - Memory access highlighting (read/write)
 * - Breakpoint toggles (click on address)
 * - Stack pointer indicator
 * - Instruction decoding at PC location
 */
class MemoryView(val p: PApplet, val colors: ColorScheme) extends DrawingHelpers {
  var clickableAddresses: Vector[ClickableAddress] = Vector.empty
  var clickableBreakpoints: Vector[ClickableAddress] = Vector.empty

  def getMemoryAccess(cpu: CPU, instr: Instruction): Option[(Int, Boolean)] = {
    // Returns (address, isWrite) for memory access instructions
    instr match {
      case Lw(_, rs1, offset) =>
        val addr = cpu.readReg(rs1) + offset
        Some((addr, false))
      case Sw(rs1, _, offset) =>
        val addr = cpu.readReg(rs1) + offset
        Some((addr, true))
      case _ => None
    }
  }

  def draw(
    cpu: CPU,
    layout: Layout,
    memoryScrollOffset: Int,
    formatValue: Int => String,
    formatAddress: Int => String,
    breakpoints: Set[Int],
    stackPointer: Int
  ): Unit = {
    val mem = layout.mem
    clickableAddresses = Vector.empty
    clickableBreakpoints = Vector.empty

    // Panel background
    p.fill(colors.panel)
    p.noStroke()
    p.rect(mem.x, mem.y, mem.w, mem.h, layout.cornerRadius)

    // Title
    drawText("Memory", mem.x + layout.padding, mem.y + layout.padding, layout.fontSize * 1.5f, colors.text, (LEFT, TOP))

    // Get memory access info from current instruction
    val currentInstr = Decoder.decode(cpu.memory.readWord(cpu.pc))
    val memoryAccess = getMemoryAccess(cpu, currentInstr)

    // Memory rows
    val contentY = mem.y + layout.padding + layout.titleHeight
    val contentHeight = mem.h - layout.titleHeight - layout.padding * 2
    val rowH = contentHeight / layout.memoryVisibleRows

    p.textSize(layout.fontSize * 0.7f)

    var lastSection: Option[MemorySection] = None
    var rowIndex = 0

    for (i <- 0 until layout.memoryVisibleRows) {
      val addr = (memoryScrollOffset + i) * 4
      val currentSection = MemorySections.getSectionForAddress(addr)

      // Draw section header if we're entering a new section
      if (currentSection != lastSection && currentSection.isDefined && (i == 0 || lastSection.isDefined)) {
        if (i > 0) {
          // Draw divider line
          val dividerY = contentY + rowIndex * rowH
          drawLine(mem.x + layout.padding, dividerY, mem.x + mem.w - layout.padding, dividerY, colors.text, alpha = 100)
          rowIndex += 1
        }

        if (rowIndex < layout.memoryVisibleRows) {
          // Draw section label (2x height)
          drawSectionHeader(currentSection.get, mem.x, contentY + rowIndex * rowH, mem.w, rowH * 2, layout, formatAddress)
          rowIndex += 2 // Section header takes 2 rows
        }
      }

      if (rowIndex < layout.memoryVisibleRows) {
        drawMemoryRow(
          cpu,
          addr,
          mem.x,
          contentY + rowIndex * rowH,
          mem.w,
          rowH,
          layout,
          memoryAccess,
          currentSection,
          formatValue,
          formatAddress,
          breakpoints,
          stackPointer
        )
        rowIndex += 1
      }

      lastSection = currentSection
    }
  }

  def drawSectionHeader(
    section: MemorySection,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    layout: Layout,
    formatAddress: Int => String
  ): Unit = {
    // Background
    drawRect(x + layout.padding, y + h * 0.15f, w - 2 * layout.padding, h * 0.7f, section.color, alpha = 40)

    // Build text and calculate layout
    val startText = formatAddress(section.start).dropRight(1)
    val endText = formatAddress(section.end).dropRight(1)
    val fullText = s"$startText  ${section.name}  $endText"

    val fontSize = layout.fontSize * 0.85f
    p.textSize(fontSize)

    val fullWidth = p.textWidth(fullText)
    val startWidth = p.textWidth(startText)
    val nameWidth = p.textWidth(section.name)
    val endWidth = p.textWidth(endText)
    val spacingWidth = p.textWidth("  ")

    // Draw centered text
    drawText(fullText, x + w / 2, y + h / 2, fontSize, section.color, (CENTER, CENTER))

    // Setup clickable regions for addresses
    val textStartX = x + w / 2 - fullWidth / 2
    val startClickX = textStartX
    val endClickX = textStartX + startWidth + spacingWidth + nameWidth + spacingWidth

    val startClickable = ClickableAddress(section.start, startClickX, y, startWidth, h)
    val endClickable = ClickableAddress(section.end, endClickX, y, endWidth, h)
    clickableAddresses = clickableAddresses :+ startClickable :+ endClickable

    // Draw hover underlines
    val startHovered = startClickable.contains(p.mouseX, p.mouseY)
    val endHovered = endClickable.contains(p.mouseX, p.mouseY)

    if (startHovered || endHovered) {
      val lineY = y + h / 2 + fontSize * 0.5f
      if (startHovered) {
        drawLine(startClickX, lineY, startClickX + startWidth, lineY, colors.highlight)
      }
      if (endHovered) {
        drawLine(endClickX, lineY, endClickX + endWidth, lineY, colors.highlight)
      }
    }

    // Separator line
    drawLine(x + layout.padding, y + h * 0.9f, x + w - layout.padding, y + h * 0.9f, section.color, alpha = 150)
  }

  def drawMemoryRow(
    cpu: CPU,
    addr: Int,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    layout: Layout,
    memoryAccess: Option[(Int, Boolean)],
    section: Option[MemorySection],
    formatValue: Int => String,
    formatAddress: Int => String,
    breakpoints: Set[Int],
    stackPointer: Int
  ): Unit = {
    val value = cpu.memory.readWord(addr)
    val isPc = addr == cpu.pc
    val isMemAccess = memoryAccess.exists(_._1 == addr)
    val isWrite = memoryAccess.exists { case (a, isW) => a == addr && isW }
    val hasBreakpoint = breakpoints.contains(addr)
    val isStackPointer = addr == stackPointer

    // Background layers (section tint, then highlight)
    if (section.isDefined) {
      drawRect(x + layout.padding, y, w - 2 * layout.padding, h, section.get.color, alpha = 30)
    }

    if (isPc) {
      drawRect(x + layout.padding, y, w - 2 * layout.padding, h, colors.highlight, alpha = 50)
    } else if (isWrite) {
      drawRect(x + layout.padding, y, w - 2 * layout.padding, h, colors.destReg, alpha = 30)
    } else if (isMemAccess) {
      drawRect(x + layout.padding, y, w - 2 * layout.padding, h, colors.sourceReg, alpha = 30)
    }

    // Left indicators
    if (section.isDefined) {
      drawLine(x + layout.padding * 0.3f, y, x + layout.padding * 0.3f, y + h, section.get.color, weight = 2, alpha = 100)
    }

    if (isMemAccess) {
      val indicatorColor = if (isWrite) colors.destReg else colors.sourceReg
      drawLine(x + layout.padding * 0.7f, y, x + layout.padding * 0.7f, y + h, indicatorColor, weight = 4)
    }

    // Breakpoint indicator
    if (hasBreakpoint) {
      p.fill(p.color(BREAKPOINT_COLOR))
      p.noStroke()
      p.ellipse(x + layout.padding * 1.5f, y + h / 2, layout.fontSize * 0.6f, layout.fontSize * 0.6f)
    }

    // Address (clickable for breakpoints)
    val addressText = formatAddress(addr)
    val fontSize = layout.fontSize * 0.7f
    val addrX = x + layout.padding
    val addrY = y + h / 2

    p.textSize(fontSize)
    val addrWidth = p.textWidth(addressText)

    clickableBreakpoints = clickableBreakpoints :+ ClickableAddress(addr, addrX, y, addrWidth, h)
    drawText(addressText, addrX, addrY, fontSize, colors.text, (LEFT, CENTER), alpha = 150)

    // Stack pointer indicator
    if (isStackPointer) {
      val spX = addrX + addrWidth + layout.padding * 0.5f
      val spY = addrY
      p.fill(p.color(STACK_POINTER_COLOR))
      p.noStroke()
      p.triangle(
        spX,
        spY,
        spX + layout.fontSize * 0.5f,
        spY - layout.fontSize * 0.3f,
        spX + layout.fontSize * 0.5f,
        spY + layout.fontSize * 0.3f
      )
    }

    // Value - show decoded instruction at PC, otherwise show hex/decimal
    val valueX = x + w * 0.45f
    if (isPc) {
      val instr = Decoder.decode(value)
      drawText(instr.toString, valueX, y + h / 2, fontSize, colors.highlight, (LEFT, CENTER))
    } else {
      val valueColor = if (isMemAccess) {
        if (isWrite) colors.destReg else colors.sourceReg
      } else colors.text
      drawText(formatValue(value), valueX, y + h / 2, fontSize, valueColor, (LEFT, CENTER))
    }
  }
}
