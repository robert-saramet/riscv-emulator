// Print powers of 2: 1, 2, 4, 8, 16, 32, 64, 128, 256, 512
// Each on its own line

addi x5, x0, 1          // x5 = value = 1
addi x6, x0, 10         // x6 = count = 10

loop:
// Print current value
addi x10, x5, 0         // a0 = value
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// value *= 2 (shift left by 1)
slli x5, x5, 1

addi x6, x6, -1         // count--
bne x6, x0, loop        // if count != 0, loop

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
