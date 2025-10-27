name := "riscv-emulator"
version := "0.1"
scalaVersion := "2.13.12"

libraryDependencies ++= Seq(
  "org.processing" % "core" % "3.3.7",
  "com.carlosedp" %% "riscvassembler" % "1.10.0"
)

fork := true
