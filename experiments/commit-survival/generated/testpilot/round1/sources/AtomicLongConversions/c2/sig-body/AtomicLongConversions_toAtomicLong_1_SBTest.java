package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a source AtomicLong and a mock Converter (which should not be used)
        AtomicLong source = new AtomicLong(987654321L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, mockConverter);

        // Assert: the result must have the same numeric value but be a different instance
        assertEquals("Converted AtomicLong should have the same value as the source",
                source.get(), result.get());
        assertNotSame("Converted AtomicLong should be a new instance, not the original",
                source, result);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
