package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toSqlDate_9_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a mock Converter (not used for the supported types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert an OffsetDateTime – the time‑zone offset must be ignored,
        //    only the date part should survive.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 15, 10, 20, 30, 0, ZoneOffset.ofHours(2));
        Date expectedSqlDate = Date.valueOf("2023-05-15");
        Date actualSqlDate = OffsetDateTimeConversions.toSqlDate(offsetDateTime, mockConverter);

        // Compare only the date component (the conversion may retain a time‑of‑day part)
        assertEquals("OffsetDateTime should be converted to the correct java.sql.Date (date part)",
                expectedSqlDate.toLocalDate(), actualSqlDate.toLocalDate());

        // 2️⃣ Pass a java.sql.Date directly – the method should return the same instance.
        Date originalSqlDate = Date.valueOf("2021-12-31");
        Date returnedSqlDate = OffsetDateTimeConversions.toSqlDate(originalSqlDate, mockConverter);
        assertSame("When a java.sql.Date is supplied it should be returned unchanged",
                originalSqlDate, returnedSqlDate);

        // 3️⃣ Null handling – a null source must yield null.
        assertNull("Null input should produce null output",
                OffsetDateTimeConversions.toSqlDate(null, mockConverter));
    }
}
