package core

/**
 * Utility object for extracting bit fields from RISC-V instructions
 */
object BitField {
  /** Extract bits [high:low] from value */
  def extract(value: Int, high: Int, low: Int): Int = {
    val mask = (1 << (high - low + 1)) - 1
    (value >> low) & mask
  }

  /** Extract a single bit */
  def bit(value: Int, pos: Int): Int = (value >> pos) & 1

  /** Sign extend a value from 'bits' bits to 32 bits */
  def signExtend(value: Int, bits: Int): Int = {
    val shift = 32 - bits
    (value << shift) >> shift
  }

  // Standard RISC-V instruction fields
  def opcode(word: Int): Int = extract(word, 6, 0)
  def rd(word: Int): Int = extract(word, 11, 7)
  def funct3(word: Int): Int = extract(word, 14, 12)
  def rs1(word: Int): Int = extract(word, 19, 15)
  def rs2(word: Int): Int = extract(word, 24, 20)
  def funct7(word: Int): Int = extract(word, 31, 25)

  // I-type immediate
  def immI(word: Int): Int = signExtend(word >> 20, 12)

  // S-type immediate
  def immS(word: Int): Int = {
    val imm11_5 = extract(word, 31, 25)
    val imm4_0 = extract(word, 11, 7)
    signExtend((imm11_5 << 5) | imm4_0, 12)
  }

  // B-type immediate (branch offset)
  def immB(word: Int): Int = {
    val imm12 = bit(word, 31)
    val imm10_5 = extract(word, 30, 25)
    val imm4_1 = extract(word, 11, 8)
    val imm11 = bit(word, 7)
    signExtend((imm12 << 12) | (imm11 << 11) | (imm10_5 << 5) | (imm4_1 << 1), 13)
  }

  // U-type immediate (upper immediate)
  def immU(word: Int): Int = word >> 12

  // J-type immediate (JAL offset)
  def immJ(word: Int): Int = {
    val imm20 = bit(word, 31)
    val imm10_1 = extract(word, 30, 21)
    val imm11 = bit(word, 20)
    val imm19_12 = extract(word, 19, 12)
    signExtend((imm20 << 20) | (imm19_12 << 12) | (imm11 << 11) | (imm10_1 << 1), 21)
  }
}
