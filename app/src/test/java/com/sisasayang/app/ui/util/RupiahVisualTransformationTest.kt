package com.sisasayang.app.ui.util

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class RupiahVisualTransformationTest {

    private val transformation = RupiahVisualTransformation()

    @Test
    fun `empty string returns empty with identity mapping`() {
        val result = transformation.filter(AnnotatedString(""))
        assertEquals("", result.text.text)
        assertEquals(0, result.offsetMapping.originalToTransformed(0))
        assertEquals(0, result.offsetMapping.transformedToOriginal(0))
    }

    @Test
    fun `single and double digits return unchanged`() {
        val res1 = transformation.filter(AnnotatedString("5"))
        assertEquals("5", res1.text.text)
        assertEquals(1, res1.offsetMapping.originalToTransformed(1))
        assertEquals(1, res1.offsetMapping.transformedToOriginal(1))

        val res2 = transformation.filter(AnnotatedString("50"))
        assertEquals("50", res2.text.text)
        assertEquals(2, res2.offsetMapping.originalToTransformed(2))
    }

    @Test
    fun `three digits return unchanged`() {
        val res = transformation.filter(AnnotatedString("500"))
        assertEquals("500", res.text.text)
        assertEquals(3, res.offsetMapping.originalToTransformed(3))
        assertEquals(3, res.offsetMapping.transformedToOriginal(3))
    }

    @Test
    fun `four digits format with one dot`() {
        val res = transformation.filter(AnnotatedString("5000"))
        assertEquals("5.000", res.text.text)

        // Offset mapping verification
        // original:  0  1    2  3  4 (length 4)
        // chars:        5    0  0  0
        // transformed: 0  1  2 3  4  5 (length 5)
        // chars:          5  . 0  0  0
        assertEquals(0, res.offsetMapping.originalToTransformed(0))
        assertEquals(2, res.offsetMapping.originalToTransformed(1)) // after '5' and dot '.'
        assertEquals(3, res.offsetMapping.originalToTransformed(2)) // after '50'
        assertEquals(4, res.offsetMapping.originalToTransformed(3))
        assertEquals(5, res.offsetMapping.originalToTransformed(4))

        // reverse
        assertEquals(0, res.offsetMapping.transformedToOriginal(0))
        assertEquals(1, res.offsetMapping.transformedToOriginal(1))
        assertEquals(1, res.offsetMapping.transformedToOriginal(2)) // at dot '.'
        assertEquals(2, res.offsetMapping.transformedToOriginal(3))
        assertEquals(3, res.offsetMapping.transformedToOriginal(4))
        assertEquals(4, res.offsetMapping.transformedToOriginal(5))
    }

    @Test
    fun `millions format with two dots`() {
        val res = transformation.filter(AnnotatedString("1500000"))
        assertEquals("1.500.000", res.text.text)
        assertEquals(9, res.text.length)

        // end cursor maps to end
        assertEquals(9, res.offsetMapping.originalToTransformed(7))
        assertEquals(7, res.offsetMapping.transformedToOriginal(9))
    }

    @Test
    fun `hundreds of millions format accurately`() {
        val res = transformation.filter(AnnotatedString("123456789"))
        assertEquals("123.456.789", res.text.text)
        assertEquals(11, res.text.length)
    }
}
