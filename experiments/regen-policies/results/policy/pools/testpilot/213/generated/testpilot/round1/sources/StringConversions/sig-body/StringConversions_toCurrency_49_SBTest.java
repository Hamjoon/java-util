package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Currency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toCurrency_49_SBTest {

    @Test
    public void testToCurrency() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Valid currency code with surrounding whitespace
        Object validInput = "  USD  ";
        Currency expected = Currency.getInstance("USD");
        Currency actual = StringConversions.toCurrency(validInput, mockConverter);
        assertEquals("Currency should be correctly parsed after trimming", expected, actual);

        // 2. Invalid currency code should throw IllegalArgumentException
        Object invalidCode = "XYZ";
        try {
            StringConversions.toCurrency(invalidCode, mockConverter);
            fail("Expected IllegalArgumentException for unknown currency code");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 3. Non‑String input should cause ClassCastException
        Object nonString = 12345;
        try {
            StringConversions.toCurrency(nonString, mockConverter);
            fail("Expected ClassCastException when input is not a String");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
