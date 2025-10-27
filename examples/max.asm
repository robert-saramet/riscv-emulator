// Find maximum of three numbers: 42, 17, 99
// Prints the maximum

addi x5, x0, 42         // x5 = a = 42
addi x6, x0, 17         // x6 = b = 17
addi x7, x0, 99         // x7 = c = 99

// max = a
addi x8, x5, 0          // x8 = max = a

// if b > max, max = b
blt x8, x6, set_b
jal x0, check_c

set_b:
addi x8, x6, 0          // max = b

check_c:
// if c > max, max = c
blt x8, x7, set_c
jal x0, done

set_c:
addi x8, x7, 0          // max = c

done:
// Print result
addi x10, x8, 0         // a0 = max
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
