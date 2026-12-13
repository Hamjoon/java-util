package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.sql.Date;
import java.util.Date;               // java.util.Date
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 13, 45, 30, 0, ZoneId.of("UTC"));
        Converter converter = mock(Converter.class);

        // Act – convert the ZonedDateTime
        Date sqlFromZdt = ZonedDateTimeConversions.toSqlDate(zdt, converter);

        // Assert – the result should be the SQL Date representing the same calendar day
        Date expected = Date.valueOf(zdt.toLocalDate());
        assertEquals("SQL Date from ZonedDateTime should match the expected date", expected, sqlFromZdt);
        // The converter should not be consulted for a ZonedDateTime input
        verifyZeroInteractions(converter);

        // Act – convert a java.util.Date that represents the same instant
        Date utilDate = new Date(zdt.toInstant().toEpochMilli()); // java.util.Date
        Date sqlFromUtilDate = ZonedDateTimeConversions.toSqlDate(utilDate, converter);

        // Assert – the conversion should yield the same SQL Date as above
        assertEquals("SQL Date from java.util.Date should match the expected date", expected, sqlFromUtilDate);
    }
}
