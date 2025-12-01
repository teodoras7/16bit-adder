import chisel3._
import chisel3.util._

class Sumator1 extends Module {
  val io = IO(new Bundle {
    val a   = Input(Bool())
    val b   = Input(Bool())
    val cin = Input(Bool())
    val s   = Output(Bool())
    val p   = Output(Bool())
    val g   = Output(Bool())
  })

  io.p := io.a ^ io.b
  io.g := io.a & io.b
  io.s := io.p ^ io.cin
}

// --- Unitatea CLA (folosită și la 4 biți și la 16 biți) ---
class CLAUnit extends Module {
  val io = IO(new Bundle {
    val pIn = Input(UInt(4.W))
    val gIn = Input(UInt(4.W))
    val cin = Input(Bool())
    val carries = Output(UInt(3.W))
    val P_group = Output(Bool())
    val G_group = Output(Bool())
  })

  val p = io.pIn.asBools
  val g = io.gIn.asBools
  val c0 = io.cin

  val c1 = g(0) | (p(0) & c0)
  val c2 = g(1) | (p(1) & g(0)) | (p(1) & p(0) & c0)
  val c3 = g(2) | (p(2) & g(1)) | (p(2) & p(1) & g(0)) | (p(2) & p(1) & p(0) & c0)

  io.carries := Cat(c3, c2, c1)
  io.P_group := p(0) & p(1) & p(2) & p(3)
  io.G_group := g(3) | (p(3) & g(2)) | (p(3) & p(2) & g(1)) | (p(3) & p(2) & p(1) & g(0))
}