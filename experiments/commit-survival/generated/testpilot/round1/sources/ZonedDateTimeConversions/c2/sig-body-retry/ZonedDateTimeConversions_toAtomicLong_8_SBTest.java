package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ZonedDateTimeConversions.toAtomicLong(Object, Converter)} method.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter (not used for ZonedDateTime conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Use a known epoch second value for the ZonedDateTime
        final long expectedEpochSecond = 9_876_543_210L;
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochSecond(expectedEpochSecond), ZoneOffset.UTC);

        // Act – invoke the method under test
        AtomicLong atomicResult = ZonedDateTimeConversions.toAtomicLong(zdt, mockConverter);

        // Assert – the AtomicLong should contain the epoch second value of the ZonedDateTime
        assertNotNull("Resulting AtomicLong must not be null", atomicResult);
        assertEquals("AtomicLong should contain the converted epoch second value",
                     expectedEpochSecond, atomicResult.get());

        // No interaction with the mock Converter is expected for ZonedDateTime inputs
        Mockito.verifyNoInteractions(mockConverter);
    }
}
