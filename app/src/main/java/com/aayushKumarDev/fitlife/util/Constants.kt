package com.aayushKumarDev.fitlife.util

/**
 * Application-wide constants.
 *
 * This object contains all constant values used throughout the FitLife application,
 * including Firestore collection names, validation rules, and other configuration values.
 */
object Constants {

    // ==================== Firestore Collections ====================

    /**
     * Collection name for user documents.
     * Path: /users/{uid}
     */
    const val COLLECTION_USERS = "users"

    /**
     * Collection name for workout routine documents.
     * Path: /routines/{routineId}
     */
    const val COLLECTION_ROUTINES = "routines"

    /**
     * Subcollection name for exercise documents within a routine.
     * Path: /routines/{routineId}/exercises/{exerciseId}
     */
    const val COLLECTION_EXERCISES = "exercises"

    // ==================== Firestore Fields ====================

    /**
     * Field name for user ID references.
     */
    const val FIELD_USER_ID = "createdBy"

    /**
     * Field name for creation timestamp.
     */
    const val FIELD_CREATED_AT = "createdAt"

    /**
     * Field name for update timestamp.
     */
    const val FIELD_UPDATED_AT = "updatedAt"

    /**
     * Field name for done/completed status.
     */
    const val FIELD_DONE = "done"

    // ==================== Validation Rules ====================

    /**
     * Minimum password length for user registration.
     */
    const val MIN_PASSWORD_LENGTH = 6

    /**
     * Maximum password length for user registration.
     */
    const val MAX_PASSWORD_LENGTH = 128

    /**
     * Minimum display name length.
     */
    const val MIN_NAME_LENGTH = 2

    /**
     * Maximum display name length.
     */
    const val MAX_NAME_LENGTH = 50

    /**
     * Maximum routine name length.
     */
    const val MAX_ROUTINE_NAME_LENGTH = 100

    /**
     * Maximum routine description length.
     */
    const val MAX_ROUTINE_DESCRIPTION_LENGTH = 500

    /**
     * Maximum exercise name length.
     */
    const val MAX_EXERCISE_NAME_LENGTH = 100

    /**
     * Maximum exercise instructions length.
     */
    const val MAX_EXERCISE_INSTRUCTIONS_LENGTH = 1000

    /**
     * Maximum number of equipment items per exercise.
     */
    const val MAX_EQUIPMENT_COUNT = 20

    // ==================== Shared Preferences ====================

    /**
     * Shared preferences file name.
     */
    const val PREFS_NAME = "fitlife_prefs"

    /**
     * Key for storing user session token.
     */
    const val PREF_KEY_USER_TOKEN = "user_token"

    /**
     * Key for storing theme preference (light/dark).
     */
    const val PREF_KEY_THEME = "theme_preference"

    /**
     * Key for storing onboarding completion status.
     */
    const val PREF_KEY_ONBOARDING_COMPLETE = "onboarding_complete"

    // ==================== Navigation Arguments ====================

    /**
     * Navigation argument key for routine ID.
     */
    const val NAV_ARG_ROUTINE_ID = "routineId"

    /**
     * Navigation argument key for exercise ID.
     */
    const val NAV_ARG_EXERCISE_ID = "exerciseId"

    // ==================== Firebase Storage ====================

    /**
     * Firebase Storage path for user profile images.
     * Path: /users/{uid}/profile.jpg
     */
    const val STORAGE_PATH_USER_PROFILES = "users"

    /**
     * Firebase Storage path for exercise images.
     * Path: /exercises/{exerciseId}/image.jpg
     */
    const val STORAGE_PATH_EXERCISES = "exercises"

    // ==================== Error Messages ====================

    /**
     * Generic error message for network failures.
     */
    const val ERROR_NETWORK = "Network error. Please check your connection."

    /**
     * Error message for authentication failures.
     */
    const val ERROR_AUTH_FAILED = "Authentication failed. Please try again."

    /**
     * Error message for invalid email format.
     */
    const val ERROR_INVALID_EMAIL = "Please enter a valid email address."

    /**
     * Error message for wrong password.
     */
    const val ERROR_WRONG_PASSWORD = "Incorrect password. Please try again."

    /**
     * Error message for user not found.
     */
    const val ERROR_USER_NOT_FOUND = "No account found with this email."

    /**
     * Error message for email already in use.
     */
    const val ERROR_EMAIL_IN_USE = "An account with this email already exists."

    /**
     * Error message for weak password.
     */
    const val ERROR_WEAK_PASSWORD = "Password must be at least $MIN_PASSWORD_LENGTH characters."

    /**
     * Error message for empty fields.
     */
    const val ERROR_EMPTY_FIELD = "This field cannot be empty."

    /**
     * Error message for empty email.
     */
    const val ERROR_EMPTY_EMAIL = "Please enter your email address."

    /**
     * Error message for empty password.
     */
    const val ERROR_EMPTY_PASSWORD = "Please enter your password."

