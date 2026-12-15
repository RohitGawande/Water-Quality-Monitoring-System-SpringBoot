package com.wqms.model;

import java.util.Arrays;

/** Database labels are retained for compatibility with the original schema. */
public enum ComplaintStatus {
    PENDING("Pending"), IN_PROGRESS("In Progress"), RESOLVED("Resolved"), REJECTED("Rejected");
    private final String label;
    ComplaintStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
    public static boolean isValid(String label) {
        return Arrays.stream(values()).anyMatch(status -> status.label.equals(label));
    }
}
