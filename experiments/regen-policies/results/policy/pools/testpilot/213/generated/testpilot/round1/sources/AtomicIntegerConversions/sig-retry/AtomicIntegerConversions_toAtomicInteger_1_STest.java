package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicIntegerConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicIntegerConversions_toAtomicInteger_1_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Null source should return null (no conversion possible)
        // Provide a mock Converter that safely returns null for a null source to avoid NPE.
        Converter nullSourceConverter = Mockito.mock(Converter.class);
        Mockito.when(nullSourceConverter.convert(Mockito.isNull(), Mockito.eq(AtomicInteger.class)))
               .thenReturn(null);
        assertNull("Null source should yield null result",
                AtomicIntegerConversions.toAtomicInteger(null, nullSourceConverter));

        // 2. Source already an AtomicInteger should be returned unchanged
        AtomicInteger original = new AtomicInteger(10);
        assertSame("AtomicInteger instance should be returned as‑is",
                original,
                AtomicIntegerConversions.toAtomicInteger(original, null));

        // 3. Numeric source (Integer) should be converted to a new AtomicInteger with the same value
        AtomicInteger fromInt = AtomicIntegerConversions.toAtomicInteger(Integer.valueOf(42), null);
        assertNotNull("Conversion from Integer must not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer source", 42, fromInt.get());

        // 4. String source that represents a number should be parsed correctly
        AtomicInteger fromString = AtomicIntegerConversions.toAtomicInteger("123", null);
        assertNotNull("Conversion from numeric String must not be null", fromString);
        assertEquals("AtomicInteger value should match parsed String", 123, fromString.get());

        // 5. For an unsupported type the method should delegate to the supplied Converter
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicInteger delegatedResult = new AtomicInteger(99);
        // Expect the converter to be asked to convert the unknown object to AtomicInteger
        Mockito.when(mockConverter.convert(unknown, AtomicInteger.class)).thenReturn(delegatedResult);

        AtomicInteger fromConverter = AtomicIntegerConversions.toAtomicInteger(unknown, mockConverter);
        assertSame("Result should be the instance returned by the Converter",
                delegatedResult, fromConverter);
        Mockito.verify(mockConverter).convert(unknown, AtomicInteger.class);
    }
}
