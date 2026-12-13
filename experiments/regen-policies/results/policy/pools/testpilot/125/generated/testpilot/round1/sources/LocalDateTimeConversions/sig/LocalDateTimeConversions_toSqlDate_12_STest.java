package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toSqlDate_12_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Convert a LocalDateTime – the time part must be discarded.
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 13, 45, 30);
        Date sqlDateFromLdt = LocalDateTimeConversions.toSqlDate(ldt, mockConverter);
        assertNotNull("Resulting java.sql.Date should not be null", sqlDateFromLdt);
        assertEquals("2023-05-15", sqlDateFromLdt.toString());

        // 2) Pass an existing java.sql.Date – the same instance should be returned.
        Date originalSqlDate = Date.valueOf("2022-12-31");
        Date sqlDateFromDate = LocalDateTimeConversions.toSqlDate(originalSqlDate, mockConverter);
        assertSame("When a java.sql.Date is supplied, the same instance must be returned",
                originalSqlDate, sqlDateFromDate);
    }
}
