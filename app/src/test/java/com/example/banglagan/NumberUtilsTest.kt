package com.example.banglagan

import com.example.banglagan.utils.toBanglaString
import org.junit.Assert.assertEquals
import org.junit.Test

class NumberUtilsTest {

    @Test
    fun testIntToBanglaString() {
        assertEquals("০", 0.toBanglaString())
        assertEquals("১২৩৪৫৬৭৮৯০", 1234567890.toBanglaString())
        assertEquals("৮৬৯", 869.toBanglaString())
    }

    @Test
    fun testStringToBanglaString() {
        assertEquals("১৯০৫", "1905".toBanglaString())
        assertEquals("১৯৮৩", "1983".toBanglaString())
        assertEquals("সাল: ১৯৭১", "সাল: 1971".toBanglaString())
    }
}
