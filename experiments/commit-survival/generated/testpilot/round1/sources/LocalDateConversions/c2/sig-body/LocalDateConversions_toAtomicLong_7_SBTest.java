package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that knows how to turn a String into a Long
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringInput = "456";
        Mockito.when(mockConverter.convert(Mockito.eq(stringInput), Mockito.eq(Long.class)))
               .thenReturn(456L);

        // Act – convert the String using the mocked Converter
        AtomicLong fromString = LocalDateConversions.toAtomicLong(stringInput, mockConverter);

        // Assert – the result should contain the long value supplied by the mock
        assertNotNull("Resulting AtomicLong must not be null", fromString);
        assertEquals("AtomicLong value should match the mocked conversion", 456L, fromString.get());

        // Act – convert a Long directly (the Converter should not be consulted)
        AtomicLong fromLong = LocalDateConversions.toAtomicLong(789L, mockConverter);

        // Assert – the AtomicLong should contain the same value as the input Long
        assertNotNull("Resulting AtomicLong must not be null", fromLong);
        assertEquals("AtomicLong value should equal the original Long", 789L, fromLong.get());

        // Verify – the mock Converter was invoked exactly once for the String case
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(stringInput), Mockito.eq(Long.class));
        // No interaction should have occurred for the direct Long conversion
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
