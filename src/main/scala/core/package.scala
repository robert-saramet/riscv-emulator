/**
 * Core RISC-V emulation logic, completely decoupled from GUI.
 *
 * Key classes:
 * - [[CPU]]: Register file, PC, execution state, and instruction execution
 * - [[Memory]]: 4KB memory with word/halfword/byte access
 * - [[Instruction]]: All 40+ RV32I instructions with execution patterns
 * - [[Decoder]]: Decodes 32-bit words into Instruction objects
 * - [[Loader]]: Loads programs from .hex and .asm files
 * - [[IOHandler]]: I/O abstraction for syscalls (console, GUI, null)
 *
 * The core package has no dependencies on GUI code and can be used
 * standalone for headless emulation or testing.
 */
package object core {}
