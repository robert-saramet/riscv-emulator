package core

/**
 * Represents the execution state of the CPU.
 * Uses sealed trait for type-safe state management.
 */
sealed trait ExecutionState

object ExecutionState {
  /** CPU is running normally */
  case object Running extends ExecutionState

  /** CPU has halted (exit syscall) */
  case object Halted extends ExecutionState

  /** CPU is waiting for input */
  sealed trait WaitingForInput extends ExecutionState {
    def inputType: InputType
  }

  case object WaitingForInt extends WaitingForInput {
    val inputType: InputType = InputType.ReadInt
  }

  case object WaitingForChar extends WaitingForInput {
    val inputType: InputType = InputType.ReadChar
  }

  case class WaitingForString(maxLength: Int) extends WaitingForInput {
    val inputType: InputType = InputType.ReadString(maxLength)
  }
}
