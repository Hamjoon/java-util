package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class DoubleConversions_toLocalDate_6_STest {

    @Test
    public void testToLocalDate() {
        // Mock a Converter that can handle non‑numeric input
        Converter mockConverter = mock(Converter.class);
        LocalDate expectedFromString = LocalDate.of(2021, 1, 1);
        when(mockConverter.convertIfNecessary(eq("2021-01-01"), eq(LocalDate.class)))
                .thenReturn(expectedFromString);

        // 1. Numeric Double input – should be interpreted as epoch‑day count
        Double epochDays = 18517.0; // 1970‑01‑01 + 18517 days = 2020‑09‑01
        LocalDate resultFromDouble = DoubleConversions.toLocalDate(epochDays, mockConverter);
        assertThat(resultFromDouble, is(LocalDate.of(2020, 9, 1)));

        // Verify that the converter was NOT used for the numeric case
        verify(mockConverter, never()).convertIfNecessary(any(), any());

        // 2. Non‑numeric input – should delegate to the provided Converter
        Object stringInput = "2021-01-01";
        LocalDate resultFromString = DoubleConversions.toLocalDate(stringInput, mockConverter);
        assertThat(resultFromString, is(expectedFromString));

        // Verify that the converter was called exactly once for the string case
        verify(mockConverter, times(1))
                .convertIfNecessary(eq("2021-01-01"), eq(LocalDate.class));
    }
}
