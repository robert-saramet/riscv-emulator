package core

/**
 * Immutable CPU state for the RISC-V emulator.
 *
 * Maintains registers, PC, memory, and execution state.
 * Uses copy-on-write semantics for all updates.
 */
case class CPU(
  registers: RegisterFile = RegisterFile(),
  pc: Int = 0,
  memory: Memory = Memory(),
  state: ExecutionState = ExecutionState.Running,
  ioHandler: IOHandler = new NullIOHandler()
) {
  require(pc >= 0, s"PC must be non-negative, got: $pc")

  def readReg(r: Int): Int = registers(r)

  def writeReg(r: Int, value: Int): CPU =
    copy(registers = registers.updated(r, value))

  def incrementPC(bytes: Int = 4): CPU = {
    require(bytes >= 0, s"PC increment must be non-negative, got: $bytes")
    copy(pc = pc + bytes)
  }

  def setPC(addr: Int): CPU = {
    require(addr >= 0, s"PC must be non-negative, got: $addr")
    copy(pc = addr)
  }

  /** Fetch-decode-execute one instruction */
  def step(): CPU = {
    val instruction = Decoder.decode(memory.readWord(pc))
    instruction.execute(this)
  }

  // Convenience methods for state checking
  def isRunning: Boolean = state == ExecutionState.Running
  def isHalted: Boolean = state == ExecutionState.Halted
  def isWaitingForInput: Boolean = state.isInstanceOf[ExecutionState.WaitingForInput]
}
