import chisel3._
import chisel3.util._
import chisel3.stage.ChiselStage

class Sumator16 extends Module {
  val io = IO(new Bundle {
    val a    = Input(UInt(16.W))
    val b    = Input(UInt(16.W))
    val cin  = Input(Bool())
    val sum  = Output(UInt(16.W))
    val cout = Output(Bool())
  })

  val blocks = Seq.fill(4)(Module(new Sumator4)) // Folosește clasa din Fișierul 2
  val mainCLA = Module(new CLAUnit)                 // Folosește clasa din Fișierul 1

  val P_vals = Wire(Vec(4, Bool()))
  val G_vals = Wire(Vec(4, Bool()))
  val sum_parts = Wire(Vec(4, UInt(4.W)))

  mainCLA.io.cin := io.cin

  for (i <- 0 until 4) {
    blocks(i).io.a := io.a((i+1)*4 - 1, i*4)
    blocks(i).io.b := io.b((i+1)*4 - 1, i*4)

    P_vals(i) := blocks(i).io.P
    G_vals(i) := blocks(i).io.G
    sum_parts(i) := blocks(i).io.sum

    if (i == 0) blocks(i).io.cin := io.cin
    else blocks(i).io.cin := mainCLA.io.carries(i-1)
  }

  mainCLA.io.pIn := P_vals.asUInt
  mainCLA.io.gIn := G_vals.asUInt

  io.sum := sum_parts.asUInt
  io.cout := mainCLA.io.G_group | (mainCLA.io.P_group & io.cin)
}

object Sumator16 extends App {
  (new ChiselStage).emitVerilog(new Sumator16, Array("--target-dir", "generated"))
}
