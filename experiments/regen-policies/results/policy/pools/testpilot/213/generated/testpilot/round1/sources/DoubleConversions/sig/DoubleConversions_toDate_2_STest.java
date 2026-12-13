package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toDate(Object, Converter)}.
 */
public class DoubleConversions_toDate_2_STest {

    @Test
    public void testToDate() {
        // Arrange: a Double representing the epoch milliseconds for 2021‑01‑01T00:00:00Z
        Double epochMillis = 1609459200000.0;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Double to a Date
        Date result = DoubleConversions.toDate(epochMillis, mockConverter);

        // Assert: the conversion yields the expected Date and the Converter is not used
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date time should match the supplied epoch milliseconds",
                     1609459200000L, result.getTime());

        // Verify that the supplied Converter was never invoked for a direct Double conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
