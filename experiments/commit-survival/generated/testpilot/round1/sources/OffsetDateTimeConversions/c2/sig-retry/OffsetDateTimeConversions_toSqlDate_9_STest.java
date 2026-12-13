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
        // Arrange – a mock Converter (not used for the direct OffsetDateTime case)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a known OffsetDateTime to java.sql.Date
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 15, 13, 45, 30, 0, ZoneOffset.UTC);
        Date sqlDate = OffsetDateTimeConversions.toSqlDate(odt, mockConverter);

        // Assert – the resulting java.sql.Date represents the same calendar day (time is truncated)
        assertNotNull("Conversion should not return null for a valid OffsetDateTime", sqlDate);
        assertEquals("2023-05-15", sqlDate.toString());
    }

    @Test
    public void testToSqlDate_NullInputThrowsNPE() {
        // Arrange – a mock Converter (not used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – a null source should throw NullPointerException
        try {
            OffsetDateTimeConversions.toSqlDate(null, mockConverter);
            fail("Expected NullPointerException when converting null OffsetDateTime");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
