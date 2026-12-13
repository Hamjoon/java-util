package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toDate(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toDate_12_STest {

    @Test
    public void testToDate() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 2, 3, 4, 5, 0, ZoneId.of("UTC"));
        Date expected = Date.from(zdt.toInstant());

        // The Converter argument is not used by the current implementation,
        // but we provide a mock to satisfy the method contract.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Date actual = ZonedDateTimeConversions.toDate(zdt, mockConverter);

        // Assert: the returned Date matches the expected instant
        assertNotNull("Resulting Date should not be null", actual);
        assertEquals("Converted Date should represent the same instant as the ZonedDateTime",
                     expected.getTime(), actual.getTime());
    }
}
