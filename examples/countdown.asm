// Countdown from 10 to 1
// Prints each number on its own line

addi x5, x0, 10         // x5 = 10 (counter)

// Loop: print number and decrement
addi x10, x5, 0         // a0 = counter value
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

addi x5, x5, -1         // counter--
bne x5, x0, -28         // if counter != 0, loop

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
