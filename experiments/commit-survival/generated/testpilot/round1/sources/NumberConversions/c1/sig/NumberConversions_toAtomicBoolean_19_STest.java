package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class NumberConversions_toAtomicBoolean_19_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean conversion – converter should not be invoked
        Converter unusedConverter = Mockito.mock(Converter.class);
        AtomicBoolean abTrue = NumberConversions.toAtomicBoolean(Boolean.TRUE, unusedConverter);
        AtomicBoolean abFalse = NumberConversions.toAtomicBoolean(Boolean.FALSE, unusedConverter);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());
        assertNotNull(abFalse);
        assertFalse(abFalse.get());
        // verify that the mock converter was never called
        Mockito.verifyZeroInteractions(unusedConverter);

        // 2. String conversion – standard true/false strings
        AtomicBoolean abFromStringTrue = NumberConversions.toAtomicBoolean("true", null);
        AtomicBoolean abFromStringFalse = NumberConversions.toAtomicBoolean("false", null);
        assertThat(abFromStringTrue.get(), is(true));
        assertThat(abFromStringFalse.get(), is(false));

        // 3. Numeric conversion – zero is false, non‑zero is true
        AtomicBoolean abFromZero = NumberConversions.toAtomicBoolean(0, null);
        AtomicBoolean abFromOne = NumberConversions.toAtomicBoolean(1, null);
        AtomicBoolean abFromMinus = NumberConversions.toAtomicBoolean(-42, null);
        assertThat(abFromZero.get(), is(false));
        assertThat(abFromOne.get(), is(true));
        assertThat(abFromMinus.get(), is(true));

        // 4. Null input – should return null (no AtomicBoolean instance)
        assertNull(NumberConversions.toAtomicBoolean(null, null));

        // 5. Custom conversion via Converter – when the object type is not directly handled,
        // the supplied Converter should be used to obtain a Boolean which is then wrapped.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate a conversion of the string "yes" to Boolean.TRUE
        Mockito.when(mockConverter.convert(Boolean.class, "yes")).thenReturn(Boolean.TRUE);
        // Simulate a conversion of the string "no" to Boolean.FALSE
        Mockito.when(mockConverter.convert(Boolean.class, "no")).thenReturn(Boolean.FALSE);

        AtomicBoolean abFromYes = NumberConversions.toAtomicBoolean("yes", mockConverter);
        AtomicBoolean abFromNo = NumberConversions.toAtomicBoolean("no", mockConverter);

        assertNotNull(abFromYes);
        assertTrue(abFromYes.get());
        assertNotNull(abFromNo);
        assertFalse(abFromNo.get());

        // Verify that the converter was called exactly once for each custom value
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.class, "yes");
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.class, "no");
    }
}
