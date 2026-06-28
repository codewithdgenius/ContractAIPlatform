package com.ruzekiel.contract_ai_platform.util;

/**
 * Constants used throughout the application
 */
public class AppConstants {

    // API versioning
    public static final String API_VERSION = "/api/v1";

    // User roles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_LOAN_OFFICER = "LOAN_OFFICER";
    public static final String ROLE_BORROWER = "BORROWER";
    public static final String ROLE_AUDITOR = "AUDITOR";

    // Mortgage statuses
    public static final String MORTGAGE_STATUS_PENDING = "PENDING";
    public static final String MORTGAGE_STATUS_APPROVED = "APPROVED";
    public static final String MORTGAGE_STATUS_REJECTED = "REJECTED";
    public static final String MORTGAGE_STATUS_CLOSED = "CLOSED";

    // Contract statuses
    public static final String CONTRACT_STATUS_DRAFT = "DRAFT";
    public static final String CONTRACT_STATUS_GENERATED = "GENERATED";
    public static final String CONTRACT_STATUS_SIGNED = "SIGNED";
    public static final String CONTRACT_STATUS_EXECUTED = "EXECUTED";
    public static final String CONTRACT_STATUS_CANCELLED = "CANCELLED";

    // Payment statuses
    public static final String PAYMENT_STATUS_SCHEDULED = "SCHEDULED";
    public static final String PAYMENT_STATUS_PAID = "PAID";
    public static final String PAYMENT_STATUS_OVERDUE = "OVERDUE";
    public static final String PAYMENT_STATUS_MISSED = "MISSED";

    // Risk levels
    public static final String RISK_LEVEL_LOW = "LOW";
    public static final String RISK_LEVEL_MEDIUM = "MEDIUM";
    public static final String RISK_LEVEL_HIGH = "HIGH";

    // Document types
    public static final String DOC_TYPE_ID_PROOF = "ID_PROOF";
    public static final String DOC_TYPE_INCOME_PROOF = "INCOME_PROOF";
    public static final String DOC_TYPE_EMPLOYMENT = "EMPLOYMENT_VERIFICATION";
    public static final String DOC_TYPE_BANK_STATEMENT = "BANK_STATEMENTS";
    public static final String DOC_TYPE_PROPERTY = "PROPERTY_DOCUMENTS";
    public static final String DOC_TYPE_TAX = "TAX_RETURNS";

    // Business rules
    public static final Double MIN_CREDIT_SCORE = 620.0;
    public static final Double MAX_DTI_RATIO = 50.0;
    public static final Double LTV_RATIO = 0.80;  // Loan To Value
    public static final Double MIN_DOWN_PAYMENT = 0.20;

    // Pagination
    public static final Integer DEFAULT_PAGE_SIZE = 20;
    public static final Integer MAX_PAGE_SIZE = 100;

    // Audit actions
    public static final String AUDIT_ACTION_CREATE = "CREATE";
    public static final String AUDIT_ACTION_UPDATE = "UPDATE";
    public static final String AUDIT_ACTION_DELETE = "DELETE";
    public static final String AUDIT_ACTION_APPROVE = "APPROVE";
    public static final String AUDIT_ACTION_REJECT = "REJECT";

    // Error messages
    public static final String ERROR_RESOURCE_NOT_FOUND = "Requested resource not found";
    public static final String ERROR_INVALID_INPUT = "Invalid input provided";
    public static final String ERROR_BUSINESS_VIOLATION = "Business rule violation";
    public static final String ERROR_UNAUTHORIZED = "Unauthorized access";
    public static final String ERROR_INTERNAL_SERVER = "Internal server error occurred";

    // Success messages
    public static final String SUCCESS_CREATED = "Resource created successfully";
    public static final String SUCCESS_UPDATED = "Resource updated successfully";
    public static final String SUCCESS_DELETED = "Resource deleted successfully";
}

