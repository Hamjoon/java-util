package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link StringBuilderConversions}.
 *
 * Covers:
 *   • Normal behaviour with String, Integer and custom objects.
 *   • Edge cases: null source, null converter.
 *   • Verification that the supplied {@link Converter} is never used.
 *
 * The test class resides in the same package as the class under test,
 * allowing access to the package‑private static method.
 */
public class StringBuilderConversionsTest {

    /*** 1️⃣ Basic use‑case – String input ***/
    @Test
    public void basic_toString_withString_returnsSameString() {
        Converter conv = new Converter(new ConverterOptions());
        String src = "hello";
        String result = StringBuilderConversions.toString(src, conv);
        assertEquals("hello", result);
    }

    /*** 2️⃣ Edge case – source object is null (expected NPE) ***/
    @Test(expected = NullPointerException.class)
    public void toString_nullFrom_throwsNPE() {
        Converter conv = new Converter(new ConverterOptions());
        StringBuilderConversions.toString(null, conv);
    }

    /*** 3️⃣ Edge case – converter argument is null (should be ignored) ***/
    @Test
    public void toString_nullConverter_ignoresConverter() {
        String src = "nullConverter";
        String result = StringBuilderConversions.toString(src, null);
        assertEquals("nullConverter", result);
    }

    /*** 4️⃣ Custom object with overridden toString ***/
    @Test
    public void toString_customObject_returnsCustomToString() {
        Converter conv = new Converter(new ConverterOptions());
        Object custom = new Object() {
            @Override public String toString() { return "customString"; }
        };
        String result = StringBuilderConversions.toString(custom, conv);
        assertEquals("customString", result);
    }

    /*** 5️⃣ Non‑String object (Integer) ***/
    @Test
    public void toString_integerObject_returnsIntegerString() {
        Converter conv = new Converter(new ConverterOptions());
        Integer src = 42;
        String result = StringBuilderConversions.toString(src, conv);
        assertEquals("42", result);
    }

    /*** 6️⃣ Verify that the method never interacts with the supplied Converter ***/
    @Test
    public void toString_doesNotUseConverter() {
        Converter mockConv = Mockito.mock(Converter.class);
        String src = "noInteraction";
        String result = StringBuilderConversions.toString(src, mockConv);
        assertEquals("noInteraction", result);
        // No method on the mock should have been called
        Mockito.verifyZeroInteractions(mockConv);
    }
}
