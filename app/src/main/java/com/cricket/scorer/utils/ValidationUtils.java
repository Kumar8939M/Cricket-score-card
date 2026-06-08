package com.cricket.scorer.utils;

import android.util.Patterns;

public class ValidationUtils {
    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.length() >= 10 && phone.matches("[0-9]+");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2 && name.matches("[a-zA-Z\\s]+");
    }

    public static boolean isValidTeamName(String teamName) {
        return teamName != null && teamName.trim().length() >= 2;
    }

    public static boolean isValidJerseyNumber(int number) {
        return number >= 0 && number <= 99;
    }
}
