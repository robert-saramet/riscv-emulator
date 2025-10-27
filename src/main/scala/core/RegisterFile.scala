package core

/**
 * Encapsulates the 32 RISC-V integer registers with proper validation.
 * Register x0 is hardwired to zero and always returns 0.
 */
case class RegisterFile private (private val data: Vector[Int]) {
  require(data.length == 32, "RegisterFile must have exactly 32 registers")

  /** Read a register value. x0 always returns 0. */
  def apply(reg: Int): Int = {
    require(reg >= 0 && reg < 32, s"Invalid register number: $reg (must be 0-31)")
    if (reg == 0) 0 else data(reg)
  }

  /** Write to a register. Writes to x0 are ignored. Returns updated RegisterFile. */
  def updated(reg: Int, value: Int): RegisterFile = {
    require(reg >= 0 && reg < 32, s"Invalid register number: $reg (must be 0-31)")
    if (reg == 0) this
    else RegisterFile(data.updated(reg, value))
  }

  /** Get all register values as a vector (for debugging/display) */
  def toVector: Vector[Int] = data
}

object RegisterFile {
  /** Create a new RegisterFile with all registers initialized to zero */
  def apply(): RegisterFile = new RegisterFile(Vector.fill(32)(0))

  /** Create a RegisterFile from existing data */
  private[core] def apply(data: Vector[Int]): RegisterFile = new RegisterFile(data)
}
