package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a mock Converter (not used for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should return null
        assertNull("Null input must yield null", DoubleConversions.toLocalDateTime(null, mockConverter));

        // Act & Assert – conversion from ZonedDateTime should drop the zone and keep the local fields
        ZonedDateTime zoned = ZonedDateTime.of(
                2021, 5, 15,               // year, month, day
                10, 20, 30, 0,             // hour, minute, second, nano
                ZoneId.of("America/New_York") // any zone
        );
        LocalDateTime expected = LocalDateTime.of(2021, 5, 15, 10, 20, 30);
        LocalDateTime actual = DoubleConversions.toLocalDateTime(zoned, mockConverter);

        assertEquals("The LocalDateTime extracted from ZonedDateTime is incorrect", expected, actual);
    }
}
