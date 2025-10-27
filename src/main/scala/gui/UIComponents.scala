package gui

import processing.core._
import PConstants._
import core._

/**
 * Color scheme for the entire GUI.
 * All colors are 32-bit ARGB values (0xAARRGGBB).
 */
case class ColorScheme(
  background: Int,
  panel: Int,
  text: Int,
  highlight: Int,
  button: Int,
  buttonHover: Int,
  sourceReg: Int,
  destReg: Int
)

/** Interactive button with hover state and enable/disable support. */
case class Button(x: Float, y: Float, w: Float, h: Float, label: String, action: () => Unit, enabled: () => Boolean = () => true) {
  private var hovered = false

  def contains(mouseX: Int, mouseY: Int): Boolean =
    mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h

  def setHovered(isHovered: Boolean): Unit = hovered = isHovered

  def onClick(): Unit = if (enabled()) action()

  def draw(p: PApplet, colors: ColorScheme, fontSize: Float): Unit = {
    val isEnabled = enabled()
    val bgColor = if (!isEnabled) colors.button
                  else if (hovered) colors.buttonHover
                  else colors.button

    p.fill(bgColor)
    p.noStroke()
    p.rect(x, y, w, h, fontSize * 0.5f)

    val textAlpha = if (isEnabled) 255 else 100
    p.fill(p.color(colors.text, textAlpha))
    p.textAlign(PConstants.CENTER, PConstants.CENTER)
    p.textSize(fontSize)
    p.text(label, x + w / 2, y + h / 2)
  }
}

case class ClickableAddress(addr: Int, x: Float, y: Float, w: Float, h: Float) {
  def contains(mouseX: Int, mouseY: Int): Boolean =
    mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h
}

sealed trait RegisterHighlight {
  def apply(p: PApplet, colors: ColorScheme): Unit
}

object RegisterHighlight {
  case object Normal extends RegisterHighlight {
    def apply(p: PApplet, colors: ColorScheme): Unit = {
      p.noFill()
      p.stroke(p.color(colors.text, 50))
      p.strokeWeight(1)
    }
  }

  case object Zero extends RegisterHighlight {
    def apply(p: PApplet, colors: ColorScheme): Unit = {
      p.fill(p.color(colors.panel, 128))
      p.stroke(p.color(colors.text, 50))
      p.strokeWeight(1)
    }
  }

  case object Source extends RegisterHighlight {
    def apply(p: PApplet, colors: ColorScheme): Unit = {
      p.fill(p.color(colors.sourceReg, 100))
      p.stroke(colors.sourceReg)
      p.strokeWeight(2)
    }
  }

  case object Destination extends RegisterHighlight {
    def apply(p: PApplet, colors: ColorScheme): Unit = {
      p.fill(p.color(colors.destReg, 100))
      p.stroke(colors.destReg)
      p.strokeWeight(2)
    }
  }

  def forRegister(regNum: Int, instr: Instruction): RegisterHighlight = {
    if (regNum == 0) Zero
    else if (instr.destination.contains(regNum)) Destination
    else if (instr.sources.contains(regNum)) Source
    else Normal
  }
}

case class MemorySection(name: String, start: Int, end: Int, color: Int)

object MemorySections {
  import config.Config.Memory.{Sections => S, SectionColors => C}

  def textSection = MemorySection("TEXT", S.TEXT_START, S.TEXT_END, C.TEXT)
  def dataSection = MemorySection("DATA", S.DATA_START, S.DATA_END, C.DATA)
  def heapSection = MemorySection("HEAP", S.HEAP_START, S.HEAP_END, C.HEAP)
  def stackSection = MemorySection("STACK", S.STACK_START, S.STACK_END, C.STACK)

  val all = List(textSection, dataSection, heapSection, stackSection)

  def getSectionForAddress(addr: Int): Option[MemorySection] = {
    all.find(section => addr >= section.start && addr <= section.end)
  }
}
