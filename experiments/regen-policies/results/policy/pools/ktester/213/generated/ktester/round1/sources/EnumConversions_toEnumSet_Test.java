package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnumConversions_toEnumSet_Test {

//     @Test
//     void toEnumSet_convertsCollectionOfNamesToEnumSet() {
//         // given
//         Collection<String> source = Arrays.asList("ONE", "TWO");
//         // when
//         EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);
//         // then
//         assertEquals(EnumSet.of(TestEnum.ONE, TestEnum.TWO), result);
//     }

//     @Test
//     void toEnumSet_convertsArrayOfNamesToEnumSet() {
//         // given
//         String[] source = new String[] { "THREE" };
//         // when
//         EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);
//         // then
//         assertEquals(EnumSet.of(TestEnum.THREE), result);
//     }

//     @Test
//     void toEnumSet_convertsCollectionOfEnumValuesToEnumSet() {
//         // given
//         Collection<TestEnum> source = Arrays.asList(TestEnum.ONE, TestEnum.THREE);
//         // when
//         EnumSet<TestEnum> result = EnumConversions.toEnumSet(source, TestEnum.class);
//         // then
//         assertEquals(EnumSet.of(TestEnum.ONE, TestEnum.THREE), result);
//     }

    @Test
    void toEnumSet_throwsWhenTargetIsNotEnum() {
        // given
        Collection<String> source = Collections.singletonList("ONE");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, String.class));
        assertTrue(ex.getMessage().contains("must be an Enum"));
    }

//     @Test
//     void toEnumSet_throwsWhenSourceIsNeitherCollectionNorArray() {
//         // given
//         Object source = "NOT_A_COLLECTION_OR_ARRAY";
//         // when / then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(source, TestEnum.class));
//         assertTrue(ex.getMessage().contains("Source must be a Collection or Array"));
//     }

    @Test
    void toEnumSet_invalidTargetType() {
        List<String> empty = Collections.emptyList();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(empty, String.class));
        assertTrue(ex.getMessage().contains("must be an Enum"));
    }

//     @Test
//     void toEnumSet_invalidSourceType() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EnumConversions.toEnumSet(42, Color.class));
//         assertTrue(ex.getMessage().contains("Source must be a Collection or Array"));
//     }

//     @Test
//     void toEnumSet_nullSource() {
//         assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(null, Color.class));
//     }

    @Test
    void toEnumSet_nullTarget() {
        assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(Collections.emptyList(), null));
    }

//     @Test
//     void toEnumSet_validCollectionSource() {
//         List<Color> source = Arrays.asList(Color.RED, Color.BLUE);
//         EnumSet<Color> result = EnumConversions.toEnumSet(source, Color.class);
//         assertEquals(EnumSet.of(Color.RED, Color.BLUE), result);
//     }

//     @Test
//     void toEnumSet_validCollectionEmpty() {
//         List<Color> source = Collections.emptyList();
//         EnumSet<Color> result = EnumConversions.toEnumSet(source, Color.class);
//         assertEquals(EnumSet.noneOf(Color.class), result);
//     }

//     @Test
//     void toEnumSet_validArraySource() {
//         Color[] source = new Color[] { Color.GREEN, Color.RED };
//         EnumSet<Color> result = EnumConversions.toEnumSet(source, Color.class);
//         assertEquals(EnumSet.of(Color.GREEN, Color.RED), result);
//     }

//     @Test
//     void toEnumSet_validArrayEmpty() {
//         Color[] source = new Color[] {};
//         EnumSet<Color> result = EnumConversions.toEnumSet(source, Color.class);
//         assertEquals(EnumSet.noneOf(Color.class), result);
//     }

//     @Test
//     void toEnumSet_collectionWithNullElement() {
//         List<Color> source = Arrays.asList(Color.RED, null, Color.BLUE);
//         assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_collectionWithWrongElementType_String() {
//         List<Object> source = Arrays.asList(Color.RED, "GREEN");
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_collectionWithWrongElementType_DifferentEnum() {
//         List<Size> source = Collections.singletonList(Size.SMALL);
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_arrayWithWrongElementType() {
//         Object[] source = new Object[] { Color.RED, "BLUE" };
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_arrayOfPrimitiveInt() {
//         int[] source = new int[] { 1, 2, 3 };
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_duplicateElementsInCollection() {
//         List<Color> source = Arrays.asList(Color.RED, Color.RED, Color.BLUE);
//         EnumSet<Color> result = EnumConversions.toEnumSet(source, Color.class);
//         assertEquals(EnumSet.of(Color.RED, Color.BLUE), result);
//     }

//     @Test
//     void toEnumSet_emptyEnumTypeWithEmptyCollection() {
//         List<EmptyEnum> source = Collections.emptyList();
//         EnumSet<EmptyEnum> result = EnumConversions.toEnumSet(source, EmptyEnum.class);
//         assertEquals(EnumSet.noneOf(EmptyEnum.class), result);
//     }

//     @Test
//     void toEnumSet_emptyEnumTypeWithEmptyArray() {
//         EmptyEnum[] source = new EmptyEnum[] {};
//         EnumSet<EmptyEnum> result = EnumConversions.toEnumSet(source, EmptyEnum.class);
//         assertEquals(EnumSet.noneOf(EmptyEnum.class), result);
//     }

//     @Test
//     void toEnumSet_arrayWithNullElement() {
//         Color[] source = new Color[] { Color.RED, null, Color.BLUE };
//         assertThrows(NullPointerException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_arrayWithWrongEnumTypeElement() {
//         Object[] source = new Object[] { Color.RED, Size.SMALL };
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }

//     @Test
//     void toEnumSet_multiDimensionalArray() {
//         Color[][] source = new Color[][] { { Color.RED } };
//         assertThrows(ClassCastException.class, () -> EnumConversions.toEnumSet(source, Color.class));
//     }
}