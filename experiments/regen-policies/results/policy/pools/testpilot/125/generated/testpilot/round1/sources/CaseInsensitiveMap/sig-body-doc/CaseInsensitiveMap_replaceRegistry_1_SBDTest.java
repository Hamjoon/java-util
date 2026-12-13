package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Tests for {@link CaseInsensitiveMap#replaceRegistry(List)}.
 */
public class CaseInsensitiveMap_replaceRegistry_1_SBDTest {

    @SuppressWarnings("unchecked")
    @Test
    public void testReplaceRegistry() {
        /* -----------------------------------------------------------------
         * 1. Successful replacement with a well‑formed registry.
         * ----------------------------------------------------------------- */
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> goodRegistry = new ArrayList<>();
        goodRegistry.add(new AbstractMap.SimpleEntry<>(
                HashMap.class,
                (Function<Integer, Map<?, ?>>) size -> new HashMap<>(size)));
        goodRegistry.add(new AbstractMap.SimpleEntry<>(
                TreeMap.class,
                (Function<Integer, Map<?, ?>>) size -> new TreeMap<>()));
        // should not throw
        CaseInsensitiveMap.replaceRegistry(goodRegistry);

        /* -----------------------------------------------------------------
         * 2. Null registry argument → NullPointerException.
         * ----------------------------------------------------------------- */
        try {
            CaseInsensitiveMap.replaceRegistry(null);
            fail("Expected NullPointerException for null registry argument");
        } catch (NullPointerException ignored) {
        }

        /* -----------------------------------------------------------------
         * 3. Registry containing a null entry → NullPointerException.
         * ----------------------------------------------------------------- */
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullEntryList = new ArrayList<>();
        nullEntryList.add(null);
        try {
            CaseInsensitiveMap.replaceRegistry(nullEntryList);
            fail("Expected NullPointerException for null entry in registry");
        } catch (NullPointerException ignored) {
        }

        /* -----------------------------------------------------------------
         * 4. Registry containing a null key → NullPointerException.
         * ----------------------------------------------------------------- */
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullKeyList = new ArrayList<>();
        nullKeyList.add(new AbstractMap.SimpleEntry<>(
                null,
                (Function<Integer, Map<?, ?>>) size -> new HashMap<>()));
        try {
            CaseInsensitiveMap.replaceRegistry(nullKeyList);
            fail("Expected NullPointerException for null key in registry entry");
        } catch (NullPointerException ignored) {
        }

        /* -----------------------------------------------------------------
         * 5. Registry containing a null value → NullPointerException.
         * ----------------------------------------------------------------- */
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> nullValueList = new ArrayList<>();
        nullValueList.add(new AbstractMap.SimpleEntry<>(
                LinkedHashMap.class,
                null));
        try {
            CaseInsensitiveMap.replaceRegistry(nullValueList);
            fail("Expected NullPointerException for null value in registry entry");
        } catch (NullPointerException ignored) {
        }

        /* -----------------------------------------------------------------
         * 6. Registry with duplicate Class keys → IllegalArgumentException.
         * ----------------------------------------------------------------- */
        List<Map.Entry<Class<?>, Function<Integer, ? extends Map<?, ?>>>> duplicateList = new ArrayList<>();
        duplicateList.add(new AbstractMap.SimpleEntry<>(
                HashMap.class,
                (Function<Integer, Map<?, ?>>) size -> new HashMap<>(size)));
        duplicateList.add(new AbstractMap.SimpleEntry<>(
                HashMap.class,
                (Function<Integer, Map<?, ?>>) size -> new HashMap<>(size)));
        try {
            CaseInsensitiveMap.replaceRegistry(duplicateList);
            fail("Expected IllegalArgumentException for duplicate Class keys in registry");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
