package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link AtomicIntegerConversions#toAtomicInteger(Object, Converter)}.
 */
public class AtomicIntegerConversions_toAtomicInteger_1_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a source AtomicInteger and a mock Converter (not used by the method)
        AtomicInteger source = new AtomicInteger(42);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);

        // Assert: result should be a new instance with the same int value
        assertNotNull("Result should not be null", result);
        assertNotSame("Result should be a different instance than the source", source, result);
        assertEquals("Result should have the same int value as the source", source.intValue(), result.intValue());

        // Additionally verify that the converter was never interacted with (method is pure)
        // In newer Mockito versions the method is called verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
