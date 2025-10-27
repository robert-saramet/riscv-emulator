package core

/** Base trait for all RISC-V instructions.
  *
  * Instructions use execution patterns to eliminate duplication:
  * - LinearInstruction: Auto-increments PC (most ALU ops)
  * - ControlFlowInstruction: Manual PC control (branches, jumps)
  * - BinaryALU: R-type ALU operations (add, sub, xor, etc.)
  * - BinaryALUImm: I-type ALU operations (addi, andi, etc.)
  * - Branch: Branch instructions with condition checking
  *
  * Example: To add a new R-type ALU instruction, extend BinaryALU:
  * {{{
  * case class Add(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  *   def op(a: Int, b: Int): Int = a + b
  * }
  * }}}
  */
sealed trait Instruction {
  def execute(cpu: CPU): CPU
  def destination: Option[Int] = None
  def sources: Set[Int] = Set.empty
  protected def opName: String = getClass.getSimpleName.toUpperCase()
  override def toString: String = opName
}

/** Instructions that always increment PC after execution */
trait LinearInstruction extends Instruction {
  def compute(cpu: CPU): CPU
  final def execute(cpu: CPU): CPU = compute(cpu).incrementPC()
}

/** Instructions that handle PC manually (branches, jumps, syscalls) */
trait ControlFlowInstruction extends Instruction {
  // Uses regular execute method
}

/** R-type ALU operations: rd = rs1 op rs2 */
trait BinaryALU extends RType with LinearInstruction {
  def op(a: Int, b: Int): Int
  final def compute(cpu: CPU): CPU = {
    val result = op(cpu.readReg(rs1), cpu.readReg(rs2))
    cpu.writeReg(rd, result)
  }
}

/** I-type ALU operations: rd = rs1 op imm */
trait BinaryALUImm extends ITypeArith with LinearInstruction {
  def op(a: Int, b: Int): Int
  final def compute(cpu: CPU): CPU = {
    val result = op(cpu.readReg(rs1), imm)
    cpu.writeReg(rd, result)
  }
}

/** Branch instructions with conditional PC updates */
trait Branch extends BType with ControlFlowInstruction {
  def condition(a: Int, b: Int): Boolean
  final def execute(cpu: CPU): CPU = {
    if (condition(cpu.readReg(rs1), cpu.readReg(rs2)))
      cpu.setPC(cpu.pc + offset)
    else
      cpu.incrementPC()
  }
}

sealed trait Destination extends Instruction {
  val rd: Int
  override def destination: Option[Int] = Some(rd)
}

sealed trait OneSource extends Instruction {
  val rs1: Int
  override def sources: Set[Int] = Set(rs1)
}

sealed trait TwoSource extends Instruction {
  val rs1, rs2: Int
  override def sources: Set[Int] = Set(rs1, rs2)
}

// Format traits (assembly syntax)
trait RType extends Destination with TwoSource {
  override def toString: String = f"$opName x$rd, x$rs1, x$rs2"
}

trait ITypeArith extends Destination with OneSource {
  val imm: Int
  override def toString: String = f"$opName x$rd, x$rs1, $imm"
}

trait ITypeLoad extends Destination with OneSource {
  val offset: Int
  override def toString: String = f"$opName x$rd, $offset(x$rs1)"
}

trait SType extends TwoSource {
  val offset: Int
  override def toString: String = f"$opName x$rs2, $offset(x$rs1)"
}

trait BType extends TwoSource {
  val offset: Int
  override def toString: String = f"$opName x$rs1, x$rs2, $offset"
}

trait JType extends Destination {
  val rd: Int
  val offset: Int
  override def toString: String = f"$opName x$rd, $offset"
}

trait UType extends Destination {
  val imm: Int
  override def toString: String = f"$opName x$rd, $imm"
}

case class Nop() extends LinearInstruction {
  def compute(cpu: CPU): CPU = cpu
}

case class Addi(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  def op(a: Int, b: Int): Int = a + b
}

case class Add(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a + b
}

case class Beq(rs1: Int, rs2: Int, offset: Int) extends Branch {
  def condition(a: Int, b: Int): Boolean = a == b
}

case class Bne(rs1: Int, rs2: Int, offset: Int) extends Branch {
  def condition(a: Int, b: Int): Boolean = a != b
}

case class Blt(rs1: Int, rs2: Int, offset: Int) extends Branch {
  def condition(a: Int, b: Int): Boolean = a < b
}

case class Jal(rd: Int, offset: Int) extends JType with ControlFlowInstruction {
  def execute(cpu: CPU): CPU = {
    cpu.writeReg(rd, cpu.pc + 4).setPC(cpu.pc + offset)
  }
}

case class Sub(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a - b
}

case class And(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a & b
}

case class Or(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a | b
}

case class Xor(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a ^ b
}

case class Lw(rd: Int, rs1: Int, offset: Int) extends ITypeLoad with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val value = cpu.memory.readWord(addr)
    cpu.writeReg(rd, value)
  }
}

case class Sw(rs1: Int, rs2: Int, offset: Int) extends SType with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val newMemory = cpu.memory.writeWord(addr, cpu.readReg(rs2))
    cpu.copy(memory = newMemory)
  }
}

