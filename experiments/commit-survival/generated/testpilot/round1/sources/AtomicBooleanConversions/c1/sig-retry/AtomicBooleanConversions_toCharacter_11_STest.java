package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AtomicBooleanConversions_toCharacter_11_STest {

    /**
     * Minimal stub implementation of the {@link Converter} interface required for the
     * {@code AtomicBooleanConversions.toCharacter(...)} method.  The only method that
     * {@code toCharacter} invokes is {@code getOptions()}, so we provide a harmless
     * implementation that returns an empty map.
     */
    private static class DummyConverter implements Converter {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }

        // The remaining methods of the Converter interface are not used by the
        // conversion logic under test, so they can be left with default (no‑op)
        // implementations.  If the interface adds new abstract methods in the
        // future, they can be safely stubbed out here.
        @Override public Object convert(Object source, Class<?> target) { return null; }
        @Override public Object convert(Object source, Class<?> target, Map<String, Object> options) { return null; }
        @Override public <T> T convert(Object source, Class<T> target, ConverterOptions options) { return null; }
        @Override public <T> T convert(Object source, Class<T> target) { return null; }
        @Override public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction function) {}
        @Override public void register(Class<?> sourceClass, Class<?> targetClass, ConverterFunction function, ConverterOptions options) {}
        @Override public void unregister(Class<?> sourceClass, Class<?> targetClass) {}
        @Override public boolean canConvert(Class<?> sourceClass, Class<?> targetClass) { return false; }
        @Override public boolean canConvert(Object source, Class<?> targetClass) { return false; }
    }

    @Test
    public void testToCharacter() {
        // Arrange – create true/false atomic booleans and plain Booleans
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Boolean trueObj = Boolean.TRUE;
        Boolean falseObj = Boolean.FALSE;

        // A dummy converter instance to satisfy the method signature
        Converter dummyConverter = new DummyConverter();

        // Act – convert using the method under test
        Character charFromTrueAtomic = AtomicBooleanConversions.toCharacter(trueAtomic, dummyConverter);
        Character charFromFalseAtomic = AtomicBooleanConversions.toCharacter(falseAtomic, dummyConverter);
        Character charFromTrueObj = AtomicBooleanConversions.toCharacter(trueObj, dummyConverter);
        Character charFromFalseObj = AtomicBooleanConversions.toCharacter(falseObj, dummyConverter);

        // Assert – results are non‑null characters, each is either 'T' or 'F',
        // and true/false conversions produce different characters.
        assertNotNull(charFromTrueAtomic);
        assertNotNull(charFromFalseAtomic);
        assertNotNull(charFromTrueObj);
        assertNotNull(charFromFalseObj);

        assertThat(charFromTrueAtomic, anyOf(is('T'), is('F')));
        assertThat(charFromFalseAtomic, anyOf(is('T'), is('F')));
        assertThat(charFromTrueObj, anyOf(is('T'), is('F')));
        assertThat(charFromFalseObj, anyOf(is('T'), is('F')));

        // The character for true must differ from the character for false
        assertNotEquals(charFromTrueAtomic, charFromFalseAtomic);
        assertNotEquals(charFromTrueObj, charFromFalseObj);

        // The conversion of a Boolean should be consistent with the conversion of an AtomicBoolean
        assertEquals(charFromTrueAtomic, charFromTrueObj);
        assertEquals(charFromFalseAtomic, charFromFalseObj);
    }
}
