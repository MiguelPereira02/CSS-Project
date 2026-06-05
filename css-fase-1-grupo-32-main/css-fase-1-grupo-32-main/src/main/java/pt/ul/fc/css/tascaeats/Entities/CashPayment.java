package pt.ul.fc.css.tascaeats.Entities;

import jakarta.persistence.Entity;

import pt.ul.fc.css.tascaeats.Enums.PaymentType;

@Entity
public class CashPayment extends Payment {

    private float change;

    public CashPayment() {
        super(PaymentType.CASH);
    }

    public CashPayment(float change) {
        super(PaymentType.CASH);
        this.change = change;
    }

    public float getChange() {
        return change;
    }

    public void setChange(float change) {
        this.change = change;
    }
}
