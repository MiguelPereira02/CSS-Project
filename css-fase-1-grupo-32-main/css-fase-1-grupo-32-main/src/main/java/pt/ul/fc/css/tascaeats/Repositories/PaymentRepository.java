package pt.ul.fc.css.tascaeats.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pt.ul.fc.css.tascaeats.Entities.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    @Query("SELECT AVG(c.change) FROM CashPayment c")
    Double getAverageCashChange();
}
