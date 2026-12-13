package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a ZonedDateTime instance and a mock Converter (not used by the method)
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 20, 15, 30, 45, 0, ZoneId.of("UTC"));
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the ZonedDateTime to a LocalDateTime
        LocalDateTime resultFromZdt = StringConversions.toLocalDateTime(zdt, mockConverter);

        // Assert – the result should be the same local date‑time part of the original ZonedDateTime
        LocalDateTime expected = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        assertThat(resultFromZdt, is(expected));

        // Act – convert a null source
        LocalDateTime resultFromNull = StringConversions.toLocalDateTime(null, mockConverter);

        // Assert – null input must yield null output
        assertNull(resultFromNull);
    }
}
