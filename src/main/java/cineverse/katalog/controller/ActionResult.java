package cineverse.katalog.controller;

public class ActionResult {

    private final boolean success;
    private final String message;
    private final String fieldKey;

    private ActionResult(boolean success, String message, String fieldKey) {
        this.success = success;
        this.message = message;
        this.fieldKey = fieldKey;
    }

    public static ActionResult ok(String message) {
        return new ActionResult(true, message, null);
    }

    public static ActionResult fail(String message) {
        return new ActionResult(false, message, null);
    }

    public static ActionResult fail(String message, String fieldKey) {
        return new ActionResult(false, message, fieldKey);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getFieldKey() {
        return fieldKey;
    }
}
