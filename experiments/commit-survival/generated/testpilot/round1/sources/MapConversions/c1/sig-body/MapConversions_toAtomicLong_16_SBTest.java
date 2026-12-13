package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter (no interaction expected for simple values)
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert a Long value
        AtomicLong fromLong = MapConversions.toAtomicLong(123L, mockConverter);
        // Act – convert a numeric String value
        AtomicLong fromString = MapConversions.toAtomicLong("456", mockConverter);
        // Act – convert a primitive long (autoboxed)
        AtomicLong fromPrimitive = MapConversions.toAtomicLong(789, mockConverter);

        // Assert – the resulting AtomicLongs contain the expected values
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals("AtomicLong value should match Long input", 123L, fromLong.get());

        assertNotNull("Result should not be null for String input", fromString);
        assertEquals("AtomicLong value should match numeric String input", 456L, fromString.get());

        assertNotNull("Result should not be null for primitive long input", fromPrimitive);
        assertEquals("AtomicLong value should match primitive long input", 789L, fromPrimitive.get());
    }
}
