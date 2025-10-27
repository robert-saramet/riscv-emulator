// Compute factorial of 5 (5! = 120)
// Result printed to console

addi x5, x0, 5          // x5 = n = 5
addi x6, x0, 1          // x6 = result = 1

// Loop: result *= n, n--
mul_loop:
beq x5, x0, done        // if n == 0, done

// result *= n (using repeated addition since we don't have mul)
addi x7, x6, 0          // x7 = temp = result
addi x8, x5, 0          // x8 = counter = n
addi x6, x0, 0          // result = 0

add_loop:
beq x8, x0, add_done    // if counter == 0, done adding
add x6, x6, x7          // result += temp
addi x8, x8, -1         // counter--
jal x0, add_loop        // loop

add_done:
addi x5, x5, -1         // n--
jal x0, mul_loop        // loop

done:
// Print result
addi x10, x6, 0         // a0 = result
addi x17, x0, 1         // a7 = syscall 1 (print_int)
ecall

// Print newline
addi x10, x0, 10        // a0 = '\n'
addi x17, x0, 11        // a7 = syscall 11 (print_char)
ecall

// Exit
addi x17, x0, 10        // a7 = syscall 10 (exit)
ecall
