package lending.data;

import lending.enums.FundSourcesType;
import lending.enums.PaymentFrequency;
import lending.enums.PaymentType;
import lending.enums.ScheduleType;
import lending.models.request.CreateLoanRequest;
import lending.models.request.DisburseTransactionDetails;
import lending.models.request.FeeConfiguration;
import lending.models.request.LoanAttribute;
import lending.models.request.PenaltyConfiguration;
import lending.models.request.PrePaymentConfiguration;
import lending.models.request.PtiAttributes;
import lending.models.request.RepaymentScheduleConfiguration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static lending.data.LoanAttributeCode.*;

/**
 * Builds the "loan-generator scheme" request.
 * Returns a builder so a test can override just the fields it cares about:
 *
 *   LoanTestDataFactory.defaultLoanRequest().amount(new BigDecimal("5000")).build();
 */
public final class LoanTestDataFactory {

    // bank/business date: pinned to Tbilisi so a CI box in another timezone can't produce "yesterday"
    private static final ZoneId BANK_ZONE = ZoneId.of("Asia/Tbilisi");
    private static final int PAYMENT_DAY = 25;
    private static final int PAYMENT_COUNT = 13;

    private LoanTestDataFactory() {
    }

    public static LocalDate today() {
        return LocalDate.now(BANK_ZONE);
    }

    /** First payment = next occurrence of {@code paymentDay} strictly after {@code from}. */
    private static LocalDate firstPaymentDateAfter(LocalDate from, int paymentDay) {
        LocalDate candidate = from.withDayOfMonth(paymentDay);
        return candidate.isAfter(from) ? candidate : candidate.plusMonths(1);
    }

    public static CreateLoanRequest.CreateLoanRequestBuilder defaultLoanRequest() {
        LocalDate startDate = today();
        LocalDate firstPaymentDate = firstPaymentDateAfter(startDate, PAYMENT_DAY);
        LocalDate endDate = firstPaymentDate.plusMonths(PAYMENT_COUNT - 1);

        return CreateLoanRequest.builder()
                // must be unique per call
                .apmApplicationId(UUID.randomUUID().toString())
                .productSchemeId(1)
                .currency("GEL")
                .registrationDate(startDate)
                .startDate(startDate)
                .endDate(endDate)
                .firstPaymentDate(firstPaymentDate)
                .isRestructured(false)
                .isRefinanced(false)
                .amount(new BigDecimal("10000.0"))
                .paymentAmount(new BigDecimal("1754.61"))
                .interestRate(new BigDecimal("10.5129"))
                .branchId(11)
                .responsibleUserId("1")
                .customerId(2320571L)
                .coborrowerIds(List.of())
                .prePaymentConfiguration(defaultPrePayments())
                .extraExpenses(null)
                .penaltyConfiguration(PenaltyConfiguration.builder()
                        .delinquencyConfigurationId(1)
                        .penaltyRuleId(1)
                        .build())
                .repaymentScheduleConfiguration(RepaymentScheduleConfiguration.builder()
                        .paymentDay(PAYMENT_DAY)
                        .paymentCount(PAYMENT_COUNT)
                        .paymentFrequency(PaymentFrequency.MONTHLY)
                        .scheduleType(ScheduleType.FLAT_RATE)
                        .build())
                .disburseTransactionDetails(DisburseTransactionDetails.builder()
                        .performTransferToMerchant(true)
                        .description("Disbursement to merchant")
                        .merchantId(2320582L)
                        .discountAmount(new BigDecimal("100"))
                        .loanAccId(804855551L)
                        .merchantAccId(800619711L)
                        .ignoreMerchantAccIdOwnershipValidation(false)
                        .flittRate(new BigDecimal("0.1"))
                        .flittDescription("Flitt Description")
                        .build())
                .feeConfigurations(List.of(FeeConfiguration.builder()
                        .feeConfigurationId(2)
                        .value(new BigDecimal("1.5"))
                        .build()))
                .ptiAttributes(PtiAttributes.builder()
                        .maxTermMonth(18)
                        .prolongable(true)
                        .build())
                .attributes(defaultAttributes());
    }

    private static List<PrePaymentConfiguration> defaultPrePayments() {
        return List.of(
                PrePaymentConfiguration.builder()
                        .paymentType(PaymentType.FULL_PRE_PAYMENT)
                        .fundSourcesType(FundSourcesType.OTHER_BANK_RESOURCE)
                        .prepaymentRate(new BigDecimal("0.7"))
                        .build(),
                PrePaymentConfiguration.builder()
                        .paymentType(PaymentType.PARTIAL_PRE_PAYMENT)
                        .fundSourcesType(FundSourcesType.CLIENT_RESOURCE)
                        .prepaymentRate(new BigDecimal("0.6"))
                        .build(),
                PrePaymentConfiguration.builder()
                        .paymentType(PaymentType.FULL_PRE_PAYMENT)
                        .fundSourcesType(FundSourcesType.CLIENT_RESOURCE)
                        .prepaymentRate(new BigDecimal("0.4"))
                        .build()
        );
    }

    private static List<LoanAttribute> defaultAttributes() {
        return List.of(
                LoanAttribute.of(MAIN_LOAN_ID, "750000001"),
                LoanAttribute.of(PTI_AIR_INCREMENT_VALUE, "0.5"),
                LoanAttribute.of(PTI_RELATED_LOANS, "750000002"),
                LoanAttribute.of(PTI_RELATED_LOANS_KIND, "2.Parallel"),
                LoanAttribute.of(CHANNEL_ID, "5.MB"),
                LoanAttribute.of(OFFER_TYPE, "1.PAL"),
                LoanAttribute.of(PAL_OFFER_ID, "PAL-2024-001"),
                LoanAttribute.of(PROLONGATION_LOANS, "750000003"),
                LoanAttribute.of(SELFEMPLOYED_PERSONAL_INCOME, "true"),
                LoanAttribute.of(SELL_CHANNEL, "1.TBCWSPAL"),
                LoanAttribute.of(LOAN_REPAYMENT_SOURCE, "1.სახელმწიფო ორგანიზაციები")
        );
    }
}
