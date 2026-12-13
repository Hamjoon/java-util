package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a sample input and the expected epoch milliseconds.
        Object input = "2021-07-01";
        long expectedMillis = 1625097600000L; // 2021‑07‑01 00:00:00 UTC

        // Create a mock Converter that returns the expected long value when asked to convert.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test.
        java.sql.Date result = DateConversions.toSqlDate(input, mockConverter);

        // Assert: the result should be a java.sql.Date representing the expected milliseconds.
        assertNotNull("Resulting java.sql.Date should not be null", result);
        assertEquals("java.sql.Date should contain the expected epoch milliseconds",
                     new java.sql.Date(expectedMillis), result);

        // Verify that the converter was used as expected.
        Mockito.verify(mockConverter).convert(Mockito.eq(input), Mockito.eq(Long.class));
    }
}
