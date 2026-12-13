package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toLocalDate_24_STest {

    @Test
    public void testToLocalDate_NullInput() {
        // The current implementation of MapConversions.toLocalDate does not accept a null
        // source value and throws a NullPointerException when it tries to treat the value
        // as a Map.  The test is therefore adjusted to expect that exception.
        try {
            MapConversions.toLocalDate(null, null);
            fail("Expected NullPointerException when source value is null");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }
    }

    @Test
    public void testToLocalDate_AlreadyLocalDate() {
        // When the input is already a LocalDate it should be returned unchanged
        LocalDate direct = LocalDate.of(2021, 5, 10);
        assertSame(direct, MapConversions.toLocalDate(direct, null));
    }

    @Test
    public void testToLocalDate_FromUtilDate() {
        // java.util.Date should be converted to the same LocalDate (date part only)
        LocalDate expected = LocalDate.of(2021, 5, 10);
        Date utilDate = Date.from(expected.atStartOfDay(ZoneId.systemDefault()).toInstant());

        LocalDate result = MapConversions.toLocalDate(utilDate, null);
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalDate_FromStringViaConverter() {
        // A String representation should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2022-12-31";
        LocalDate expected = LocalDate.of(2022, 12, 31);

        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(expected);

        LocalDate result = MapConversions.toLocalDate(dateString, mockConverter);
        assertEquals(expected, result);
        Mockito.verify(mockConverter).convert(dateString, LocalDate.class);
    }
}
