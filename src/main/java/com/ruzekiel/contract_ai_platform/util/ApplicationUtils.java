package com.ruzekiel.contract_ai_platform.util;

import java.util.UUID;

/**
 * Utility class for common operations
 */
public class ApplicationUtils {

    /**
     * Generate unique loan number
     */
    public static String generateLoanNumber() {
        return "LOAN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Generate unique contract number
     */
    public static String generateContractNumber() {
        return "CNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }

    /**
     * Validate SSN format
     */
    public static boolean isValidSSN(String ssn) {
        return ssn != null && ssn.replaceAll("[^0-9]", "").length() == 9;
    }

    /**
     * Check if debt-to-income ratio is acceptable
     */
    public static boolean isDTIAcceptable(Double debtToIncome) {
        return debtToIncome != null && debtToIncome <= 50.0;
    }

    /**
     * Check if credit score is good
     */
    public static boolean isCreditScoreGood(Integer creditScore) {
        return creditScore != null && creditScore >= 650;
    }

    /**
     * Round to 2 decimal places
     */
    public static Double round2Decimals(Double value) {
        if (value == null) return null;
        return Math.round(value * 100.0) / 100.0;
    }
}

