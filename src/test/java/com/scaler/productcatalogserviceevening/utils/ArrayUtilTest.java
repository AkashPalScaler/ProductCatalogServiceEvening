package com.scaler.productcatalogserviceevening.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

//Naming rule: write the thing(e.g function),
// the situation(e.g input), and what we expect(the output).
public class ArrayUtilTest {
    @Test
    @DisplayName("Calling getElementByIndex with middle index should return an integer as succesful response")
    void getElementByIndex_middleIndex_returnsElementSuccessfully() {
        // Arrange
        int[] shelf = {10, 20, 30};
        // Act
        int result = ArrayUtil.getElementIndex(shelf, 1);
        // Assert
        assertThat(result).isEqualTo(20);
    }

    @Test
    @DisplayName("Calling getElementByIndex with out of range index should throw an IllegalArgumentException")
    void getElementByIndex_outOfRange_throwsIllegalArgumentException() {
        int[] shelf = {10, 20, 30};
        assertThrows(IllegalArgumentException.class, () -> ArrayUtil.getElementIndex(shelf, -1));
    }

    @ParameterizedTest
    @CsvSource({"0, 10", "1, 20", "2, 30"})
    void getElementByIndex_happyIndexes_returnsElementSuccessfully(int index, int expected) {
        int[] shelf = {10, 20, 30};
        int result = ArrayUtil.getElementIndex(shelf, index);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"-1", "3","12913"})
    void getElementByIndex_badIndexes_throwsIllegalArgumentException(int index) {
        int[] shelf = {10, 20, 30};
        assertThrows(IllegalArgumentException.class, () -> ArrayUtil.getElementIndex(shelf, index));
    }
}
