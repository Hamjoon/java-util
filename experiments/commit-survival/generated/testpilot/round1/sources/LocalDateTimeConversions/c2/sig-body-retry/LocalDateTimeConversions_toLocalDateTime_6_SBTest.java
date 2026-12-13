package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that returns a known LocalDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("UTC")  // zone
        );
        LocalDateTime expectedLocal = expectedZoned.toLocalDateTime();

        // The method under test asks the converter to produce a LocalDateTime,
        // so we stub that exact call.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expectedLocal);

        // Act – invoke the method under test with an arbitrary source object
        Object arbitrarySource = "2023-05-10T15:30:45Z"; // value is irrelevant because of the mock
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(arbitrarySource, mockConverter);

        // Assert – the result must be the LocalDateTime we supplied via the mock
        assertEquals("The LocalDateTime should match the value returned by the mock converter",
                     expectedLocal, result);

        // Verify – ensure the mock Converter was asked to convert to LocalDateTime exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(LocalDateTime.class));
    }
}
