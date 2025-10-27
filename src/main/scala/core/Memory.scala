package core

import config.Config.Memory._

/**
 * Immutable byte-addressable memory for RISC-V emulator.
 *
 * Supports word, halfword, and byte access with sign extension.
 * Internally stores 32-bit words, masking for smaller access sizes.
 */
case class Memory(private val data: Vector[Int] = Vector.fill(SIZE_WORDS)(0)) {
  def readWord(addr: Int): Int = {
    val index = addr / 4
    if (index >= 0 && index < data.length) data(index)
    else 0
  }

  def writeWord(addr: Int, value: Int): Memory = {
    val index = addr / 4
    if (index >= 0 && index < data.length) {
      Memory(data.updated(index, value))
    } else {
      this
    }
  }

  def readByte(addr: Int): Int = {
    val word = readWord(addr & ~3)
    val byteOffset = addr & 3
    val byte = (word >> (byteOffset * 8)) & 0xff
    byte
  }

  def readByteSigned(addr: Int): Int = {
    val byte = readByte(addr)
    // Sign extend from 8 bits
    if ((byte & 0x80) != 0) byte | 0xffffff00
    else byte
  }

  def readHalfword(addr: Int): Int = {
    val word = readWord(addr & ~3)
    val halfOffset = (addr & 2) >> 1
    val half = (word >> (halfOffset * 16)) & 0xffff
    half
  }

  def readHalfwordSigned(addr: Int): Int = {
    val half = readHalfword(addr)
    // Sign extend from 16 bits
    if ((half & 0x8000) != 0) half | 0xffff0000
    else half
  }

  def writeByte(addr: Int, value: Int): Memory = {
    val wordAddr = addr & ~3
    val byteOffset = addr & 3
    val word = readWord(wordAddr)
    val mask = ~(0xff << (byteOffset * 8))
    val newWord = (word & mask) | ((value & 0xff) << (byteOffset * 8))
    writeWord(wordAddr, newWord)
  }

  def writeHalfword(addr: Int, value: Int): Memory = {
    val wordAddr = addr & ~3
    val halfOffset = (addr & 2) >> 1
    val word = readWord(wordAddr)
    val mask = ~(0xffff << (halfOffset * 16))
    val newWord = (word & mask) | ((value & 0xffff) << (halfOffset * 16))
    writeWord(wordAddr, newWord)
  }

  def readString(addr: Int, maxLength: Int = MAX_STRING_LENGTH): String = {
    val builder = new StringBuilder
    var currentAddr = addr
    var byte = readByte(currentAddr)
    var length = 0

    while (byte != 0 && length < maxLength) {
      builder.append(byte.toChar)
      currentAddr += 1
      byte = readByte(currentAddr)
      length += 1
    }

    builder.toString()
  }
}
