package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link MapConversions#toAtomicInteger(Object, Converter)}.
 */
public class MapConversions_toAtomicInteger_15_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – a mock Converter that simply wraps any Number (or numeric String) into an AtomicInteger
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(AtomicInteger.class))).thenAnswer(new Answer<AtomicInteger>() {
            @Override
            public AtomicInteger answer(InvocationOnMock invocation) {
                Object arg = invocation.getArgument(0);
                if (arg instanceof Number) {
                    return new AtomicInteger(((Number) arg).intValue());
                }
                if (arg instanceof String) {
                    return new AtomicInteger(Integer.parseInt((String) arg));
                }
                // fallback – let the real method throw a ClassCastException if unsupported
                throw new IllegalArgumentException("Unsupported conversion source: " + arg);
            }
        });

        // Act & Assert – various source types should be correctly converted

        // 1. Direct Integer
        AtomicInteger fromInt = MapConversions.toAtomicInteger(123, mockConverter);
        assertNotNull("Result should not be null for Integer input", fromInt);
        assertEquals(123, fromInt.get());

        // 2. String that can be parsed as an int
        AtomicInteger fromString = MapConversions.toAtomicInteger("456", mockConverter);
        assertNotNull("Result should not be null for String input", fromString);
        assertEquals(456, fromString.get());

        // 3. Long value – should be down‑cast to int
        AtomicInteger fromLong = MapConversions.toAtomicInteger(789L, mockConverter);
        assertNotNull("Result should not be null for Long input", fromLong);
        assertEquals(789, fromLong.get());

        // Verify that the mock converter was invoked the expected number of times
        verify(mockConverter, times(3)).convert(any(), eq(AtomicInteger.class));
    }
}
