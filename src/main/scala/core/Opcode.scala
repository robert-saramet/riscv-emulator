package core

/**
 * RISC-V RV32I opcode constants
 */
object Opcode {
  // Primary opcodes (bits 6:0)
  val LOAD    = 0x03
  val OP_IMM  = 0x13
  val AUIPC   = 0x17
  val STORE   = 0x23
  val OP      = 0x33
  val LUI     = 0x37
  val BRANCH  = 0x63
  val JALR    = 0x67
  val JAL     = 0x6f
  val SYSTEM  = 0x73

  // funct3 codes for OP-IMM and OP instructions
  object Funct3 {
    val ADD_SUB = 0x0  // Also ADDI
    val SLL     = 0x1  // Also SLLI
    val SLT     = 0x2  // Also SLTI
    val SLTU    = 0x3  // Also SLTIU
    val XOR     = 0x4  // Also XORI
    val SRL_SRA = 0x5  // Also SRLI/SRAI
    val OR      = 0x6  // Also ORI
    val AND     = 0x7  // Also ANDI
  }

  // funct3 codes for BRANCH instructions
  object Branch {
    val BEQ  = 0x0
    val BNE  = 0x1
    val BLT  = 0x4
    val BGE  = 0x5
    val BLTU = 0x6
    val BGEU = 0x7
  }

  // funct3 codes for LOAD instructions
  object Load {
    val LB  = 0x0
    val LH  = 0x1
    val LW  = 0x2
    val LBU = 0x4
    val LHU = 0x5
  }

  // funct3 codes for STORE instructions
  object Store {
    val SB = 0x0
    val SH = 0x1
    val SW = 0x2
  }

  // funct7 codes for OP instructions
  object Funct7 {
    val NORMAL = 0x00
    val ALT    = 0x20  // For SUB, SRA
  }

  // SYSTEM instruction codes
  val ECALL_WORD = 0x00000073
}
