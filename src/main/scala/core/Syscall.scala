package core

import Register._

/**
 * RISC-V system call handler.
 * Implements MARS-compatible syscalls via the ecall instruction.
 */
object Syscall {
  // Syscall numbers
  val PRINT_INT = 1
  val PRINT_STRING = 4
  val READ_INT = 5
  val READ_STRING = 8
  val EXIT = 10
  val PRINT_CHAR = 11
  val READ_CHAR = 12

  def execute(cpu: CPU): CPU = {
    val syscallNum = cpu.readReg(A7)

    syscallNum match {
      case PRINT_INT =>
        val value = cpu.readReg(A0)
        cpu.ioHandler.writeOutput(value.toString)
        cpu.incrementPC()

      case PRINT_STRING =>
        val addr = cpu.readReg(A0)
        val str = cpu.memory.readString(addr)
        cpu.ioHandler.writeOutput(str)
        cpu.incrementPC()

      case READ_INT =>
        cpu.copy(state = ExecutionState.WaitingForInt)

      case READ_STRING =>
        val maxLength = cpu.readReg(A1)
        cpu.copy(state = ExecutionState.WaitingForString(maxLength))

      case EXIT =>
        cpu.copy(state = ExecutionState.Halted).incrementPC()

      case PRINT_CHAR =>
        val ch = cpu.readReg(A0)
        cpu.ioHandler.writeOutput(ch.toChar.toString)
        cpu.incrementPC()

      case READ_CHAR =>
        cpu.copy(state = ExecutionState.WaitingForChar)

      case _ =>
        // Unknown syscall, just continue
        cpu.incrementPC()
    }
  }
}
