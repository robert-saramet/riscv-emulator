// Print integers using syscalls
// Syscall 1: print_int (a0 = value)
// Syscall 11: print_char (a0 = char)
// Syscall 10: exit

// Print "42"
addi x10, x0, 42        // a0 = 42
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline (ASCII 10)
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Print "123"
addi x10, x0, 123       // a0 = 123
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
