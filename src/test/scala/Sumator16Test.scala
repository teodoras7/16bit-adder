import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec

class Sumator16Test extends AnyFlatSpec with ChiselScalatestTester {

  "Sumator16" should "pass all VHDL test vectors" in {
    test(new Sumator16) { dut =>

      def check(valA: Int, valB: Int, valCin: Int, testName: String): Unit = {
        dut.io.a.poke(valA.U)
        dut.io.b.poke(valB.U)
        dut.io.cin.poke(valCin.B)

        dut.clock.step(1)

        val total = valA + valB + valCin
        val expectedSum = total & 0xFFFF
        val expectedCout = (total >> 16) & 1

        dut.io.sum.expect(expectedSum.U)
        dut.io.cout.expect(expectedCout.B)

        println(s"$testName: PASS (Input: $valA + $valB + $valCin)")
      }

      check(0xAAAA, 0x5555, 0, "Test 1")
      check(0xFFFF, 0x0001, 0, "Test 2")
      check(0x7FFF, 0x0001, 1, "Test 3")
      check(0xA3CD, 0x3333, 1, "Test 4")
      check(0xFFFF, 0xFFFF, 1, "Test 5")
    }
  }
}