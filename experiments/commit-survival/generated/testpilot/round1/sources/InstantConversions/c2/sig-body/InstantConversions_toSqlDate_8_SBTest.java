package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class InstantConversions_toSqlDate_8_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a mock Converter that will return a known epoch millisecond value
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1_617_283_945_123L; // arbitrary epoch millis
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act: invoke the method under test
        Object input = "any input object";
        Date sqlDate = InstantConversions.toSqlDate(input, mockConverter);

        // Assert: the returned java.sql.Date should contain the expected milliseconds
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("java.sql.Date should wrap the expected epoch milliseconds",
                     expectedMillis, sqlDate.getTime());

        // Verify that the converter was called exactly once with the original object and Long.class
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(input), eq(Long.class));
    }
}