    /**
     * Error message for empty name.
     */
    const val ERROR_EMPTY_NAME = "Please enter your name."

    /**
     * Error message for password mismatch.
     */
    const val ERROR_PASSWORD_MISMATCH = "Passwords do not match."

    /**
     * Error message for user not authenticated.
     */
    const val ERROR_NOT_AUTHENTICATED = "Please sign in to continue."

    /**
     * Error message for unauthorized access.
     */
    const val ERROR_UNAUTHORIZED = "You don't have permission to perform this action."

    /**
     * Error message for routine not found.
     */
    const val ERROR_ROUTINE_NOT_FOUND = "Routine not found."

    /**
     * Error message for routine load failure.
     */
    const val ERROR_ROUTINE_LOAD = "Failed to load routines."

    /**
     * Error message for routine create failure.
     */
    const val ERROR_ROUTINE_CREATE = "Failed to create routine."

    /**
     * Error message for routine update failure.
     */
    const val ERROR_ROUTINE_UPDATE = "Failed to update routine."

    /**
     * Error message for routine delete failure.
     */
    const val ERROR_ROUTINE_DELETE = "Failed to delete routine."

    /**
     * Error message for empty routine name.
     */
    const val ERROR_EMPTY_ROUTINE_NAME = "Please enter a routine name."

    /**
     * Error message for exercise not found.
     */
    const val ERROR_EXERCISE_NOT_FOUND = "Exercise not found."

    /**
     * Error message for exercise load failure.
     */
    const val ERROR_EXERCISE_LOAD = "Failed to load exercises."

    /**
     * Error message for exercise create failure.
     */
    const val ERROR_EXERCISE_CREATE = "Failed to create exercise."

    /**
     * Error message for exercise update failure.
     */
    const val ERROR_EXERCISE_UPDATE = "Failed to update exercise."

    /**
     * Error message for exercise delete failure.
     */
    const val ERROR_EXERCISE_DELETE = "Failed to delete exercise."

    /**
     * Error message for empty exercise name.
     */
    const val ERROR_EMPTY_EXERCISE_NAME = "Please enter an exercise name."

    /**
     * Maximum display name length.
     */
    const val MAX_DISPLAY_NAME_LENGTH = 50

    // ==================== Success Messages ====================

    /**
     * Success message for account creation.
     */
    const val SUCCESS_ACCOUNT_CREATED = "Account created successfully!"

    /**
     * Success message for password reset email sent.
     */
    const val SUCCESS_PASSWORD_RESET_SENT = "Password reset email sent. Please check your inbox."

    /**
     * Success message for routine creation.
     */
    const val SUCCESS_ROUTINE_CREATED = "Routine created successfully!"

    /**
     * Success message for routine update.
     */
    const val SUCCESS_ROUTINE_UPDATED = "Routine updated successfully!"

    /**
     * Success message for routine deletion.
     */
    const val SUCCESS_ROUTINE_DELETED = "Routine deleted successfully!"

    /**
     * Success message for exercise creation.
     */
    const val SUCCESS_EXERCISE_CREATED = "Exercise added successfully!"

    /**
     * Success message for exercise update.
     */
    const val SUCCESS_EXERCISE_UPDATED = "Exercise updated successfully!"

    /**
     * Success message for exercise deletion.
     */
    const val SUCCESS_EXERCISE_DELETED = "Exercise deleted successfully!"

    // ==================== Time & Date ====================

    /**
     * Default date format pattern.
     */
    const val DATE_FORMAT_DEFAULT = "MMM dd, yyyy"

    /**
     * Date and time format pattern.
     */
    const val DATETIME_FORMAT_DEFAULT = "MMM dd, yyyy HH:mm"

    /**
     * Time format pattern.
     */
    const val TIME_FORMAT_DEFAULT = "HH:mm"

    // ==================== Cache & Offline ====================

    /**
     * Firestore cache size in bytes (100 MB).
     */
    const val FIRESTORE_CACHE_SIZE_BYTES = 100 * 1024 * 1024L

    /**
     * Maximum offline data age in milliseconds (7 days).
     */
    const val MAX_OFFLINE_DATA_AGE_MS = 7 * 24 * 60 * 60 * 1000L

    // ==================== SMS & Sharing ====================

    /**
     * Maximum SMS message length.
     */
    const val SMS_MAX_LENGTH = 160

    /**
     * SMS body prefix for checklist sharing.
     */
    const val SMS_CHECKLIST_PREFIX = "FitLife Equipment Checklist:\n"

    // ==================== Animation & UI ====================

    /**
     * Default animation duration in milliseconds.
     */
    const val ANIMATION_DURATION_MS = 300

    /**
     * Swipe threshold for gesture recognition (in dp).
     */
    const val SWIPE_THRESHOLD_DP = 100

    /**
     * Long press duration in milliseconds.
     */
    const val LONG_PRESS_DURATION_MS = 500L
}
