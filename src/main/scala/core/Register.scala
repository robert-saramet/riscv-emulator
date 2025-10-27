package core

/**
 * RISC-V register name constants.
 * Provides symbolic names for all 32 registers.
 */
object Register {
  // Register x0 - hardwired zero
  val ZERO = 0

  // Register x1 - return address
  val RA = 1

  // Register x2 - stack pointer
  val SP = 2

  // Register x3 - global pointer
  val GP = 3

  // Register x4 - thread pointer
  val TP = 4

  // Registers x5-x7 - temporaries
  val T0 = 5
  val T1 = 6
  val T2 = 7

  // Registers x8-x9 - saved registers / frame pointer
  val S0 = 8  // Also FP (frame pointer)
  val FP = 8
  val S1 = 9

  // Registers x10-x17 - function arguments/return values
  val A0 = 10
  val A1 = 11
  val A2 = 12
  val A3 = 13
  val A4 = 14
  val A5 = 15
  val A6 = 16
  val A7 = 17

  // Registers x18-x27 - saved registers
  val S2 = 18
  val S3 = 19
  val S4 = 20
  val S5 = 21
  val S6 = 22
  val S7 = 23
  val S8 = 24
  val S9 = 25
  val S10 = 26
  val S11 = 27

  // Registers x28-x31 - temporaries
  val T3 = 28
  val T4 = 29
  val T5 = 30
  val T6 = 31

  /** Get the name of a register by number */
  def name(reg: Int): String = reg match {
    case 0 => "zero"
    case 1 => "ra"
    case 2 => "sp"
    case 3 => "gp"
    case 4 => "tp"
    case 5 => "t0"
    case 6 => "t1"
    case 7 => "t2"
    case 8 => "s0/fp"
    case 9 => "s1"
    case 10 => "a0"
    case 11 => "a1"
    case 12 => "a2"
    case 13 => "a3"
    case 14 => "a4"
    case 15 => "a5"
    case 16 => "a6"
    case 17 => "a7"
    case 18 => "s2"
    case 19 => "s3"
    case 20 => "s4"
    case 21 => "s5"
    case 22 => "s6"
    case 23 => "s7"
    case 24 => "s8"
    case 25 => "s9"
    case 26 => "s10"
    case 27 => "s11"
    case 28 => "t3"
    case 29 => "t4"
    case 30 => "t5"
    case 31 => "t6"
    case _ => s"x$reg"
  }
}
