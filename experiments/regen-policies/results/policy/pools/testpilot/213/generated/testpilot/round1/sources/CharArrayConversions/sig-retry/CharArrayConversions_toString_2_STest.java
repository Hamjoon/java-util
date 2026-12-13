package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toString(Object, Converter)}.
 *
 * The implementation of {@code CharArrayConversions.toString(Object, Converter)} casts the
 * supplied source directly to {@code char[]} without an {@code instanceof} check.
 * Consequently, passing a non‑{@code char[]} source results in a {@code ClassCastException}.
 *
 * This test class reflects that behaviour:
 * <ul>
 *   <li>When the source is a {@code char[]} the method returns a new {@code String}
 *       containing the same characters and does not invoke the supplied {@code Converter}.</li>
 *   <li>When the source is not a {@code char[]} the method throws {@code ClassCastException}
 *       (the converter is never consulted).</li>
 * </ul>
 */
public class CharArrayConversions_toString_2_STest {

    @Test
    public void testToString_WithCharArray() {
        // 1) Source is a char[] – should return a String with the same characters.
        char[] source = new char[] { 'J', 'U', 'N', 'I', 'T' };
        String result = CharArrayConversions.toString(source, null);
        assertEquals("JUNIT", result);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WithNonCharArray_ThrowsClassCastException() {
        // 2) Source is NOT a char[] – the current implementation throws ClassCastException.
        Object nonCharArray = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Even though we set up the mock, the method never reaches the converter
        // because it attempts to cast the source to char[] first.
        CharArrayConversions.toString(nonCharArray, mockConverter);
    }
}
