package com.codewithdondamzy.librarymanagementsystem.Utils;

import org.apache.logging.log4j.util.Strings;

import java.util.function.Predicate;

public class UserCreation implements Predicate<String> {

    @Override
    public boolean test(String firstName) {
        return !firstName.equals("") && firstName.length() <= 15;
    }
}
