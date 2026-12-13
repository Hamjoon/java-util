package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Converter_convertToAtomicBoolean_40_SDTest {

    @Test
    public void testConvertToAtomicBoolean() {
        // null input should return null
        assertNull(Converter.convertToAtomicBoolean(null));

        // Boolean inputs
        AtomicBoolean abTrue = Converter.convertToAtomicBoolean(Boolean.TRUE);
        assertNotNull(abTrue);
        assertThat(abTrue.get(), is(true));

        AtomicBoolean abFalse = Converter.convertToAtomicBoolean(Boolean.FALSE);
        assertNotNull(abFalse);
        assertThat(abFalse.get(), is(false));

        // String inputs (case‑insensitive)
        AtomicBoolean abStrTrue = Converter.convertToAtomicBoolean("true");
        assertNotNull(abStrTrue);
        assertThat(abStrTrue.get(), is(true));

        AtomicBoolean abStrFalse = Converter.convertToAtomicBoolean("FALSE");
        assertNotNull(abStrFalse);
        assertThat(abStrFalse.get(), is(false));

        // Numeric inputs – zero is false, any non‑zero is true
        AtomicBoolean abIntZero = Converter.convertToAtomicBoolean(0);
        assertNotNull(abIntZero);
        assertThat(abIntZero.get(), is(false));

        AtomicBoolean abIntOne = Converter.convertToAtomicBoolean(1);
        assertNotNull(abIntOne);
        assertThat(abIntOne.get(), is(true));

        AtomicBoolean abLongZero = Converter.convertToAtomicBoolean(0L);
        assertNotNull(abLongZero);
        assertThat(abLongZero.get(), is(false));

        AtomicBoolean abDoubleNonZero = Converter.convertToAtomicBoolean(2.5);
        assertNotNull(abDoubleNonZero);
        assertThat(abDoubleNonZero.get(), is(true));

        // AtomicBoolean input – should preserve the original value
        AtomicBoolean original = new AtomicBoolean(true);
        AtomicBoolean abFromAtomic = Converter.convertToAtomicBoolean(original);
        assertNotNull(abFromAtomic);
        assertThat(abFromAtomic.get(), is(true));

        // Verify that a new instance is returned (not the same reference)
        assertNotSame(original, abFromAtomic);
    }
}
