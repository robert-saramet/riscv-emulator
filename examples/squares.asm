// Print first 10 perfect squares (1, 4, 9, 16, ...)
// Each on its own line

addi x5, x0, 1          // x5 = i = 1
addi x6, x0, 11         // x6 = limit = 11

loop:
// Calculate i * i (using repeated addition)
addi x7, x5, 0          // x7 = temp = i
addi x8, x5, 0          // x8 = counter = i
addi x9, x0, 0          // x9 = result = 0

square_loop:
beq x8, x0, square_done
add x9, x9, x7          // result += i
addi x8, x8, -1         // counter--
jal x0, square_loop

square_done:
// Print result
addi x10, x9, 0         // a0 = result
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

addi x5, x5, 1          // i++
blt x5, x6, loop        // if i < limit, loop

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
