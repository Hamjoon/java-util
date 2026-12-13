package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.function.Function;

public class CaseInsensitiveMap_replaceRegistry_1_SBTest {

    @Test
    public void testReplaceRegistry() throws Exception {
        // --------------------------------------------------------------------
        // 1. Preserve original registry so we can restore it after the test.
        // --------------------------------------------------------------------
        Field registryField = CaseInsensitiveMap.class.getDeclaredField("mapRegistry");
        registryField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> originalRegistry =
                (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        // --------------------------------------------------------------------
        // 2. Valid replacement – two distinct entries.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> validList = new ArrayList<>();
        validList.add(new SimpleEntry<>(String.class, i -> new HashMap<>()));
        validList.add(new SimpleEntry<>(Integer.class, i -> new TreeMap<>()));

        CaseInsensitiveMap.replaceRegistry(validList);

        @SuppressWarnings("unchecked")
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> afterValid =
                (List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>>) registryField.get(null);

        assertThat(afterValid, is(not(sameInstance(validList)))); // unmodifiable copy
        assertThat(afterValid.size(), is(2));
        assertThat(afterValid.get(0).getKey(), is(String.class));
        assertThat(afterValid.get(1).getKey(), is(Integer.class));

        // --------------------------------------------------------------------
        // 3. Null list argument.
        // --------------------------------------------------------------------
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException for null list");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("New registry list cannot be null"));
        }

        // --------------------------------------------------------------------
        // 4. Null entry inside list.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullEntryList = new ArrayList<>();
        nullEntryList.add(null);
        try {
            CaseInsensitiveMap.replaceRegistry(nullEntryList);
            fail("Expected NullPointerException for null entry");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Registry entries cannot be null"));
        }

        // --------------------------------------------------------------------
        // 5. Null key in entry.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullKeyList = new ArrayList<>();
        nullKeyList.add(new SimpleEntry<>(null, i -> new HashMap<>()));
        try {
            CaseInsensitiveMap.replaceRegistry(nullKeyList);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Registry entry key (Class) cannot be null"));
        }

        // --------------------------------------------------------------------
        // 6. Null value (function) in entry.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullValueList = new ArrayList<>();
        nullValueList.add(new SimpleEntry<>(Long.class, null));
        try {
            CaseInsensitiveMap.replaceRegistry(nullValueList);
            fail("Expected NullPointerException for null value");
        } catch (NullPointerException e) {
            assertThat(e.getMessage(), containsString("Registry entry value (Function) cannot be null"));
        }

        // --------------------------------------------------------------------
        // 7. Duplicate class entries.
        // --------------------------------------------------------------------
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> duplicateList = new ArrayList<>();
        duplicateList.add(new SimpleEntry<>(String.class, i -> new HashMap<>()));
        duplicateList.add(new SimpleEntry<>(String.class, i -> new TreeMap<>()));
        try {
            CaseInsensitiveMap.replaceRegistry(duplicateList);
            fail("Expected IllegalArgumentException for duplicate class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Duplicate map type in registry"));
        }

        // --------------------------------------------------------------------
        // 8. Restore original registry to avoid side‑effects for other tests.
        // --------------------------------------------------------------------
        // Use reflection to set the original (could be null) back.
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(registryField, registryField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        registryField.set(null, originalRegistry);
    }
}
