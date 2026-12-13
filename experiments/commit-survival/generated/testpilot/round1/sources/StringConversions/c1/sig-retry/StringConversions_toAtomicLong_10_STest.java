package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // 1. null input should return a non‑null AtomicLong with value 0 (as per current implementation)
        AtomicLong fromNull = StringConversions.toAtomicLong(null, null);
        assertNotNull("Conversion of null should return a non‑null AtomicLong", fromNull);
        assertEquals("AtomicLong value for null input should be 0", 0L, fromNull.get());

        // 2. Input already an AtomicLong should be returned unchanged
        AtomicLong original = new AtomicLong(42L);
        assertSame("AtomicLong instance should be returned as‑is", original,
                StringConversions.toAtomicLong(original, null));

        // 3. Numeric types should be converted to a new AtomicLong with the same value
        Integer intVal = 7;
        AtomicLong fromInt = StringConversions.toAtomicLong(intVal, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicLong value from Integer is incorrect", 7L, fromInt.get());

        Long longVal = 123L;
        AtomicLong fromLong = StringConversions.toAtomicLong(longVal, null);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("AtomicLong value from Long is incorrect", 123L, fromLong.get());

        // 4. CharSequence (String) containing a valid number should be parsed
        String numericString = "456";
        AtomicLong fromString = StringConversions.toAtomicLong(numericString, null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value from numeric String is incorrect", 456L, fromString.get());

        // 5. CharSequence with non‑numeric content should throw NumberFormatException
        try {
            StringConversions.toAtomicLong("abc", null);
            fail("Expected NumberFormatException for non‑numeric String");
        } catch (NumberFormatException ignored) {
            // expected path
        }

        // 6. Unhandled type should delegate to the provided Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expectedFromConverter = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(customObject, AtomicLong.class))
               .thenReturn(expectedFromConverter);

        AtomicLong fromConverter = StringConversions.toAtomicLong(customObject, mockConverter);
        assertSame("Result should be the AtomicLong returned by the Converter",
                expectedFromConverter, fromConverter);
        Mockito.verify(mockConverter).convert(customObject, AtomicLong.class);
    }
}
