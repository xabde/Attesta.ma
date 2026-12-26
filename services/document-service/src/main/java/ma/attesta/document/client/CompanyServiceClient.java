
package ma.attesta.document.client;

import ma.attesta.document.dto.CompanyResponse;
import ma.attesta.document.exception.DocumentAccessDeniedException;
import ma.attesta.document.exception.ServiceUnavailableException;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class CompanyServiceClient {

    private final RestClient restClient;

    public CompanyServiceClient(RestClient.Builder builder) {

        this.restClient = builder.clone()
                .baseUrl("http://company-service")
                .build();
    }

    public CompanyResponse getCompanyById(
            Long companyId,
            String token) {

        String authorization = token.startsWith("Bearer ")
                ? token
                : "Bearer " + token;

        try {

            return restClient.get()
                    .uri("/api/companies/{id}", companyId)
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            authorization
                    )
                    .retrieve()
                    .body(CompanyResponse.class);

        } catch (RestClientResponseException ex) {

            int status = ex.getStatusCode().value();

            if (status == 401
                    || status == 403
                    || status == 404) {

                throw new DocumentAccessDeniedException(
                        "Company access denied"
                );
            }

            throw new ServiceUnavailableException(
                    "Company service unavailable",
                    ex
            );

        } catch (RestClientException ex) {

            throw new ServiceUnavailableException(
                    "Company service unavailable",
                    ex
            );
        }
    }
}
