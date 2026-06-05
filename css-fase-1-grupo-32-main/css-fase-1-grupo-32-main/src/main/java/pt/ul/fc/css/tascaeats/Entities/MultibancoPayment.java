package pt.ul.fc.css.tascaeats.Entities;

import jakarta.persistence.Entity;

import pt.ul.fc.css.tascaeats.Enums.PaymentType;

@Entity
public class MultibancoPayment extends Payment {

    private String cardBrand;

    public MultibancoPayment() {
        super(PaymentType.CARD);
    }

    public MultibancoPayment(String cardBrand) {
        super(PaymentType.CARD);
        this.cardBrand = cardBrand;
    }

    public String getCardBrand() {
        return cardBrand;
    }

    public void setCardBrand(String cardBrand) {
        this.cardBrand = cardBrand;
    }
}
