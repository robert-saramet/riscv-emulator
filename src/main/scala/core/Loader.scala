package core

import com.carlosedp.riscvassembler.RISCVAssembler

import scala.io.Source
import scala.util.Try

/**
 * Loads RISC-V programs from files or vectors into memory.
 *
 * Supports two formats:
 * - .hex files: One hex instruction per line (with or without 0x prefix)
 * - .asm files: RISC-V assembly source (auto-assembled via RISCVAssembler)
 *
 * All methods return Try[Memory] for proper error handling.
 *
 * Example:
 * {{{
 * Loader.fromFile("program.asm") match {
 *   case Success(memory) => // Use memory
 *   case Failure(ex) => // Handle error
 * }
 * }}}
 */
object Loader {
  /** Load a program from a vector of instructions */
  def loadProgram(program: Vector[Int], startAddr: Int = 0): Memory = {
    program.zipWithIndex.foldLeft(Memory()) { case (memory, (instr, i)) =>
      memory.writeWord(startAddr + i * 4, instr)
    }
  }

  private def fromHexFile(filename: String, startAddr: Int): Try[Memory] = {
    Try {
      val source = Source.fromFile(filename)
      try {
        val instructions = source
          .getLines()
          .map(_.trim)
          .filterNot(line => line.isEmpty || line.startsWith("#"))
          .map { line =>
            // Remove any trailing comments
            val cleaned = line.split("#")(0).trim
            // Parse hex (with or without 0x prefix)
            if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
              Integer.parseUnsignedInt(cleaned.substring(2), 16)
            } else {
              Integer.parseUnsignedInt(cleaned, 16)
            }
          }
          .toVector

        loadProgram(instructions, startAddr)
      } finally {
        source.close()
      }
    }
  }

  private def fromAsmFile(filename: String, startAddr: Int): Try[Memory] = {
    Try {
      val source = Source.fromFile(filename)
      val asmSource =
        try {
          source.mkString
        } finally {
          source.close()
        }

      val hexOutput = RISCVAssembler.fromString(asmSource)

      // Parse the hex output (one hex value per line)
      val instructions = hexOutput
        .split('\n')
        .map(_.trim)
        .filterNot(_.isEmpty)
        .map(line => Integer.parseUnsignedInt(line, 16))
        .toVector

      loadProgram(instructions, startAddr)
    }
  }

  def fromFile(filename: String, startAddr: Int = 0): Try[Memory] = {
    if (filename.endsWith(".asm")) {
      fromAsmFile(filename, startAddr)
    } else {
      fromHexFile(filename, startAddr)
    }
  }
}
