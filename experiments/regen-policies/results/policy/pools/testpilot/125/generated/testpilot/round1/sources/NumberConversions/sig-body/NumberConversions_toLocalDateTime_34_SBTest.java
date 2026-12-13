package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.*;
import java.util.Date;

public class NumberConversions_toLocalDateTime_34_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a sample Date and a mock Converter that returns a known ZonedDateTime
        Date sampleDate = new Date(0L); // epoch start
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(sampleDate, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDateTime actual = NumberConversions.toLocalDateTime(sampleDate, mockConverter);

        // Assert: the returned LocalDateTime matches the ZonedDateTime's local part
        assertEquals(expectedZdt.toLocalDateTime(), actual);

        // Additional check: null input should yield null (no conversion attempted)
        assertNull(NumberConversions.toLocalDateTime(null, mockConverter));

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sampleDate, ZonedDateTime.class);
    }
}
