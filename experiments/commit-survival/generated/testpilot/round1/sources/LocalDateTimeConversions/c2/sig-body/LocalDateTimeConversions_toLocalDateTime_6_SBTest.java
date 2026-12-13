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
        // Arrange – create a mock Converter that always returns a known ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("UTC")  // zone
        );
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZoned);

        // Act – invoke the method under test with an arbitrary source object
        Object arbitrarySource = "2023-05-10T15:30:45Z"; // the actual value is irrelevant because of the mock
        LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(arbitrarySource, mockConverter);

        // Assert – the result must be the LocalDateTime part of the ZonedDateTime we supplied
        assertEquals("The LocalDateTime should match the ZonedDateTime's local part",
                     expectedZoned.toLocalDateTime(), result);

        // Verify – ensure the mock Converter was asked to convert to ZonedDateTime exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(ZonedDateTime.class));
    }
}
