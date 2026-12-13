package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import java.time.LocalDate;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toDate(Object, Converter)}.
 */
public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a dummy LocalDate input and a mock Converter that pretends to convert it to a long value.
        LocalDate dummyInput = LocalDate.of(2021, 6, 1); // 2021‑06‑01
        long expectedMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z in epoch ms

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter contract in Cedar is: <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(Mockito.eq(dummyInput), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test.
        Date result = LocalDateConversions.toDate(dummyInput, mockConverter);

        // Assert: the returned Date must represent the same instant as the long supplied by the mock.
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date epoch milliseconds should match the converted long value",
                     expectedMillis, result.getTime());

        // The method should create a new Date instance (not reuse any existing one).
        Date another = new Date(expectedMillis);
        assertNotSame("A new Date instance should be created", another, result);

        // Verify that the mock Converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, Long.class);
    }
}
