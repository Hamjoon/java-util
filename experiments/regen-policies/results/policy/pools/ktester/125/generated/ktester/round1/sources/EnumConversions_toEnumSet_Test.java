package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
// static mock method
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class EnumConversions_toEnumSet_Test {

    // the real Converter used by the method under test
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Parameter source for invalid target types (String and Integer).
     */
    private static Stream<Class<?>> invalidTargetProvider() {
        return Stream.of(String.class, Integer.class);
    }

//     @Test
//     void toEnumSet_throwsWhenTargetIsNotEnum() {
//         List<Day> source = List.of(Day.MONDAY, Day.TUESDAY);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, converter, String.class));
//         assertTrue(ex.getMessage().contains("must be an Enum"));
//     }

//     @Test
//     void toEnumSet_throwsWhenSourceIsNeitherCollectionNorArray() {
//         Object notACollection = "I am just a string";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(notACollection, converter, Day.class));
//         assertTrue(ex.getMessage().contains("Source must be a Collection or Array"));
//     }

//     @Test
//     void toEnumSet_convertsFromCollection() {
//         // Mix of enum constant, enum name, ordinal number and a null element.
//         List<Object> source = new ArrayList<>();
//         // already an enum
//         source.add(Day.MONDAY);
//         // name -> enum
//         source.add("WEDNESDAY");
//         // ordinal -> FRIDAY (0‑based)
//         source.add(4);
//         // should be ignored
//         source.add(null);
//         @SuppressWarnings("unchecked")
//         EnumSet<Day> result = EnumConversions.toEnumSet(source, converter, Day.class);
//         assertNotNull(result);
//         assertEquals(3, result.size());
//         assertTrue(result.containsAll(EnumSet.of(Day.MONDAY, Day.WEDNESDAY, Day.FRIDAY)));
//     }

//     @Test
//     void toEnumSet_convertsFromArray() {
//         Object[] source = new Object[] { Day.TUESDAY, "THURSDAY", 0, null };
//         @SuppressWarnings("unchecked")
//         EnumSet<Day> result = EnumConversions.toEnumSet(source, converter, Day.class);
//         assertNotNull(result);
//         assertEquals(3, result.size());
//         assertTrue(result.containsAll(EnumSet.of(Day.TUESDAY, Day.THURSDAY, Day.MONDAY)));
//     }

    @ParameterizedTest
    @MethodSource("invalidTargetProvider")
    void toEnumSet_invalidTargetType_throws(Class<?> invalidTarget) {
        // Use a Mockito mock for the Converter – it is never consulted for the validation path.
        Converter mockConverter = mock(Converter.class);
        List<String> source = List.of("ONE");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, mockConverter, invalidTarget));
        assertTrue(ex.getMessage().contains("must be an Enum"));
    }

//     @Test
//     void toEnumSet_nullSource_throwsNullPointerException() {
//         Converter mockConverter = mock(Converter.class);
//         // The method accesses from.getClass() before any null‑check, so NPE is expected.
//         assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(null, mockConverter, Sample.class));
//     }

//     @Test
//     void toEnumSet_nullTarget_throwsNullPointerException() {
//         Converter mockConverter = mock(Converter.class);
//         List<Sample> source = Collections.emptyList();
//         // target.isEnum() will cause NPE.
//         assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(source, mockConverter, null));
//     }

//     @Test
//     void toEnumSet_invalidSourceType_map_throwsIllegalArgumentException() {
//         Converter mockConverter = mock(Converter.class);
//         Map<String, String> source = new HashMap<>();
//         source.put("ONE", "ONE");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, mockConverter, Sample.class));
//         assertTrue(ex.getMessage().contains("Source must be a Collection or Array"));
//     }

//     @Test
//     void toEnumSet_invalidSourceType_string_throwsIllegalArgumentException() {
//         Converter mockConverter = mock(Converter.class);
//         String source = "just a string";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, mockConverter, Sample.class));
//         assertTrue(ex.getMessage().contains("Source must be a Collection or Array"));
//     }

//     @Test
//     void toEnumSet_collectionOfEnumConstants_copiesIntoEnumSet() {
//         // The source collection already contains enum instances; duplicates should be ignored.
//         List<Sample> source = Arrays.asList(Sample.ONE, Sample.TWO, Sample.ONE, Sample.TWO);
//         @SuppressWarnings("unchecked")
//         EnumSet<Sample> result = EnumConversions.toEnumSet(source, converter, Sample.class);
//         assertNotNull(result);
//         assertEquals(2, result.size());
//         assertTrue(result.containsAll(EnumSet.of(Sample.ONE, Sample.TWO)));
//     }
}