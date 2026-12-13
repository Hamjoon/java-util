package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicIntegerConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicIntegerConversions_toAtomicInteger_1_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from an Integer
        AtomicInteger fromInt = AtomicIntegerConversions.toAtomicInteger(10, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer source", 10, fromInt.get());

        // 2. Conversion from a numeric String
        AtomicInteger fromString = AtomicIntegerConversions.toAtomicInteger("20", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the parsed String", 20, fromString.get());

        // 3. Passing an already‑AtomicInteger should return the same instance
        AtomicInteger original = new AtomicInteger(30);
        AtomicInteger fromAtomic = AtomicIntegerConversions.toAtomicInteger(original, null);
        assertSame("When the source is already an AtomicInteger the same instance must be returned", original, fromAtomic);

        // 4. Null source should yield null (the method is expected to be null‑safe)
        AtomicInteger fromNull = AtomicIntegerConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);

        // 5. Custom conversion via a supplied Converter
        Object customSource = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter contract used by AtomicIntegerConversions is: convert(Object source, Class<T> target)
        Mockito.when(mockConverter.convert(customSource, Integer.class)).thenReturn(42);

        AtomicInteger fromCustom = AtomicIntegerConversions.toAtomicInteger(customSource, mockConverter);
        assertNotNull("Conversion via custom Converter should not be null", fromCustom);
        assertEquals("AtomicInteger value should reflect the Converter's result", 42, fromCustom.get());

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customSource, Integer.class);
    }
}
