package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicIntegerConversions_toAtomicInteger_1_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: a source AtomicInteger and a mock Converter (which should not be used)
        AtomicInteger source = new AtomicInteger(123);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the source AtomicInteger
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);

        // Assert: a new instance is returned with the same int value
        assertNotSame("The returned AtomicInteger should be a new instance", source, result);
        assertEquals("The int value should be copied correctly", source.get(), result.get());

        // Verify that the Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check: passing an incompatible type should throw ClassCastException
        try {
            AtomicIntegerConversions.toAtomicInteger("not an AtomicInteger", mockConverter);
            fail("Expected ClassCastException when source is not an AtomicInteger");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
