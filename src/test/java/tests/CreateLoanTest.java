package tests;

import lending.api.LoanApi;
import lending.data.LoanTestDataFactory;
import lending.models.request.CreateLoanRequest;
import lending.models.request.DisburseTransactionDetails;
import lending.models.request.LoanAttribute;
import lending.models.response.CreateLoanResponse;
import lending.models.response.LoanAttributeResponse;
import io.restassured.response.Response;
import lending.models.response.LoanDetailsResponse;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

public class CreateLoanTest extends BaseTest {

    private final LoanApi loanApi = new LoanApi();

    @Test(description = "Create a loan with the loan-generator scheme, then GET it by loanId and verify what was stored")
    public void createLoan_thenGetByLoanId_returnsStoredLoan() {

        // ---------- step 1: create ----------
        CreateLoanRequest request = LoanTestDataFactory.defaultLoanRequest().build();

        Response createResponse = loanApi.createLoan(request);
        // adjust to the real code once you confirm it in swagger
        createResponse.then().statusCode(anyOf(is(200), is(201)));

        CreateLoanResponse created = createResponse.as(CreateLoanResponse.class);

        SoftAssert createSoft = new SoftAssert();
        createSoft.assertNotNull(created.getLoanId(), "loanId");
        createSoft.assertTrue(created.getLoanId() != null && created.getLoanId() > 0, "loanId should be positive");
        createSoft.assertEquals(created.getVersion(), Integer.valueOf(1), "version");
        createSoft.assertEquals(created.getStatus(), "Completed", "status");
        createSoft.assertAll(); // stop here if create failed, no point calling GET with a bad id

        // ---------- step 2: get by id ----------
        Response getResponse = loanApi.getLoan(created.getLoanId());
        getResponse.then().statusCode(200);

        LoanDetailsResponse loan = getResponse.as(LoanDetailsResponse.class);

        // ---------- step 3: compare with what we sent ----------
        assertLoanMatchesRequest(loan, request, created);
    }

