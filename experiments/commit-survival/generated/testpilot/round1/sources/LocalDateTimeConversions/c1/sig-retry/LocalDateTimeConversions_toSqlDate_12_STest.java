package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.sql.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toSqlDate_12_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a LocalDateTime instance (time part should be discarded)
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 13, 45, 30);
        Date expected = Date.valueOf(ldt.toLocalDate());

        // Create a mock Converter that returns a non‑null ConverterOptions instance.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(new ConverterOptions());

        // Act – invoke the conversion method
        Date actual = LocalDateTimeConversions.toSqlDate(ldt, converter);

        // Assert – the resulting java.sql.Date must match the expected date (time truncated)
        assertEquals(
                "The sql Date should represent the same calendar day as the LocalDateTime (time ignored).",
                expected,
                actual);
    }
}
