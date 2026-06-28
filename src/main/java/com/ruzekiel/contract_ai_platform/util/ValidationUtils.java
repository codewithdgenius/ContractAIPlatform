package com.ruzekiel.contract_ai_platform.util;

/**
 * Utility class for validating business rules and constraints
 */
public class ValidationUtils {

    /**
     * Validate mortgage application data
     */
    public static boolean validateMortgageApplication(Double loanAmount, Double propertyValue, 
                                                       Double downPayment, Integer creditScore) {
        // Loan amount should not exceed 80% of property value
        double loanToValueRatio = loanAmount / propertyValue;
        if (loanToValueRatio > 0.80) {
            return false;
        }

        // Down payment should be at least 20%
        double downPaymentRatio = downPayment / propertyValue;
        if (downPaymentRatio < 0.20) {
            return false;
        }

        // Credit score should be at least 620
        if (creditScore < 620) {
            return false;
        }

        return true;
    }

    /**
     * Validate document upload
     */
    public static boolean validateDocumentUpload(Long fileSize, String fileType) {
        // Max file size: 10MB
        long maxFileSize = 10 * 1024 * 1024;
        if (fileSize > maxFileSize) {
            return false;
        }

        // Allowed file types
        String[] allowedTypes = {"PDF", "DOCX", "DOC", "JPG", "JPEG", "PNG"};
        boolean isAllowed = false;
        for (String type : allowedTypes) {
            if (fileType.equalsIgnoreCase(type)) {
                isAllowed = true;
                break;
            }
        }

        return isAllowed;
    }

    /**
     * Validate payment amount
     */
    public static boolean validatePaymentAmount(Double actualAmount, Double expectedAmount) {
        // Allow 1% variance
        double tolerance = expectedAmount * 0.01;
        return Math.abs(actualAmount - expectedAmount) <= tolerance;
    }

    /**
     * Validate interest rate
     */
    public static boolean validateInterestRate(Double interestRate) {
        return interestRate != null && interestRate > 0 && interestRate <= 15.0;
    }

    /**
     * Validate loan term
     */
    public static boolean validateLoanTerm(Integer loanTermMonths) {
        return loanTermMonths != null && loanTermMonths >= 60 && loanTermMonths <= 360;
    }
}

