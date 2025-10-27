# RISC-V Emulator

A graphical RISC-V RV32I emulator with an interactive debugger, built in Scala with Processing.

## Features

- **Complete RV32I ISA** - All 40+ base integer instructions
- **Interactive GUI** - Visual debugging with register, memory, and console views
- **Program Execution**
  - Step forward/backward through execution history
  - Run mode with automatic execution
  - Breakpoints on memory addresses
- **Memory Visualization**
  - Labeled memory sections (text, data, stack, heap)
  - Program counter and stack pointer indicators
  - Memory access highlighting (read/write)
- **Register View**
  - All 32 registers with ABI names (zero, ra, sp, a0, etc.)
  - Source/destination highlighting for current instruction
  - Hex or decimal display modes
- **Console I/O**
  - Output from print syscalls
  - Interactive input for read syscalls
  - Persistent program name display
- **Program Loading**
  - Load `.hex` files (raw hex instructions)
  - Load `.asm` files (RISC-V assembly, auto-assembled)
  - File picker for easy program switching

## Building & Running

### Prerequisites

- Scala 2.13.12
- sbt 1.11.6
- Java 21

### Build

```bash
sbt compile
```

### Run

```bash
# Run with default program (examples/fib_print.asm)
sbt run

# Run with specific program
sbt "run examples/fib_print.hex"
sbt "run path/to/program.asm"
```

## Usage

### Keyboard Shortcuts

- **S** - Step forward
- **B** - Step backward
- **R** - Run / Stop
- **D** - Toggle decimal/hex display
- **H** / **Space** - Toggle help overlay

### Mouse Controls

- **Click address** (in section header) - Jump to memory location
- **Click address** (left side) - Toggle breakpoint
- **Scroll** (in memory view) - Navigate memory

### Buttons

- **BACK** - Step backward (when history available)
- **STEP** - Execute one instruction
- **RUN/STOP** - Toggle continuous execution
- **RESET** - Reload current program
- **LOAD** - Open file picker to load new program
- **HEX/DEC** - Toggle display format

## Architecture

### Core Package (`src/main/scala/core/`)

Pure, decoupled emulation logic:

- **CPU.scala** - Immutable CPU state with registers, PC, memory
- **Memory.scala** - Byte-addressable memory with word/halfword/byte access
- **Instruction.scala** - All RV32I instructions with execution trait patterns
- **Decoder.scala** - Instruction decoder (opcode → typed instruction)
- **BitField.scala** - Bit field extraction utilities for RISC-V encoding
- **Opcode.scala** - RISC-V opcode and funct constants
- **RegisterFile.scala** - 32 RISC-V registers with x0 hardwired to zero
- **Register.scala** - ABI register name constants (zero, ra, sp, etc.)
- **ExecutionState.scala** - CPU state machine (Running, Halted, WaitingForInput)
- **Loader.scala** - Program loading from .hex and .asm files
- **IOHandler.scala** - I/O abstraction for testability (console, GUI, null)
- **Syscall.scala** - MARS-compatible syscall implementation

### GUI Package (`src/main/scala/gui/`)

MVC architecture with immutable state:

- **Visualizer.scala** - Main Processing applet, orchestrates views
- **ExecutionController.scala** - Execution state and history management
- **UIState.scala** - Display settings, memory scroll, status messages
- **DebugState.scala** - Breakpoint management
- **InputController.scala** - Console input processing for syscalls
- **DrawingHelpers.scala** - Shared rendering utilities (eliminates duplication)
- **Views:** RegisterView, MemoryView, ConsoleView, HelpOverlayView
- **Components:** UIComponents (Button, ColorScheme, MemorySections), Layout
- **Utilities:** KeyCode, ConsoleBuffer, GUIIOHandler

### Config Package (`src/main/scala/config/`)

Centralized configuration: All constants (memory size, colors, timings, GUI settings)

## Supported Instructions

### Arithmetic

`add`, `sub`, `addi`, `lui`, `auipc`

### Logical

`and`, `or`, `xor`, `andi`, `ori`, `xori`

### Shifts

`sll`, `srl`, `sra`, `slli`, `srli`, `srai`

### Comparisons

`slt`, `sltu`, `slti`, `sltiu`

### Branches

`beq`, `bne`, `blt`, `bge`, `bltu`, `bgeu`

### Jumps

`jal`, `jalr`

### Memory

`lw`, `lh`, `lhu`, `lb`, `lbu`, `sw`, `sh`, `sb`

### System

`ecall` - Supports print_int, print_string, read_int, read_char, read_string, exit

## Example Programs

Located in `examples/`:

- `fib_print.asm` - Fibonacci sequence with console output
- `fib_print.hex` - Pre-assembled version
- Also some hardcoded test programs in `src/main/scala/programs/TestPrograms.scala`

## Memory Layout

```
0x0000 - 0x0FFF  (4KB total memory)

Sections:
  0x0000 - 0x03FF  Text (code)
  0x0400 - 0x07FF  Data
  0x0800 - 0x0BFF  Heap
  0x0C00 - 0x0FFF  Stack (grows downward)
```

## Development

### Code Structure

- Immutable data structures throughout
- Functional programming patterns (foldLeft, pattern matching, sealed traits)
- Type-safe state management with sealed traits
- Separation of concerns (execution, UI, debug state all separate)
- Centralized configuration in `Config.scala`

### Modifying Constants

All configurable constants are in `config/Config.scala`:

- Memory size, section boundaries, colors
- GUI timings (frames per step, cursor blink rate)
- Window dimensions, scroll limits, buffer sizes

### Adding Instructions

1. Define case class in `Instruction.scala` extending appropriate trait
2. Add decoding logic in `Decoder.scala`
3. Instruction executes automatically via trait pattern

### Testing

Run test programs to verify functionality:

```bash
sbt "run examples/fib_print.asm"
```

## Caveats

While the core emulator (`core/` package) is fully immutable and functional, the GUI integration with Processing requires some pragmatic compromises:

- **Visualizer state:** Uses `var` fields because Processing's `PApplet` lifecycle doesn't support immutable initialization
- **ConsoleBuffer:** Singleton with synchronized mutable state to bridge between syscalls and GUI rendering
- **External assembler:** Uses `riscvassembler` library (not custom-built)
- **History limit:** Bounded to 1000 steps to prevent unbounded memory growth during long runs

These design decisions prioritize GUI responsiveness and Processing compatibility while keeping the core emulation logic pure.
