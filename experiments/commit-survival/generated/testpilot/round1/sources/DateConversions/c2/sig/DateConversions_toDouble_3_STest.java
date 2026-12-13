package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toDouble(Object, Converter)}.
 */
public class DateConversions_toDouble_3_STest {

    @Test
    public void testToDouble() {
        // Arrange: a known Date instance and a mock Converter.
        Date date = new Date(123_456_789L); // epoch milliseconds = 123456789
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Date to a double.
        double result = DateConversions.toDouble(date, mockConverter);

        // Assert: the result should be the Date's epoch milliseconds as a double.
        assertEquals(123_456_789.0, result, 0.0);

        // Verify that the Converter was not consulted for a Date conversion.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
