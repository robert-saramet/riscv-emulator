package core

sealed trait InputType

object InputType {
  case object ReadInt extends InputType
  case object ReadChar extends InputType
  case class ReadString(maxLength: Int) extends InputType
}
