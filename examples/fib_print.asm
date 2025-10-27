// Fibonacci with syscall output
// Prints first 10 Fibonacci numbers

addi x5, x0, 0          // x5 = fib(n-2) = 0
addi x6, x0, 1          // x6 = fib(n-1) = 1
addi x7, x0, 10         // x7 = counter = 10

// Print first number (0)
addi x10, x0, 0         // a0 = 0
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print space
addi x10, x0, 32        // a0 = ' '
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Print second number (1)
addi x10, x0, 1         // a0 = 1
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print space
addi x10, x0, 32        // a0 = ' '
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

addi x7, x7, -2         // counter = 8 (already printed 2)

// Loop: calculate and print next Fibonacci number
add x8, x5, x6          // x8 = fib(n) = fib(n-2) + fib(n-1)

// Print the number
add x10, x0, x8         // a0 = fib(n)
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print space
addi x10, x0, 32        // a0 = ' '
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Update for next iteration
add x5, x0, x6          // fib(n-2) = old fib(n-1)
add x6, x0, x8          // fib(n-1) = fib(n)

addi x7, x7, -1         // counter--
bne x7, x0, -60         // if counter != 0, loop back

// Print space
addi x10, x0, 32        // a0 = ' '
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
