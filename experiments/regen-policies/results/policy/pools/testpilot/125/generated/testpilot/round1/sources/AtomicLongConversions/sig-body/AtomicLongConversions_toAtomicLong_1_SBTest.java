package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

public class AtomicLongConversions_toAtomicLong_1_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a source AtomicLong and a mocked Converter (which should not be used)
        AtomicLong source = new AtomicLong(42L);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the source AtomicLong
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, mockConverter);

        // Assert: a new instance is returned with the same value
        assertNotSame("Result should be a new AtomicLong instance", source, result);
        assertEquals("Result should contain the same long value as the source", source.get(), result.get());

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional negative test: passing an incompatible type should throw ClassCastException
        try {
            AtomicLongConversions.toAtomicLong("not an AtomicLong", mockConverter);
            fail("Expected ClassCastException when converting from an incompatible type");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
