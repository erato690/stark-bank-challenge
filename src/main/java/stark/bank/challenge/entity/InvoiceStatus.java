package stark.bank.challenge.entity;

import lombok.Getter;

@Getter
public enum InvoiceStatus {
    created,
    paid,
    canceled,
    overdue,
    expired,
    credited,
    voided;

    public static InvoiceStatus fromValue(String value) {
        try {
            return valueOf(value.toLowerCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid invoice status: " + value);
        }
    }

    public boolean canTransitionTo(InvoiceStatus newStatus) {
        return switch (this) {
            case created -> newStatus == paid || newStatus == canceled || newStatus == overdue;
            case paid -> newStatus == voided || newStatus == credited;
            case overdue -> newStatus == expired || newStatus == canceled;
            case canceled, expired, voided, credited -> false;
        };
    }
}
