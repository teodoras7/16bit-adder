import chisel3._
import chisel3.util._

class Sumator4 extends Module {
  val io = IO(new Bundle {
    val a   = Input(UInt(4.W))
    val b   = Input(UInt(4.W))
    val cin = Input(Bool())
    val sum = Output(UInt(4.W))
    val P   = Output(Bool())
    val G   = Output(Bool())
  })

  val sumatoare = Seq.fill(4)(Module(new Sumator1)) // Folosește clasa din Fișierul 1
  val cla = Module(new CLAUnit)                        // Folosește clasa din Fișierul 1

  val p_vec = Wire(Vec(4, Bool()))
  val g_vec = Wire(Vec(4, Bool()))
  val s_vec = Wire(Vec(4, Bool()))

  cla.io.cin := io.cin

  for (i <- 0 until 4) {
    sumatoare(i).io.a := io.a(i)
    sumatoare(i).io.b := io.b(i)

    p_vec(i) := sumatoare(i).io.p
    g_vec(i) := sumatoare(i).io.g
    s_vec(i) := sumatoare(i).io.s

    if (i == 0) sumatoare(i).io.cin := io.cin
    else sumatoare(i).io.cin := cla.io.carries(i-1)
  }

  cla.io.pIn := p_vec.asUInt
  cla.io.gIn := g_vec.asUInt

  io.sum := s_vec.asUInt
  io.P   := cla.io.P_group
  io.G   := cla.io.G_group
}