// Logical immediate operations
case class Andi(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  def op(a: Int, b: Int): Int = a & b
}

case class Ori(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  def op(a: Int, b: Int): Int = a | b
}

case class Xori(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  def op(a: Int, b: Int): Int = a ^ b
}

// Shift operations
case class Sll(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a << (b & 0x1f)
}

case class Srl(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a >>> (b & 0x1f)
}

case class Sra(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = a >> (b & 0x1f)
}

case class Slli(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  override protected def opName = "SLLI"
  override def toString: String = f"$opName x$rd, x$rs1, ${imm & 0x1f}"
  def op(a: Int, b: Int): Int = a << (b & 0x1f)
}

case class Srli(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  override def toString: String = f"$opName x$rd, x$rs1, ${imm & 0x1f}"
  def op(a: Int, b: Int): Int = a >>> (b & 0x1f)
}

case class Srai(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  override def toString: String = f"$opName x$rd, x$rs1, ${imm & 0x1f}"
  def op(a: Int, b: Int): Int = a >> (b & 0x1f)
}

// Comparison operations
case class Slt(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  def op(a: Int, b: Int): Int = if (a < b) 1 else 0
}

case class Sltu(rd: Int, rs1: Int, rs2: Int) extends BinaryALU {
  override def op(a: Int, b: Int): Int = {
    val aUnsigned = a.toLong & 0xffffffffL
    val bUnsigned = b.toLong & 0xffffffffL
    if (aUnsigned < bUnsigned) 1 else 0
  }
}

case class Slti(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  def op(a: Int, b: Int): Int = if (a < b) 1 else 0
}

case class Sltiu(rd: Int, rs1: Int, imm: Int) extends BinaryALUImm {
  override def op(a: Int, b: Int): Int = {
    val aUnsigned = a.toLong & 0xffffffffL
    val bUnsigned = b.toLong & 0xffffffffL
    if (aUnsigned < bUnsigned) 1 else 0
  }
}

// Remaining branch operations
case class Bge(rs1: Int, rs2: Int, offset: Int) extends Branch {
  def condition(a: Int, b: Int): Boolean = a >= b
}

case class Bgeu(rs1: Int, rs2: Int, offset: Int) extends Branch {
  override def condition(a: Int, b: Int): Boolean = {
    val aUnsigned = a.toLong & 0xffffffffL
    val bUnsigned = b.toLong & 0xffffffffL
    aUnsigned >= bUnsigned
  }
}

case class Bltu(rs1: Int, rs2: Int, offset: Int) extends Branch {
  override def condition(a: Int, b: Int): Boolean = {
    val aUnsigned = a.toLong & 0xffffffffL
    val bUnsigned = b.toLong & 0xffffffffL
    aUnsigned < bUnsigned
  }
}

// Upper immediate operations
case class Lui(rd: Int, imm: Int) extends UType with LinearInstruction {
  def compute(cpu: CPU): CPU =
    cpu.writeReg(rd, imm << 12)
}

case class Auipc(rd: Int, imm: Int) extends UType with LinearInstruction {
  def compute(cpu: CPU): CPU =
    cpu.writeReg(rd, cpu.pc + (imm << 12))
}

// Indirect jump
case class Jalr(rd: Int, rs1: Int, imm: Int) extends ITypeArith with ControlFlowInstruction {
  override def toString: String = f"$opName x$rd, x$rs1, $imm"
  def execute(cpu: CPU): CPU = {
    val target = (cpu.readReg(rs1) + imm) & ~1 // Clear lowest bit
    cpu.writeReg(rd, cpu.pc + 4).setPC(target)
  }
}

// Byte and halfword loads
case class Lb(rd: Int, rs1: Int, offset: Int) extends ITypeLoad with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val value = cpu.memory.readByteSigned(addr)
    cpu.writeReg(rd, value)
  }
}

case class Lbu(rd: Int, rs1: Int, offset: Int) extends ITypeLoad with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val value = cpu.memory.readByte(addr)
    cpu.writeReg(rd, value)
  }
}

case class Lh(rd: Int, rs1: Int, offset: Int) extends ITypeLoad with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val value = cpu.memory.readHalfwordSigned(addr)
    cpu.writeReg(rd, value)
  }
}

case class Lhu(rd: Int, rs1: Int, offset: Int) extends ITypeLoad with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val value = cpu.memory.readHalfword(addr)
    cpu.writeReg(rd, value)
  }
}

// Byte and halfword stores
case class Sb(rs1: Int, rs2: Int, offset: Int) extends SType with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val newMemory = cpu.memory.writeByte(addr, cpu.readReg(rs2))
    cpu.copy(memory = newMemory)
  }
}

case class Sh(rs1: Int, rs2: Int, offset: Int) extends SType with LinearInstruction {
  def compute(cpu: CPU): CPU = {
    val addr = cpu.readReg(rs1) + offset
    val newMemory = cpu.memory.writeHalfword(addr, cpu.readReg(rs2))
    cpu.copy(memory = newMemory)
  }
}

// Environment call (syscall)
case class Ecall() extends Instruction {
  def execute(cpu: CPU): CPU = Syscall.execute(cpu)
}
