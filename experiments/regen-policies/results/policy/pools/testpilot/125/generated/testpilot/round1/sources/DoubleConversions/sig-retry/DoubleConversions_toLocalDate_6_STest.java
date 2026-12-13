package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DoubleConversions_toLocalDate_6_STest {

    /**
     * Simple stub implementation of {@link Converter} that records how many times
     * {@code convertIfNecessary} is invoked and returns a predefined {@link LocalDate}
     * for the specific string value used in the test.
     */
    private static class StubConverter extends Converter {
        private int invocationCount = 0;
        private final LocalDate dateToReturn;

        StubConverter(LocalDate dateToReturn) {
            this.dateToReturn = dateToReturn;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T convertIfNecessary(Object source, Class<T> targetClass) {
            invocationCount++;
            if ("2021-01-01".equals(source) && targetClass == LocalDate.class) {
                return (T) dateToReturn;
            }
            // For any other input we simply return null – the test never reaches this path.
            return null;
        }

        int getInvocationCount() {
            return invocationCount;
        }
    }

    @Test
    public void testToLocalDate() {
        // Prepare a stub converter that will return the expected LocalDate for the string case.
        LocalDate expectedFromString = LocalDate.of(2021, 1, 1);
        StubConverter stubConverter = new StubConverter(expectedFromString);

        // 1. Numeric Double input – should be interpreted as epoch‑day count.
        Double epochDays = 18517.0; // 1970‑01‑01 + 18517 days = 2020‑09‑01
        LocalDate resultFromDouble = DoubleConversions.toLocalDate(epochDays, stubConverter);
        assertThat("Numeric double should be converted to the correct LocalDate",
                resultFromDouble, is(LocalDate.of(2020, 9, 1)));

        // Verify that the converter was NOT used for the numeric case.
        assertEquals("Converter should not be invoked for numeric input", 0, stubConverter.getInvocationCount());

        // 2. Non‑numeric input – should delegate to the provided Converter.
        Object stringInput = "2021-01-01";
        LocalDate resultFromString = DoubleConversions.toLocalDate(stringInput, stubConverter);
        assertThat("String input should be delegated to the converter",
                resultFromString, is(expectedFromString));

        // Verify that the converter was called exactly once for the string case.
        assertEquals("Converter should be invoked exactly once for the string input", 1, stubConverter.getInvocationCount());
    }
}
