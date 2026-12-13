package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link Converter#convertToAtomicInteger(Object)}.
 */
public class Converter_convertToAtomicInteger_38_SBDTest {

    @Test
    public void testConvertToAtomicInteger() {
        // 1. Null input should return null
        assertNull("Null input must return null", Converter.convertToAtomicInteger(null));

        // 2. Direct Integer conversion
        AtomicInteger fromInt = Converter.convertToAtomicInteger(Integer.valueOf(5));
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer source", 5, fromInt.get());

        // 3. String containing a valid integer
        AtomicInteger fromString = Converter.convertToAtomicInteger("42");
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String source", 42, fromString.get());

        // 4. Long conversion (should be narrowed to int)
        AtomicInteger fromLong = Converter.convertToAtomicInteger(Long.valueOf(7L));
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicInteger value should match the Long source", 7, fromLong.get());

        // 5. Verify that a non‑numeric String results in a conversion exception
        try {
            Converter.convertToAtomicInteger("not-a-number");
            fail("Expected an exception when converting a non‑numeric String");
        } catch (Exception e) {
            // The exact exception type may vary (e.g., ConvertException, IllegalArgumentException);
            // We only assert that an exception is thrown.
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
