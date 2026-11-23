package com.scaler.productcatalogserviceevening.utils;

public class ArrayUtil {
    public static int getElementIndex(int[] array, int index) {
        if(array == null || index < 0 || index >= array.length){
            throw new IllegalArgumentException("Bad Index :" + index);
        }
        return array[index];
    }
}
