// Sum numbers from 1 to 5
// Result: x1 = 15 (1+2+3+4+5)

addi x1, x0, 0      // sum = 0
addi x2, x0, 1      // i = 1
addi x3, x0, 6      // limit = 6
add x1, x1, x2      // sum += i
addi x2, x2, 1      // i++
blt x2, x3, -12     // if i < 6, loop back
nop                 // Done
