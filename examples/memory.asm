// Memory load/store test
// Stores value 99 to memory address 32, then loads it back
// Result: x1 = 99

addi x2, x0, 32     // Set address pointer to 32
addi x3, x0, 99     // Set value to 99
sw x3, 0(x2)        // Store 99 to memory[32]
lw x1, 0(x2)        // Load from memory[32] into x1
nop
