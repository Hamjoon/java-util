package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toAtomicLong_16_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct conversion from a numeric String
        AtomicLong fromString = MapConversions.toAtomicLong("12345", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicLong value should match parsed long", 12345L, fromString.get());

        // 2. Direct conversion from a Number (Integer)
        AtomicLong fromInteger = MapConversions.toAtomicLong(Integer.valueOf(7), null);
        assertNotNull("Conversion from Integer should not be null", fromInteger);
        assertEquals("AtomicLong value should match integer value", 7L, fromInteger.get());

        // 3. Null input should return null
        AtomicLong fromNull = MapConversions.toAtomicLong(null, null);
        assertNull("Conversion from null should return null", fromNull);

        // 4. Fallback to a custom Converter for an unsupported type
        Object unsupported = new Object();
        Converter mockConverter = mock(Converter.class);
        AtomicLong expected = new AtomicLong(99L);
        // Configure the mock to return the expected AtomicLong when asked to convert
        when(mockConverter.convert(unsupported, AtomicLong.class)).thenReturn(expected);

        AtomicLong fromUnsupported = MapConversions.toAtomicLong(unsupported, mockConverter);
        assertSame("Conversion should delegate to the provided Converter", expected, fromUnsupported);
        // Verify that the mock was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(unsupported, AtomicLong.class);
    }
}
