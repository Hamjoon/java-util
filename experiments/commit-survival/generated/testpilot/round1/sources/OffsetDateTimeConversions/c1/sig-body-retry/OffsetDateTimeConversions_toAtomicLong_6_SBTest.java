package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a simple Long value that the conversion routine should pass through unchanged.
        Long source = Long.valueOf(123456789L);
        // The Converter argument is not used by the current implementation, but we provide a mock
        // to satisfy the method signature and to guard against future changes that might invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, mockConverter);

        // Assert: the returned AtomicLong contains the same numeric value as the source.
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the same long value as the source",
                source.longValue(), result.get());

        // Verify that the mock Converter was never interacted with (current implementation does not use it).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
