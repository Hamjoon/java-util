package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class ZonedDateTimeConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a ZonedDateTime with a known instant in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 2, 15, 30, 45, 0, ZoneId.of("UTC"));
        // Expected java.sql.Date should represent the date part only (2020‑01‑02)
        Date expected = Date.valueOf("2020-01-02");

        // Act: invoke the conversion method
        Converter mockConverter = Mockito.mock(Converter.class);
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);

        // Assert: the resulting java.sql.Date matches the expected date
        assertEquals("The converted java.sql.Date should match the date component of the ZonedDateTime",
                     expected, actual);
    }
}
