package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToAtomicLong_39_STest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // Already an AtomicLong should be returned with the same numeric value
        AtomicLong original = new AtomicLong(123L);
        AtomicLong result = Converter.convertToAtomicLong(original);
        assertNotNull("Result should not be null", result);
        // The method may return a new instance; verify the value is preserved
        assertEquals("AtomicLong value should be preserved", original.get(), result.get());

        // Long value
        AtomicLong fromLong = Converter.convertToAtomicLong(Long.valueOf(456L));
        assertNotNull(fromLong);
        assertEquals(456L, fromLong.get());

        // Integer value (auto‑widened to long)
        AtomicLong fromInt = Converter.convertToAtomicLong(Integer.valueOf(78));
        assertNotNull(fromInt);
        assertEquals(78L, fromInt.get());

        // String that can be parsed as a number
        AtomicLong fromString = Converter.convertToAtomicLong("99");
        assertNotNull(fromString);
        assertEquals(99L, fromString.get());

        // String with whitespace – should be trimmed and parsed
        AtomicLong fromStringWs = Converter.convertToAtomicLong("  101  ");
        assertNotNull(fromStringWs);
        assertEquals(101L, fromStringWs.get());

        // Double value – fractional part should be truncated (as per typical conversion rules)
        AtomicLong fromDouble = Converter.convertToAtomicLong(Double.valueOf(12.9));
        assertNotNull(fromDouble);
        assertEquals(12L, fromDouble.get());

        // Unsupported type should throw an IllegalArgumentException
        try {
            Converter.convertToAtomicLong(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
