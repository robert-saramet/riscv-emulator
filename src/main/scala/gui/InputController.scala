package gui

import core._

/**
 * Handles console input processing for syscalls.
 * Separates input handling logic from UI rendering.
 */
object InputController {

  sealed trait InputResult
  case class InputAccepted(updatedCpu: CPU) extends InputResult
  case class InputRejected(reason: String) extends InputResult

  /** Process user input based on CPU state */
  def submitInput(cpu: CPU, input: String): InputResult = {
    cpu.state match {
      case ExecutionState.WaitingForInt =>
        handleIntInput(cpu, input)

      case ExecutionState.WaitingForChar =>
        handleCharInput(cpu, input)

      case ExecutionState.WaitingForString(maxLength) =>
        handleStringInput(cpu, input, maxLength)

      case _ =>
        // Not waiting for input, shouldn't happen
        InputRejected("CPU is not waiting for input")
    }
  }

  private def handleIntInput(cpu: CPU, input: String): InputResult = {
    try {
      val value = input.toInt
      // Write to console
      ConsoleBuffer.write(input + "\n")
      // Store in a0 and resume execution
      val updatedCpu = cpu
        .writeReg(Register.A0, value)
        .copy(state = ExecutionState.Running)
        .incrementPC()
      InputAccepted(updatedCpu)
    } catch {
      case _: NumberFormatException =>
        InputRejected("Invalid integer input")
    }
  }

  private def handleCharInput(cpu: CPU, input: String): InputResult = {
    // Take first character, or 0 if empty
    val ch = if (input.nonEmpty) input.charAt(0).toInt else 0
    // Write to console
    ConsoleBuffer.write(input.take(1) + "\n")
    // Store in a0 and resume execution
    val updatedCpu = cpu
      .writeReg(Register.A0, ch)
      .copy(state = ExecutionState.Running)
      .incrementPC()
    InputAccepted(updatedCpu)
  }

  private def handleStringInput(cpu: CPU, input: String, maxLength: Int): InputResult = {
    // Write string to memory at address in a0
    val addr = cpu.readReg(Register.A0)
    val truncated = input.take(maxLength - 1) // Leave room for null terminator

    // Write to console
    ConsoleBuffer.write(truncated + "\n")

    // Write string bytes to memory using functional fold
    val memoryWithString = truncated.zipWithIndex.foldLeft(cpu.memory) {
      case (mem, (ch, i)) => mem.writeByte(addr + i, ch.toInt)
    }

    // Write null terminator
    val finalMemory = memoryWithString.writeByte(addr + truncated.length, 0)

    // Update CPU with new memory and resume execution
    val updatedCpu = cpu
      .copy(memory = finalMemory, state = ExecutionState.Running)
      .incrementPC()

    InputAccepted(updatedCpu)
  }
}
