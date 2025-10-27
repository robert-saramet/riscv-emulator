// Echo program - demonstrates input syscalls
// Reads an integer, prints it
// Reads a character, prints it
// Repeats indefinitely

loop:
// Print prompt for integer
addi x10, x0, 73         // a0 = 'I'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 58         // a0 = ':'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 32         // a0 = ' '
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Read integer
addi x17, x0, 5          // a7 = syscall 5 (read_int)
ecall
// Result is now in a0 (x10)

// Store the integer in x5 for later
addi x5, x10, 0

// Print "You entered: "
addi x10, x0, 89         // a0 = 'Y'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 111        // a0 = 'o'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 117        // a0 = 'u'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 32         // a0 = ' '
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 101        // a0 = 'e'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 110        // a0 = 'n'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 116        // a0 = 't'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 101        // a0 = 'e'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 114        // a0 = 'r'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 101        // a0 = 'e'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 100        // a0 = 'd'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 58         // a0 = ':'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 32         // a0 = ' '
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Print the integer
addi x10, x5, 0          // a0 = stored integer
addi x17, x0, 1          // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10         // a0 = '\n'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Print prompt for character
addi x10, x0, 67         // a0 = 'C'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 58         // a0 = ':'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 32         // a0 = ' '
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Read character
addi x17, x0, 12         // a7 = syscall 12 (read_char)
ecall
// Result is now in a0 (x10)

// Store the character in x6
addi x6, x10, 0

// Print "Echo: "
addi x10, x0, 69         // a0 = 'E'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 99         // a0 = 'c'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 104        // a0 = 'h'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 111        // a0 = 'o'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 58         // a0 = ':'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

addi x10, x0, 32         // a0 = ' '
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Print the character
addi x10, x6, 0          // a0 = stored character
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Print newline
addi x10, x0, 10         // a0 = '\n'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Print newline (blank line for readability)
addi x10, x0, 10         // a0 = '\n'
addi x17, x0, 11         // a7 = syscall 11 (print_char)
ecall

// Loop back to start
jal x0, loop
