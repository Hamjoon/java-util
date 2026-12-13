package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class BigDecimalConversions_toLocalDate_5_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: create a known LocalDate and a ZonedDateTime that represents the same instant
        LocalDate expected = LocalDate.of(2021, 5, 17);
        ZonedDateTime zoned = expected.atStartOfDay(ZoneId.of("UTC"));

        // Act: invoke the method under test with the ZonedDateTime as the source object
        LocalDate actual = BigDecimalConversions.toLocalDate(zoned, null);

        // Assert: the returned LocalDate should match the original date
        assertEquals("The converted LocalDate should be equal to the expected date", expected, actual);
    }
}
