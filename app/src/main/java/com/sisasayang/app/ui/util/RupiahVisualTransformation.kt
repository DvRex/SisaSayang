package com.sisasayang.app.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation that formats raw digits with Indonesian thousand separator (dot '.').
 * For example, "50000" is visually displayed as "50.000" while the underlying TextFieldValue
 * preserves the raw digits without erratic cursor jumps.
 */
class RupiahVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formatted = StringBuilder()
        val origToTrans = IntArray(raw.length + 1)
        val n = raw.length

        for (i in 0 until n) {
            origToTrans[i] = formatted.length
            formatted.append(raw[i])
            val remaining = n - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                formatted.append('.')
            }
        }
        origToTrans[n] = formatted.length

        val transToOrig = IntArray(formatted.length + 1)
        var origIdx = 0
        for (i in 0 until formatted.length) {
            transToOrig[i] = origIdx
            if (formatted[i] != '.') {
                origIdx++
            }
        }
        transToOrig[formatted.length] = raw.length

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                return origToTrans[clamped]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return transToOrig[clamped]
            }
        }

        return TransformedText(AnnotatedString(formatted.toString()), offsetMapping)
    }
}
