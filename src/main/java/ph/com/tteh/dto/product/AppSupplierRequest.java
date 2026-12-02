package ph.com.tteh.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import ph.com.tteh.enums.product.PaymentTerms;

@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AppSupplierRequest {

    @NotBlank
    private String supplierName;

    @NotBlank
    private String contactPerson;

    @NotBlank
    private String email;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String address;

    @NotNull(message = "Payment terms are required.")
    private PaymentTerms paymentTerms;

    private String notes;
}
