package gui

import core._

/**
 * Manages CPU execution state, stepping, and history.
 * Separates execution logic from UI concerns.
 */
case class ExecutionController(
  cpu: CPU,
  isRunning: Boolean = false,
  history: List[CPU] = List.empty,
  wasRunningBeforeInput: Boolean = false
) {
  private val maxHistory = 1000

  /** Execute one instruction, saving current state to history */
  def stepForward(): ExecutionController = {
    val newHistory = (cpu :: history).take(maxHistory)
    val newCpu = cpu.step()
    copy(cpu = newCpu, history = newHistory)
  }

  /** Step backward in execution history */
  def stepBackward(): ExecutionController = {
    history match {
      case head :: tail => copy(cpu = head, history = tail)
      case Nil => this // No history to step back to
    }
  }

  /** Toggle running state */
  def toggleRunning(): ExecutionController = {
    copy(isRunning = !isRunning)
  }

  /** Start running */
  def start(): ExecutionController = copy(isRunning = true)

  /** Stop running */
  def stop(): ExecutionController = copy(isRunning = false)

  /** Reset with new CPU state */
  def reset(newCpu: CPU): ExecutionController = {
    ExecutionController(cpu = newCpu)
  }

  /** Check if execution should pause (breakpoint, halt, or waiting for input) */
  def shouldPause(breakpoints: Set[Int]): Boolean = {
    breakpoints.contains(cpu.pc) || cpu.isHalted || cpu.isWaitingForInput
  }

  /** Handle pause logic - returns updated controller and reason */
  def handlePause(breakpoints: Set[Int]): (ExecutionController, Option[PauseReason]) = {
    if (shouldPause(breakpoints)) {
      val reason =
        if (cpu.isWaitingForInput) Some(PauseReason.WaitingForInput)
        else if (cpu.isHalted) Some(PauseReason.Halted)
        else if (breakpoints.contains(cpu.pc)) Some(PauseReason.Breakpoint)
        else None

      // Save running state if pausing for input
      val wasRunning = if (cpu.isWaitingForInput) isRunning else wasRunningBeforeInput
      (copy(isRunning = false, wasRunningBeforeInput = wasRunning), reason)
    } else {
      (this, None)
    }
  }

  /** Resume from input, restoring running state if needed */
  def resumeFromInput(newCpu: CPU): ExecutionController = {
    copy(
      cpu = newCpu,
      isRunning = wasRunningBeforeInput,
      wasRunningBeforeInput = false
    )
  }

  /** Check if we can step backward */
  def canStepBackward: Boolean = history.nonEmpty
}

sealed trait PauseReason
object PauseReason {
  case object Breakpoint extends PauseReason
  case object Halted extends PauseReason
  case object WaitingForInput extends PauseReason
}
