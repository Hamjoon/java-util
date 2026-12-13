package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.*;

public class NumberConversions_toLocalDateTime_34_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a sample epoch millisecond value and a mock Converter that returns a known ZonedDateTime
        Long sampleEpoch = 0L; // epoch start (same as new Date(0L).getTime())
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(sampleEpoch, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDateTime actual = NumberConversions.toLocalDateTime(sampleEpoch, mockConverter);

        // Assert: the returned LocalDateTime matches the ZonedDateTime's local part
        assertEquals(expectedZdt.toLocalDateTime(), actual);

        // Additional check: null input should yield null (no conversion attempted)
        assertNull(NumberConversions.toLocalDateTime(null, mockConverter));

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sampleEpoch, ZonedDateTime.class);
    }
}
