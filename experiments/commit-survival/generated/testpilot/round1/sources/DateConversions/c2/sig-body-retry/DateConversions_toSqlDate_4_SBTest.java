package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 */
public class DateConversions_toSqlDate_4_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: a java.util.Date input and the expected epoch milliseconds.
        long expectedMillis = 1625097600000L; // 2021‑07‑01 00:00:00 UTC
        java.util.Date input = new java.util.Date(expectedMillis);

        // A mock Converter is required by the method signature, but it is not used
        // when the input is already a java.util.Date, so we do not need to stub any behavior.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        java.sql.Date result = DateConversions.toSqlDate(input, mockConverter);

        // Assert: the result should be a java.sql.Date representing the expected milliseconds.
        assertNotNull("Resulting java.sql.Date should not be null", result);
        assertEquals("java.sql.Date should contain the expected epoch milliseconds",
                     new java.sql.Date(expectedMillis), result);
    }
}
