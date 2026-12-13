package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicLong(Object, Converter)}.
 */
public class NumberConversions_toAtomicLong_17_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct numeric conversions
        AtomicLong fromLong = NumberConversions.toAtomicLong(123L, null);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals(123L, fromLong.get());

        AtomicLong fromInt = NumberConversions.toAtomicLong(45, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals(45L, fromInt.get());

        // 2. String conversion
        AtomicLong fromString = NumberConversions.toAtomicLong("6789", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals(6789L, fromString.get());

        // 3. Null handling – should return null
        AtomicLong fromNull = NumberConversions.toAtomicLong(null, null);
        assertNull("Conversion from null should return null", fromNull);

        // 4. Using a custom Converter (mocked) for an unsupported type
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(999L);
        Mockito.when(mockConverter.convert("custom", AtomicLong.class)).thenReturn(expected);

        AtomicLong fromCustom = NumberConversions.toAtomicLong("custom", mockConverter);
        assertNotNull("Conversion via custom Converter should not be null", fromCustom);
        assertEquals(999L, fromCustom.get());

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("custom", AtomicLong.class);
    }
}
