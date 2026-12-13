package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toLocalDate(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a ZonedDateTime that we know the LocalDate of
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 17,          // year, month, day
                12, 30, 45, 0,        // hour, minute, second, nano
                ZoneId.of("UTC"));    // zone

        // The converter is not used for this path, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        LocalDate result = BigDecimalConversions.toLocalDate(zonedDateTime, mockConverter);

        // Assert: the result should be the date part of the ZonedDateTime
        assertEquals(LocalDate.of(2023, 5, 17), result);
    }
}
