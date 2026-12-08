package Service;

import java.time.LocalDate;
import java.util.Set;
import java.util.regex.Pattern;

public class ValidationService {

    /* Apply the same email validation rule used in the User model to
    ensure consistent email validation in both places.   */

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    // Egyptian mobile numbers
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+20|0)?1[0125][0-9]{8}$");


    // Text
    /** Text column that does not allow NULL values. */
    public  void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
    }

    public void validateMaxLength(String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            throw new ValidationException(fieldName + " cannot exceed " + max + " characters.");
        }
    }

    /** Stores required text with a maximum number of characters
     * allowed by the database column. */

     public void validateRequired(String value, int max, String fieldName) {
        validateRequired(value, fieldName);
        validateMaxLength(value, max, fieldName);
    }

    /** Stores optional text that can be left empty,
     *  but must not exceed the allowed length when provided. */
    public void validateOptional(String value, int max, String fieldName) {

        validateMaxLength(value, max, fieldName);
    }

    /** Stores a required description that must meet the minimum length
     *  and stay within the database's maximum allowed length. */
     public void validateDescription(String description, int min, int max, String fieldName) {
        validateRequired(description, fieldName);
        if (description.trim().length() < min) {
            throw new ValidationException(
                    fieldName + " must contain at least " + min + " characters.");
        }
        validateMaxLength(description, max, fieldName);
    }


    // User contact information and account security details (Email, Phone, and Password)

    public void validateEmail(String email) {
        validateRequired(email, 100, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format.");
        }
    }

    public void validatePhone(String phone) {
        validateRequired(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new ValidationException("Invalid phone number.");
        }
    }

    /* If the user enters a value in this field,
     the validation function will be called to check it. */
      public void validatePhoneOptional(String phone) {
        if (phone != null && !phone.trim().isEmpty()) {
            validatePhone(phone);
        }
    }

    /** Call on the RAW password before hashing, never on the hash. */
    public void validatePassword(String password) {
        validateRequired(password, "Password");
        if (password.length() < 8) {
            throw new ValidationException("Password must contain at least 8 characters.");
        }
        if (password.length() > 72) { // bcrypt limit
            throw new ValidationException("Password cannot exceed 72 characters.");
        }
    }


    // Entity IDs, date fields, and object references

    public void validatePositiveId(int id, String fieldName) {
        if (id <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
    }

    /** For nullable foreign keys such as  table Claims.(ReviewedBy).
     * */
    public void validatePositiveIdOrNull(Integer id, String fieldName) {
        if (id != null) {
            validatePositiveId(id, fieldName);
        }
    }

    /** Stores a required date that must not be later than the current date. */
     public void validateDate(LocalDate date, String fieldName) {
        if (date == null) {
            throw new ValidationException(fieldName + " is required.");
        }
        validateDateOptional(date, fieldName);
    }

    /** LostDate / FoundDate are nullable: null is fine, future is not. */
    public void validateDateOptional(LocalDate date, String fieldName) {
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new ValidationException(fieldName + " cannot be in the future.");
        }
    }

    public void validateNotNull(Object object, String fieldName) {
        if (object == null) {
            throw new ValidationException(fieldName + " is required.");
        }
    }


    // Status

    /** Use with Item.STATUSES or Claim.STATUSES. */
    public void validateStatus(String status, Set<String> allowed, String fieldName) {
        validateRequired(status, fieldName);
        if (!allowed.contains(status)) {
            throw new ValidationException(fieldName + " must be one of " + allowed);
        }
    }
}