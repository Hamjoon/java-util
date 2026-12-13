package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class DoubleConversions_toDate_2_STest {

    @Test
    public void testToDate() {
        // Arrange: a Double representing epoch milliseconds and a mock Converter
        Double epochMillis = 1622548800123.0; // 2021-06-01T12:00:00.123Z
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        Date result = DoubleConversions.toDate(epochMillis, mockConverter);

        // Assert: the result is a non‑null Date with the expected time value
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date time should match the long value of the Double",
                     epochMillis.longValue(), result.getTime());

        // Verify that the supplied Converter was not used during conversion
        verifyNoInteractions(mockConverter);
    }
}
