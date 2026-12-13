package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 */
public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that knows how to turn a String into a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", Long.class)).thenReturn(123L);

        // Act: invoke the method under test
        AtomicLong atomicLong = InstantConversions.toAtomicLong("123", converter);

        // Assert: the returned AtomicLong contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", atomicLong);
        assertEquals("AtomicLong should contain the converted long value", 123L, atomicLong.get());

        // Verify that the converter was actually used
        Mockito.verify(converter).convert("123", Long.class);
    }
}
