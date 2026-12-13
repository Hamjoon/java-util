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
        // Arrange: a Double representing epoch **seconds** (including fractional part) and a mock Converter
        Double epochSeconds = 1622548800.123; // corresponds to 2021-06-01T12:00:00.123Z
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test
        Date result = DoubleConversions.toDate(epochSeconds, mockConverter);

        // Assert: the result is a non‑null Date with the expected time value (milliseconds)
        assertNotNull("Resulting Date should not be null", result);
        long expectedMillis = (long) (epochSeconds * 1000L);
        assertEquals("Date time should match the converted milliseconds from the Double",
                     expectedMillis, result.getTime());

        // Verify that the supplied Converter was not used during conversion
        verifyNoInteractions(mockConverter);
    }
}
