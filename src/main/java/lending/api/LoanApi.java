package lending.api;

import lending.config.ApiConfig;
import lending.models.request.CreateLoanRequest;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.UUID;

import static io.restassured.RestAssured.given;

public class LoanApi {

    private static final String LOANS = "/v1/loans";
    private static final String LOAN_BY_ID = "/v1/loans/{loanId}";
    private static final String DEFAULT_USER_ID = "user-id";

    private final RequestSpecification spec = new RequestSpecBuilder()
            .setBaseUri(ApiConfig.BASE_URL)
            // internal *.loc env, usually a self-signed / internal CA cert
            .setRelaxedHTTPSValidation()
            // explicit UTF-8 so the Georgian attribute value isn't mangled
            .setContentType(ContentType.JSON.withCharset("UTF-8"))
            .log(io.restassured.filter.log.LogDetail.ALL)
            .build();

    /** Happy-path call: fresh RequestId, no approval needed, default user. */
    public Response createLoan(CreateLoanRequest body) {
        return createLoan(UUID.randomUUID().toString(), false, DEFAULT_USER_ID, body);
    }

    public Response createLoan(String requestId, boolean needsApproval, String userId, CreateLoanRequest body) {
        return given()
                .spec(spec)
                .header("RequestId", requestId)
                .header("X-Needs-Approval", needsApproval)
                .header("X-User-Id", userId)
                .body(body)
                .when()
                .post(LOANS);
    }

    public Response getLoan(long loanId) {
        return given()
                .spec(spec)
                .accept(ContentType.JSON)
                .pathParam("loanId", loanId)
                .when()
                .get(LOAN_BY_ID);
    }
}
