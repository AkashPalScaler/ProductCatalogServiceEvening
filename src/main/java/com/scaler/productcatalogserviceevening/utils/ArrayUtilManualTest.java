package com.scaler.productcatalogserviceevening.utils;

public class ArrayUtilManualTest {
    public static void getElementIndexTest(){
        int[] shelf = {10, 20, 30};

        if(ArrayUtil.getElementIndex(shelf, 1) == 20){
            System.out.println("PASS: middle slot test");
        } else{
            System.out.println("FAIL: middle slot test");
        }
        try{
            ArrayUtil.getElementIndex(shelf, 3);
            System.out.println("FAIL: Index out of bounds");
        }catch (IllegalArgumentException e){
            System.out.println("PASS: Index out of bounds");
        }catch (Exception e){
            System.out.println("FAIL: Index out of bounds");
        }



    }

    public static void main(String[] args) {
        getElementIndexTest();
    }
}
