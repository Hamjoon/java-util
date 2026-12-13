package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;
import java.time.LocalDate;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: create a mock Converter that will return a known epoch millisecond value
        com.cedarsoftware.util.convert.Converter mockConverter = Mockito.mock(com.cedarsoftware.util.convert.Converter.class);
        final long expectedMillis = 1_617_123_456_789L; // an arbitrary timestamp
        // Stub the converter to return the expectedMillis when asked to convert any object to Long
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act: invoke the method under test
        Object dummyInput = LocalDate.of(2021, 3, 15); // the actual value is irrelevant because we mock the conversion
        Date result = LocalDateConversions.toDate(dummyInput, mockConverter);

        // Assert: the returned Date should contain the expected epoch milliseconds
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should be constructed from the mocked long value", expectedMillis, result.getTime());

        // Verify that the converter was called exactly once with the correct target type
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(dummyInput), eq(Long.class));
    }
}
