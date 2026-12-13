package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

/**
 * Tests for {@link NumberConversions#toTimestamp(Object, Converter)}.
 */
public class NumberConversions_toTimestamp_31_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: create a mock Converter that will return a known long value
        Converter mockConverter = Mockito.mock(Converter.class);
        Object source = new Object();                     // the value to be converted
        long expectedMillis = 1622548800000L;            // 2021‑06‑01T12:00:00Z

        // Stub the converter so that when it is asked to convert the source object to Long,
        // it returns the expected epoch milliseconds.
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test
        Timestamp result = NumberConversions.toTimestamp(source, mockConverter);

        // Assert: the returned Timestamp should wrap the long value supplied by the mock
        assertNotNull("Timestamp should not be null", result);
        assertEquals("Timestamp should contain the expected epoch milliseconds",
                     expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(source, Long.class);
    }
}
