package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create an AtomicLong with a known value and a mock Converter.
        AtomicLong original = new AtomicLong(12345L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method.
        AtomicLong result = AtomicLongConversions.toAtomicLong(original, mockConverter);

        // Assert: a new instance is returned (not the same reference) but with the same value.
        assertNotSame("Result should be a new AtomicLong instance", original, result);
        assertEquals("Result should contain the same long value as the original",
                original.get(), result.get());

        // Verify that the Converter was not used during the conversion.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
