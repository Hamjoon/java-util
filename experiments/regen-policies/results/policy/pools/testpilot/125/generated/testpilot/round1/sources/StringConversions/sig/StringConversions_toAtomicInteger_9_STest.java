package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicInteger(Object, Converter)}.
 */
public class StringConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // ----- 1. Null input should return null -----
        Converter dummyConverter = Mockito.mock(Converter.class);
        assertNull("Null source must produce null", StringConversions.toAtomicInteger(null, dummyConverter));

        // ----- 2. Already an AtomicInteger should be returned unchanged -----
        AtomicInteger original = new AtomicInteger(42);
        AtomicInteger resultFromAtomic = StringConversions.toAtomicInteger(original, dummyConverter);
        assertSame("Existing AtomicInteger should be returned unchanged", original, resultFromAtomic);
        assertEquals(42, resultFromAtomic.get());

        // ----- 3. Numeric types (Integer, Long, etc.) should be converted correctly -----
        Integer intVal = 7;
        AtomicInteger fromInteger = StringConversions.toAtomicInteger(intVal, dummyConverter);
        assertNotNull(fromInteger);
        assertEquals(7, fromInteger.get());

        Long longVal = 123L;
        AtomicInteger fromLong = StringConversions.toAtomicInteger(longVal, dummyConverter);
        assertNotNull(fromLong);
        assertEquals(123, fromLong.get());

        // ----- 4. CharSequence (String) conversion -----
        AtomicInteger fromString = StringConversions.toAtomicInteger("  256  ", dummyConverter);
        assertNotNull(fromString);
        assertEquals(256, fromString.get());

        // ----- 5. Empty or whitespace‑only string should yield null -----
        assertNull("Empty string should produce null",
                StringConversions.toAtomicInteger("", dummyConverter));
        assertNull("Whitespace‑only string should produce null",
                StringConversions.toAtomicInteger("   ", dummyConverter));

        // ----- 6. Use of the supplied Converter for an unknown type -----
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning an Integer value for the custom object
        Mockito.when(mockConverter.convert(customObj, Integer.class)).thenReturn(777);
        AtomicInteger fromCustom = StringConversions.toAtomicInteger(customObj, mockConverter);
        assertNotNull(fromCustom);
        assertEquals(777, fromCustom.get());

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(customObj, Integer.class);
    }
}
