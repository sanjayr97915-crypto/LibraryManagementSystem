package com.wipro.lms.util;

public class BookNotAvailableException extends Exception {

    @Override
    public String toString() {

        return "Error : Book is not available.";

    }

}