package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.sql.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 45);

        // Use a deep‑stubbed mock so we can stub the nested getOptions().getZoneId() call
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act
        Date result = LocalDateTimeConversions.toSqlDate(ldt, mockConverter);

        // Assert
        Date expected = Date.valueOf(ldt.toLocalDate());
        assertEquals("The SQL Date should match the LocalDate part of the LocalDateTime", expected, result);

        // Verify interactions
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockConverter.getOptions(), Mockito.times(1)).getZoneId();
    }
}
