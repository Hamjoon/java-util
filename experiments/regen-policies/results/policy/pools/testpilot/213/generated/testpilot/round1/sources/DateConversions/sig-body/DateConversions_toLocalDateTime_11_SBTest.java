package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class DateConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that pretends to convert anything to a known ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                12, 30, 45, 123_000_000, // hour, minute, second, nano
                ZoneId.of("America/New_York")
        );
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act – invoke the method under test
        Object dummyInput = new Object(); // the actual value is irrelevant because the mock ignores it
        LocalDateTime result = DateConversions.toLocalDateTime(dummyInput, converter);

        // Assert – the result should be the LocalDateTime part of the ZonedDateTime we supplied
        assertEquals(expectedZdt.toLocalDateTime(), result);

        // Verify – ensure the converter was asked to convert the original object to ZonedDateTime
        Mockito.verify(converter).convert(dummyInput, ZonedDateTime.class);
    }
}
