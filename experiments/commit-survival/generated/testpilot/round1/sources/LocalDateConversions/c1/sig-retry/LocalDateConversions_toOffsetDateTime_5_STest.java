package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateConversions_toOffsetDateTime_5_STest {

    @Test
    public void testToOffsetDateTime() {
        // -----------------------------------------------------------------
        // 1) Verify conversion of a LocalDate to an OffsetDateTime (UTC midnight)
        // -----------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        // atStartOfDay(ZoneOffset.UTC) returns a ZonedDateTime; convert it to OffsetDateTime
        OffsetDateTime expected = localDate.atStartOfDay(ZoneOffset.UTC).toOffsetDateTime();
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(localDate, null);
        assertEquals("LocalDate should be converted to UTC midnight OffsetDateTime", expected, actual);

        // -----------------------------------------------------------------
        // 2) Verify that an unknown type is delegated to the supplied Converter
        // -----------------------------------------------------------------
        class DummyType { }

        DummyType dummy = new DummyType();
        OffsetDateTime delegatedResult = OffsetDateTime.now();

        // Create a mock Converter that returns the delegatedResult when asked to convert DummyType → OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(delegatedResult);

        OffsetDateTime fromConverter = LocalDateConversions.toOffsetDateTime(dummy, mockConverter);
        assertSame("Conversion should be delegated to the provided Converter", delegatedResult, fromConverter);
        Mockito.verify(mockConverter).convert(dummy, OffsetDateTime.class);
    }
}
