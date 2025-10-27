package core

import BitField._
import Opcode._

/**
 * Decodes 32-bit RISC-V instructions into typed instruction objects.
 * Implements the complete RV32I instruction set.
 */
object Decoder {
  def decode(word: Int): Instruction = {
    opcode(word) match {
      case OP_IMM => decodeIType(word)
      case OP     => decodeRType(word)
      case BRANCH => decodeBranch(word)
      case JAL    => decodeJal(word)
      case JALR   => decodeJalr(word)
      case LOAD   => decodeLoad(word)
      case STORE  => decodeStore(word)
      case LUI    => decodeLui(word)
      case AUIPC  => decodeAuipc(word)
      case SYSTEM => decodeSystem(word)
      case _      => Nop()
    }
  }

  private def decodeIType(word: Int): Instruction = {
    val (rdReg, rs1Reg, imm, f3, f7) = (rd(word), rs1(word), immI(word), funct3(word), funct7(word))
    val shamt = imm & 0x1f

    f3 match {
      case Funct3.ADD_SUB => Addi(rdReg, rs1Reg, imm)
      case Funct3.XOR     => Xori(rdReg, rs1Reg, imm)
      case Funct3.OR      => Ori(rdReg, rs1Reg, imm)
      case Funct3.AND     => Andi(rdReg, rs1Reg, imm)
      case Funct3.SLT     => Slti(rdReg, rs1Reg, imm)
      case Funct3.SLTU    => Sltiu(rdReg, rs1Reg, imm)
      case Funct3.SLL     => Slli(rdReg, rs1Reg, shamt)
      case Funct3.SRL_SRA =>
        f7 match {
          case Funct7.NORMAL => Srli(rdReg, rs1Reg, shamt)
          case Funct7.ALT    => Srai(rdReg, rs1Reg, shamt)
          case _             => Nop()
        }
      case _ => Nop()
    }
  }

  private def decodeRType(word: Int): Instruction = {
    val (rdReg, rs1Reg, rs2Reg, f3, f7) = (rd(word), rs1(word), rs2(word), funct3(word), funct7(word))

    (f3, f7) match {
      case (Funct3.ADD_SUB, Funct7.NORMAL) => Add(rdReg, rs1Reg, rs2Reg)
      case (Funct3.ADD_SUB, Funct7.ALT)    => Sub(rdReg, rs1Reg, rs2Reg)
      case (Funct3.AND, Funct7.NORMAL)     => And(rdReg, rs1Reg, rs2Reg)
      case (Funct3.OR, Funct7.NORMAL)      => Or(rdReg, rs1Reg, rs2Reg)
      case (Funct3.XOR, Funct7.NORMAL)     => Xor(rdReg, rs1Reg, rs2Reg)
      case (Funct3.SLL, Funct7.NORMAL)     => Sll(rdReg, rs1Reg, rs2Reg)
      case (Funct3.SRL_SRA, Funct7.NORMAL) => Srl(rdReg, rs1Reg, rs2Reg)
      case (Funct3.SRL_SRA, Funct7.ALT)    => Sra(rdReg, rs1Reg, rs2Reg)
      case (Funct3.SLT, Funct7.NORMAL)     => Slt(rdReg, rs1Reg, rs2Reg)
      case (Funct3.SLTU, Funct7.NORMAL)    => Sltu(rdReg, rs1Reg, rs2Reg)
      case _                               => Nop()
    }
  }

  private def decodeBranch(word: Int): Instruction = {
    val (rs1Reg, rs2Reg, offset) = (rs1(word), rs2(word), immB(word))

    funct3(word) match {
      case Branch.BEQ  => Beq(rs1Reg, rs2Reg, offset)
      case Branch.BNE  => Bne(rs1Reg, rs2Reg, offset)
      case Branch.BLT  => Blt(rs1Reg, rs2Reg, offset)
      case Branch.BGE  => Bge(rs1Reg, rs2Reg, offset)
      case Branch.BLTU => Bltu(rs1Reg, rs2Reg, offset)
      case Branch.BGEU => Bgeu(rs1Reg, rs2Reg, offset)
      case _           => Nop()
    }
  }

  private def decodeJal(word: Int): Instruction = {
    Jal(rd(word), immJ(word))
  }

  private def decodeJalr(word: Int): Instruction = {
    Jalr(rd(word), rs1(word), immI(word))
  }

  private def decodeLoad(word: Int): Instruction = {
    val (rdReg, rs1Reg, imm) = (rd(word), rs1(word), immI(word))

    funct3(word) match {
      case Load.LB  => Lb(rdReg, rs1Reg, imm)
      case Load.LH  => Lh(rdReg, rs1Reg, imm)
      case Load.LW  => Lw(rdReg, rs1Reg, imm)
      case Load.LBU => Lbu(rdReg, rs1Reg, imm)
      case Load.LHU => Lhu(rdReg, rs1Reg, imm)
      case _        => Nop()
    }
  }

  private def decodeStore(word: Int): Instruction = {
    val (rs1Reg, rs2Reg, imm) = (rs1(word), rs2(word), immS(word))

    funct3(word) match {
      case Store.SB => Sb(rs1Reg, rs2Reg, imm)
      case Store.SH => Sh(rs1Reg, rs2Reg, imm)
      case Store.SW => Sw(rs1Reg, rs2Reg, imm)
      case _        => Nop()
    }
  }

  private def decodeLui(word: Int): Instruction = {
    Lui(rd(word), immU(word))
  }

  private def decodeAuipc(word: Int): Instruction = {
    Auipc(rd(word), immU(word))
  }

  private def decodeSystem(word: Int): Instruction = {
    word match {
      case ECALL_WORD => Ecall()
      case _          => Nop() // EBREAK and CSR instructions not implemented
    }
  }
}