    private void assertLoanMatchesRequest(LoanDetailsResponse loan, CreateLoanRequest req, CreateLoanResponse created) {
        SoftAssert soft = new SoftAssert();

        // identity
        soft.assertEquals(loan.getLoanId(), created.getLoanId(), "loanId");
        soft.assertEquals(loan.getApmApplicationId(), req.getApmApplicationId(), "apmApplicationId");
        soft.assertEquals(loan.getProductSchemeId(), req.getProductSchemeId(), "productSchemeId");
        soft.assertNotNull(loan.getAgreementNumber(), "agreementNumber");
        soft.assertNotNull(loan.getVersion(), "version");
        soft.assertNotNull(loan.getStatus(), "status");

        // dates (registrationDate comes back as a date-time, so only checked for presence)
//        soft.assertNotNull(loan.getRegistrationDate(), "registrationDate");
        soft.assertNotNull(loan.getRegistrationDate(), "registrationDate");
        if (loan.getRegistrationDate() != null) {
            soft.assertEquals(loan.getRegistrationDate().toLocalDate(), req.getRegistrationDate(), "registrationDate");
        }
        soft.assertEquals(loan.getStartDate(), req.getStartDate(), "startDate");
        soft.assertEquals(loan.getEndDate(), req.getEndDate(), "endDate");
        soft.assertEquals(loan.getFirstPaymentDate(), req.getFirstPaymentDate(), "firstPaymentDate");

        // money
        soft.assertEquals(loan.getCurrency(), req.getCurrency(), "currency");
        assertDecimal(soft, loan.getAmount(), req.getAmount(), "amount");
        BigDecimal expectedPayment = flatRatePayment(
                req.getAmount(),
                req.getInterestRate(),
                req.getRepaymentScheduleConfiguration().getPaymentCount());
        assertDecimal(soft, loan.getPaymentAmount(), expectedPayment, "paymentAmount");
        assertDecimal(soft, loan.getInterestRate(), req.getInterestRate(), "interestRate");

        // flags / ownership
        soft.assertEquals(loan.getIsRestructured(), req.getIsRestructured(), "isRestructured");
        soft.assertEquals(loan.getIsRefinanced(), req.getIsRefinanced(), "isRefinanced");
        soft.assertEquals(loan.getBranchId(), req.getBranchId(), "branchId");
        soft.assertEquals(loan.getResponsibleUserId(), req.getResponsibleUserId(), "responsibleUserId");
        soft.assertEquals(loan.getCustomerId(), req.getCustomerId(), "customerId");
        soft.assertEquals(loan.getCoborrowerIds(), req.getCoborrowerIds(), "coborrowerIds");

        // penalty
        soft.assertNotNull(loan.getPenaltyConfiguration(), "penaltyConfiguration");
        if (loan.getPenaltyConfiguration() != null) {
            soft.assertEquals(loan.getPenaltyConfiguration().getDelinquencyConfigurationId(),
                    req.getPenaltyConfiguration().getDelinquencyConfigurationId(), "delinquencyConfigurationId");
            soft.assertEquals(loan.getPenaltyConfiguration().getPenaltyRuleId(),
                    req.getPenaltyConfiguration().getPenaltyRuleId(), "penaltyRuleId");
        }

        // repayment schedule
        soft.assertNotNull(loan.getRepaymentScheduleConfiguration(), "repaymentScheduleConfiguration");
        if (loan.getRepaymentScheduleConfiguration() != null) {
            var actual = loan.getRepaymentScheduleConfiguration();
            var expected = req.getRepaymentScheduleConfiguration();
            soft.assertEquals(actual.getPaymentDay(), expected.getPaymentDay(), "paymentDay");
            soft.assertEquals(actual.getPaymentCount(), expected.getPaymentCount(), "paymentCount");
            soft.assertEquals(actual.getPaymentFrequency(), expected.getPaymentFrequency(), "paymentFrequency");
            soft.assertEquals(actual.getScheduleType(), expected.getScheduleType(), "scheduleType");
        }

        // disbursement
        soft.assertNotNull(loan.getDisburseTransactionDetails(), "disburseTransactionDetails");
        if (loan.getDisburseTransactionDetails() != null) {
            DisburseTransactionDetails actual = loan.getDisburseTransactionDetails();
            DisburseTransactionDetails expected = req.getDisburseTransactionDetails();
            soft.assertEquals(actual.getPerformTransferToMerchant(), expected.getPerformTransferToMerchant(), "performTransferToMerchant");
            soft.assertEquals(actual.getDescription(), expected.getDescription(), "disburse description");
            soft.assertEquals(actual.getMerchantId(), expected.getMerchantId(), "merchantId");
            soft.assertEquals(actual.getLoanAccId(), expected.getLoanAccId(), "loanAccId");
            soft.assertEquals(actual.getMerchantAccId(), expected.getMerchantAccId(), "merchantAccId");
            soft.assertEquals(actual.getFlittDescription(), expected.getFlittDescription(), "flittDescription");
            assertDecimal(soft, actual.getDiscountAmount(), expected.getDiscountAmount(), "discountAmount");
            assertDecimal(soft, actual.getFlittRate(), expected.getFlittRate(), "flittRate");
        }

        // lists: compared order-independently, since the API may not keep the order we sent
        List<String> expectedPrepayments = req.getPrePaymentConfiguration().stream()
                .map(p -> p.getPaymentType() + "|" + p.getFundSourcesType() + "|" + plain(p.getPrepaymentRate()))
                .sorted().collect(Collectors.toList());
        List<String> actualPrepayments = loan.getPrePaymentConfiguration() == null ? List.of()
                : loan.getPrePaymentConfiguration().stream()
                  .map(p -> p.getPaymentType() + "|" + p.getFundSourcesType() + "|" + plain(p.getPrepaymentRate()))
                  .sorted().collect(Collectors.toList());
        soft.assertEquals(actualPrepayments, expectedPrepayments, "prePaymentConfiguration");

        List<String> expectedFees = req.getFeeConfigurations().stream()
                .map(f -> f.getFeeConfigurationId() + "|" + plain(f.getValue()))
                .sorted().collect(Collectors.toList());
        List<String> actualFees = loan.getFeeConfigurations() == null ? List.of()
                : loan.getFeeConfigurations().stream()
                  .map(f -> f.getFeeConfigurationId() + "|" + plain(f.getValue()))
                  .sorted().collect(Collectors.toList());
        soft.assertEquals(actualFees, expectedFees, "feeConfigurations");

        // attributes: only the codes are compared. In the swagger example the stored values lose the
        // numeric prefix we send ("5.MB" -> "MB"), so values need a decision from the team first.
        Set<String> expectedCodes = req.getAttributes().stream()
                .map(LoanAttribute::getCode).collect(Collectors.toSet());
        Set<String> actualCodes = loan.getAttributes() == null ? Set.of()
                : loan.getAttributes().stream().map(LoanAttributeResponse::getCode).collect(Collectors.toSet());
        soft.assertTrue(actualCodes.containsAll(expectedCodes),
                "missing attribute codes: " + expectedCodes.stream().filter(c -> !actualCodes.contains(c)).collect(Collectors.toList()));

        soft.assertAll();
    }

    /** 10000.0 vs 10000 is the same number: compare by value, not by scale. */
    private static void assertDecimal(SoftAssert soft, BigDecimal actual, BigDecimal expected, String field) {
        soft.assertNotNull(actual, field);
        if (actual != null && expected != null) {
            soft.assertEquals(actual.compareTo(expected), 0, field + ": expected " + expected + " but was " + actual);
        }
    }

    private static String plain(BigDecimal value) {
        return value == null ? "null" : value.stripTrailingZeros().toPlainString();
    }

    private static BigDecimal flatRatePayment(BigDecimal amount, BigDecimal annualRatePercent, int count) {
        BigDecimal interest = amount.multiply(annualRatePercent)
                .multiply(BigDecimal.valueOf(count))
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        return amount.add(interest).divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }
}
