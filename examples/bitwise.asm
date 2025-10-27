// Demonstrate bitwise operations
// Prints results of AND, OR, XOR on two numbers

addi x5, x0, 12         // x5 = a = 12 (0b1100)
addi x6, x0, 10         // x6 = b = 10 (0b1010)

// AND
and x7, x5, x6          // x7 = a & b = 8 (0b1000)
addi x10, x7, 0         // a0 = result
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// OR
or x7, x5, x6           // x7 = a | b = 14 (0b1110)
addi x10, x7, 0         // a0 = result
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// XOR
xor x7, x5, x6          // x7 = a ^ b = 6 (0b0110)
addi x10, x7, 0         // a0 = result
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
