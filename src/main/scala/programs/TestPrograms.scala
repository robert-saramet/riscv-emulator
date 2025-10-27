package programs

object TestPrograms {
  // Test 1: Simple addition - RESULT: x1 = 15
  val test1_addition: Vector[Int] = Vector(
    0x00500093, // addi x1, x0, 5
    0x00a00113, // addi x2, x0, 10
    0x002080b3, // add x1, x1, x2     (x1 = 5 + 10 = 15)
    0x00000013 // nop
  )

  // Test 2: Count to 10 - RESULT: x1 = 10
  val test2_loop: Vector[Int] = Vector(
    0x00000093, // addi x1, x0, 0
    0x00a00113, // addi x2, x0, 10
    0x00108093, // addi x1, x1, 1
    0xfe209ee3, // bne x1, x2, -4
    0x00000013 // nop (x1 = 10)
  )

  // Test 3: Subtraction - RESULT: x1 = 3
  val test3_subtraction: Vector[Int] = Vector(
    0x01400093, // addi x1, x0, 20
    0x01100113, // addi x2, x0, 17
    0x402080b3, // sub x1, x1, x2     (x1 = 20 - 17 = 3)
    0x00000013 // nop
  )

  // Test 4: Memory - RESULT: x1 = 99
  val test4_memory: Vector[Int] = Vector(
    0x02000113, // addi x2, x0, 32
    0x06300193, // addi x3, x0, 99
    0x00312023, // sw x3, 0(x2)       (mem[32] = 99)
    0x00012083, // lw x1, 0(x2)       (x1 = 99)
    0x00000013 // nop
  )

  // Test 5: Function adds 50 - RESULT: x1 = 55
  val test5_function: Vector[Int] = Vector(0x00500093, // addi x1, x0, 5
    0x00c002ef, // jal x5, 12         (call function)
    0x00000013, // nop                (x1 = 55)
    0x00000013, // nop
    0x03200113, // addi x2, x0, 50
    0x002080b3, // add x1, x1, x2
    0x00028067 // jalr x0, x5, 0
  )

  // Test 6: XOR - RESULT: x1 = 6
  val test6_xor: Vector[Int] = Vector(
    0x00c00093, // addi x1, x0, 12    (0b1100)
    0x00a00113, // addi x2, x0, 10    (0b1010)
    0x0020c0b3, // xor x1, x1, x2     (0b0110 = 6)
    0x00000013 // nop
  )

  // Test 7: Sum 1 to 5 - RESULT: x1 = 15
  val test7_accumulator: Vector[Int] = Vector(0x00000093, // addi x1, x0, 0     (sum = 0)
    0x00100113, // addi x2, x0, 1     (i = 1)
    0x00600193, // addi x3, x0, 6     (limit = 6)
    0x002080b3, // add x1, x1, x2     (sum += i)
    0x00110113, // addi x2, x2, 1     (i++)
    0xfe314ae3, // blt x2, x3, -12    (if i < 6, loop)
    0x00000013 // nop (x1 = 1+2+3+4+5 = 15)
  )

  // Test 8: Conditional - RESULT: x1 = 42
  val test8_conditional: Vector[Int] = Vector(0x00500093, // addi x1, x0, 5
    0x00500113, // addi x2, x0, 5
    0x00208463, // beq x1, x2, +8     (equal, so skip next 2)
    0x06400093, // addi x1, x0, 100   (skipped)
    0x00000013, // nop                (skipped)
    0x02a00093, // addi x1, x0, 42    (x1 = 42)
    0x00000013 // nop
  )

  val simple = test4_memory
}
