package com.laesago.backend.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

import com.laesago.backend.catalog.PropertyOffer;
import java.math.BigDecimal;
import org.instancio.Instancio;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(InstancioExtension.class)
class LeaseApplicationTests {
  @Test
  void submissionKeepsTheCustomersTermsAndStartsInSubmittedState() {
    var input =
        Instancio.of(ApplicationInput.class)
            .set(field("initialPayment"), new BigDecimal("1250.25"))
            .set(field("monthlyIncome"), new BigDecimal("2430.50"))
            .set(field("monthlyExpenses"), new BigDecimal("875.75"))
            .create();
    var offer = Instancio.of(PropertyOffer.class).set(field("id"), input.offerId()).create();
    var application = new LeaseApplication(null, offer, input);
    // Simulate the primary key assigned by JPA before the pre-persist callback.
    ReflectionTestUtils.setField(application, "id", 42L);
    application.assignNumber();
    var view = application.view();
    assertThat(view.applicationNumber()).isEqualTo("LG-42");
    assertThat(view.status()).isEqualTo(LeaseApplication.Status.Submitted);
    assertThat(view.leaseTerm()).isEqualTo(input.leaseTerm());
    assertThat(view.offerId()).isEqualTo(input.offerId());
    assertThat(view.initialPayment()).isEqualTo(input.initialPayment());
    assertThat(view.monthlyIncome()).isEqualTo(input.monthlyIncome());
    assertThat(view.monthlyExpenses()).isEqualTo(input.monthlyExpenses());
    assertThat(view.creditHistory()).isEqualTo(input.creditHistory());
  }
}
