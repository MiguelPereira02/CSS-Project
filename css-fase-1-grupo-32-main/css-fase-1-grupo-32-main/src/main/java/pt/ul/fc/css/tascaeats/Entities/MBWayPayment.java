package pt.ul.fc.css.tascaeats.Entities;

import jakarta.persistence.Entity;

import pt.ul.fc.css.tascaeats.Enums.PaymentType;

@Entity
public class MBWayPayment extends Payment {

    private String phoneNumber;

    public MBWayPayment() {
        super(PaymentType.MBWAY);
    }

    public MBWayPayment(String phoneNumber) {
        super(PaymentType.MBWAY);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
