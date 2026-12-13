package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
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
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);

        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act
        Date result = LocalDateTimeConversions.toSqlDate(ldt, mockConverter);

        // Assert
        Date expected = Date.valueOf(ldt.toLocalDate());
        assertEquals("The SQL Date should match the LocalDate part of the LocalDateTime", expected, result);

        // Verify interactions
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getZoneId();
    }
}
