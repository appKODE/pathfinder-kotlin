package ru.kode.pathfinder

import kotlin.test.Test
import kotlin.test.assertEquals

class Md5Test {
  @Test
  fun rfc1321_test_suite() {
    mapOf(
      "" to "d41d8cd98f00b204e9800998ecf8427e",
      "abc" to "900150983cd24fb0d6963f7d28e17f72",
      "abcdefghijklmnopqrstuvwxyz" to "c3fcd3d76192e4007dfb496cca67e13b",
      // 80 bytes: two blocks, padding in a separate one
      "1234567890".repeat(8) to "57edf4a22be3c955ac49da2e2107b67a",
    ).forEach { (input, expected) ->
      val actual = md5(input.encodeToByteArray()).joinToString("") {
        (it.toInt() and 0xFF).toString(16).padStart(2, '0')
      }
      assertEquals(expected, actual, "md5(\"$input\")")
    }
  }
}
