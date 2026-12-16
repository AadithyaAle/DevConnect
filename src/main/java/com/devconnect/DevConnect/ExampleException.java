package com.devconnect.DevConnect;

public class ExampleException {
    public static void main(String[] args){
        try{
            int result=10/0;              //throws arithmetic exception
        }catch(ArithmeticException e){
            System.out.println((e.getMessage()));
        }finally {
            System.out.println("Execution finished safely");
        }
    }
}
