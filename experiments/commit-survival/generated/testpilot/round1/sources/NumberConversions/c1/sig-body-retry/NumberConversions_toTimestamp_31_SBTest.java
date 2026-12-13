package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 *
 * The original test failed with a {@code ClassCastException} because the
 * implementation of {@code NumberConversions.toTimestamp} casts the source
 * argument to {@code Number} before delegating to the {@code Converter}.
 * Supplying a plain {@code Object} therefore caused the cast to fail.
 *
 * This fixed test supplies a {@code Long} (which implements {@code Number})
 * as the source value.  The method will create a {@code Timestamp} directly
 * from that value and will not invoke the {@code Converter}.  The test
 * verifies the returned {@code Timestamp} and also confirms that the
 * {@code Converter} is never called.
 */
public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a mock Converter (not expected to be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // The source value must be a Number; we use a Long representing epoch millis.
        long expectedMillis = 1622548800000L;            // 2021‑06‑01T12:00:00Z
        Long source = expectedMillis;                   // source implements Number

        // Act: invoke the method under test
        Timestamp result = NumberConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp should wrap the long value supplied.
        assertNotNull("Timestamp should not be null", result);
        assertEquals("Timestamp should contain the expected epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was never called (the method should use the Number directly).
        Mockito.verifyNoInteractions(mockConverter);
    }
}
