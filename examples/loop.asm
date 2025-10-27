// Count from 0 to 10 using a loop
// Result: x1 = 10

addi x1, x0, 0      // Initialize counter to 0
addi x2, x0, 10     // Set limit to 10
addi x1, x1, 1      // Increment counter
bne x1, x2, -4      // If counter != 10, jump back
nop                 // Done
