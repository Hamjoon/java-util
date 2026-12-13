package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.Instant;
import java.net.URI;
import java.net.URL;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_Test {

    private Converter converter;

    static class AInteger {
    }

    static class bInteger {
    }

    static class cInteger {
    }

//     private static class SimpleConvert implements Convert<Object> {

        private final java.util.function.Function<Object, Object> fn;

        SimpleConvert(java.util.function.Function<Object, Object> fn) {
            this.fn = fn;
        }

//         @Override
//         public Object convert(Object from) {
//             return fn.apply(from);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        clearStaticConversionDb();
        clearUserDb(converter);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
        clearStaticConversionDb();
    }

    private static void clearStaticConversionDb() {
        getStaticConversionDb().clear();
    }

    private static void clearUserDb(Converter c) {
        getUserDb(c).clear();
    }

    private static Map.Entry<Class<?>, Class<?>> pair(Class<?> src, Class<?> tgt) {
        try {
            Method m = Converter.class.getDeclaredMethod("pair", Class.class, Class.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map.Entry<Class<?>, Class<?>> e = (Map.Entry<Class<?>, Class<?>>) m.invoke(null, src, tgt);
            return e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void getSupportedConversions_returnsNonEmptyMap() {
        Map<String, Set<String>> supported = converter.getSupportedConversions();
        assertNotNull(supported, "The returned map must not be null");
        assertFalse(supported.isEmpty(), "The supported conversions map should contain entries");
        boolean foundNonEmptyTargetSet = supported.values().stream().anyMatch(set -> set != null && !set.isEmpty());
        assertTrue(foundNonEmptyTargetSet, "At least one source type should have a target conversion");
    }

    @Test
    void getSupportedConversions_includesUserAddedConversion() {
        converter.addConversion(String.class, UUID.class, new SimpleConvert(from -> UUID.fromString((String) from)));
        Map<String, Set<String>> supported = converter.getSupportedConversions();
        assertNotNull(supported, "Map must not be null");
        Set<String> targets = supported.get(String.class.getName());
        assertNotNull(targets, "There should be a target set for java.lang.String");
        assertTrue(targets.contains(UUID.class.getName()), "User‑added conversion (String → UUID) must appear in the supported conversions");
    }

    @Test
    void getSupportedConversions_isCaseInsensitiveForSourceNames() {
        Map<String, Set<String>> supported = converter.getSupportedConversions();
        Set<String> lowerCase = supported.get("java.lang.string");
        Set<String> upperCase = supported.get("JAVA.LANG.STRING");
        assertEquals(lowerCase, upperCase, "The source keys in the map must be case‑insensitive");
    }

    @SuppressWarnings("unchecked")
    private static Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getStaticConversionDb() {
        try {
            Field f = Converter.class.getDeclaredField("CONVERSION_DB");
            f.setAccessible(true);
            return (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<Map.Entry<Class<?>, Class<?>>, Convert<?>> getUserDb(Converter c) {
        try {
            Field f = Converter.class.getDeclaredField("USER_DB");
            f.setAccessible(true);
            return (Map<Map.Entry<Class<?>, Class<?>>, Convert<?>>) f.get(c);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void emptyDatabases_returnsEmptyMap() {
        Map<String, Set<String>> result = converter.getSupportedConversions();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "When no conversions are registered the map must be empty");
    }

    @Test
    void staticDbOnly_singleConversion_isReported() {
        getStaticConversionDb().put(pair(String.class, Integer.class), new SimpleConvert(from -> Integer.valueOf((String) from)));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        assertEquals(Set.of(Integer.class.getName()), targets);
    }

    @Test
    void staticDbOnly_multipleConversions_areAllReported() {
        getStaticConversionDb().put(pair(String.class, Long.class), new SimpleConvert(f -> Long.valueOf((String) f)));
        getStaticConversionDb().put(pair(Integer.class, Double.class), new SimpleConvert(f -> Double.valueOf(((Integer) f).doubleValue())));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(Set.of(Long.class.getName()), map.get(String.class.getName()));
        assertEquals(Set.of(Double.class.getName()), map.get(Integer.class.getName()));
    }

    @Test
    void userDbOnly_singleConversion_isReported() {
        converter.addConversion(Date.class, Instant.class, new SimpleConvert(f -> ((Date) f).toInstant()));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get(Date.class.getName());
        assertNotNull(targets);
        assertTrue(targets.contains(Instant.class.getName()));
    }

    @Test
    void userDbOnly_multipleTargetsForSameSource_areMerged() {
        converter.addConversion(URL.class, URI.class, new SimpleConvert(f -> ((URL) f).toURI()));
        converter.addConversion(URL.class, String.class, new SimpleConvert(f -> ((URL) f).toString()));
        converter.addConversion(URL.class, File.class, new SimpleConvert(f -> new File(((URL) f).getFile())));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get(URL.class.getName());
        assertNotNull(targets);
        assertEquals(Set.of(URI.class.getName(), String.class.getName(), File.class.getName()), targets);
    }

    @Test
    void bothDbs_overlappingSource_mergesTargetSets() {
        getStaticConversionDb().put(pair(String.class, Integer.class), new SimpleConvert(f -> Integer.valueOf((String) f)));
        converter.addConversion(String.class, Long.class, new SimpleConvert(f -> Long.valueOf((String) f)));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        assertEquals(Set.of(Integer.class.getName(), Long.class.getName()), targets);
    }

    @Test
    void bothDbs_multipleSourcesAndOverlap_areAllPresent() {
        getStaticConversionDb().put(pair(String.class, Integer.class), new SimpleConvert(f -> Integer.valueOf((String) f)));
        getStaticConversionDb().put(pair(Integer.class, Double.class), new SimpleConvert(f -> Double.valueOf(((Integer) f).doubleValue())));
        converter.addConversion(String.class, Long.class, new SimpleConvert(f -> Long.valueOf((String) f)));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertEquals(Set.of(Integer.class.getName(), Long.class.getName()), map.get(String.class.getName()));
        assertEquals(Set.of(Double.class.getName()), map.get(Integer.class.getName()));
    }

    @Test
    void sourceKeys_areCaseInsensitive() {
        getStaticConversionDb().put(pair(Boolean.class, String.class), new SimpleConvert(f -> f.toString()));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> lower = map.get("java.lang.boolean");
        Set<String> upper = map.get("JAVA.LANG.BOOLEAN");
        assertEquals(lower, upper);
        assertNotNull(lower);
        assertTrue(lower.contains(String.class.getName()));
    }

    @Test
    void sourceKeyOrdering_isCaseInsensitive() {
        getStaticConversionDb().put(pair(Boolean.class, String.class), new SimpleConvert(f -> f.toString()));
        getStaticConversionDb().put(pair(String.class, Integer.class), new SimpleConvert(f -> Integer.valueOf((String) f)));
        getStaticConversionDb().put(pair(URL.class, URI.class), new SimpleConvert(f -> ((URL) f).toURI()));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        List<String> keys = new ArrayList<>(map.keySet());
        List<String> expected = List.of(Boolean.class.getName(), String.class.getName(), URL.class.getName()).stream().sorted(String::compareToIgnoreCase).toList();
        assertEquals(expected, keys);
    }

    @Test
    void duplicateTargetEntries_areDeduplicated() {
        converter.addConversion(String.class, Integer.class, new SimpleConvert(f -> Integer.valueOf((String) f)));
        converter.addConversion(String.class, Integer.class, new SimpleConvert(f -> Integer.valueOf((String) f)));
        converter.addConversion(String.class, Long.class, new SimpleConvert(f -> Long.valueOf((String) f)));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        assertEquals(Set.of(Integer.class.getName(), Long.class.getName()), targets);
    }

    @Test
    void targetSet_isSortedCaseInsensitively() {
        converter.addConversion(String.class, bInteger.class, new SimpleConvert(f -> null));
        converter.addConversion(String.class, AInteger.class, new SimpleConvert(f -> null));
        converter.addConversion(String.class, cInteger.class, new SimpleConvert(f -> null));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        Set<String> targetSet = map.get(String.class.getName());
        assertNotNull(targetSet);
        List<String> ordered = new ArrayList<>(targetSet);
        List<String> expected = List.of(AInteger.class.getName(), bInteger.class.getName(), cInteger.class.getName());
        assertEquals(expected, ordered);
    }

    @Test
    void primitiveSourceTypes_useShortNames() {
        getStaticConversionDb().put(pair(int.class, String.class), new SimpleConvert(f -> f.toString()));
        getStaticConversionDb().put(pair(boolean.class, String.class), new SimpleConvert(f -> f.toString()));
        Map<String, Set<String>> map = converter.getSupportedConversions();
        assertTrue(map.containsKey("int"));
        assertTrue(map.containsKey("boolean"));
        assertEquals(Set.of(String.class.getName()), map.get("int"));
        assertEquals(Set.of(String.class.getName()), map.get("boolean"));
    }

    @Test
    void returnedMap_isDefensiveCopy() {
        converter.addConversion(Date.class, Instant.class, new SimpleConvert(f -> ((Date) f).toInstant()));
        Map<String, Set<String>> first = converter.getSupportedConversions();
        first.remove(Date.class.getName());
        Map<String, Set<String>> second = converter.getSupportedConversions();
        assertTrue(second.containsKey(Date.class.getName()));
        assertEquals(Set.of(Instant.class.getName()), second.get(Date.class.getName()));
    }

    @Test
    void nullSourceInStaticDb_throwsNPE() {
        Map.Entry<Class<?>, Class<?>> key = pair(null, Integer.class);
        getStaticConversionDb().put(key, (Convert<Object>) null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null source class should cause NPE when getShortName(null) is invoked");
    }

    @Test
    void nullTargetInStaticDb_throwsNPE() {
        Map.Entry<Class<?>, Class<?>> key = pair(String.class, null);
        getStaticConversionDb().put(key, (Convert<Object>) null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null target class should cause NPE when getShortName(null) is invoked");
    }

//     @Test
//     void nullSourceAndTargetInUserDb_throwsNPE() {
//         Map<Entry<Class<?>, Class<?>>, Convert<?>> userDb = getUserDb(converter);
//         Map.Entry<Class<?>, Class<?>> key = pair(null, null);
//         userDb.put(key, (Convert<Object>) null);
//         assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "Null source/target in USER_DB must result in NPE");
//     }

    @Test
    void nullConversionFunctionInStaticDb_throwsNPE() {
        Map.Entry<Class<?>, Class<?>> key = pair(String.class, Integer.class);
        getStaticConversionDb().put(key, (Convert<Object>) null);
        assertThrows(NullPointerException.class, () -> converter.getSupportedConversions(), "A null Convert<?> value should cause NPE during iteration");
    }

    @Test
    void concurrentModification_doesNotCrash() throws Exception {
        converter.addConversion(String.class, Integer.class, new SimpleConvert(f -> Integer.valueOf((String) f)));
        converter.addConversion(String.class, Long.class, new SimpleConvert(f -> Long.valueOf((String) f)));
        ExecutorService exec = Executors.newSingleThreadExecutor();
        AtomicBoolean stop = new AtomicBoolean(false);
        Future<?> future = exec.submit(() -> {
            int i = 0;
            while (!stop.get()) {
                Class<?> src = (i % 2 == 0) ? Boolean.class : Character.class;
                Class<?> tgt = (i % 2 == 0) ? Byte.class : Short.class;
                try {
                    converter.addConversion(src, tgt, new SimpleConvert(f -> null));
                } catch (Exception ignored) {
                }
                i++;
            }
        });
        try {
            Map<String, Set<String>> result = converter.getSupportedConversions();
            assertNotNull(result);
        } finally {
            stop.set(true);
            future.get(2, TimeUnit.SECONDS);
            exec.shutdownNow();
        }
    }
}