
package ma.attesta.document.client;

import ma.attesta.document.dto.AuthUserResponse;
import ma.attesta.document.exception.ServiceUnavailableException;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class AuthServiceClient {

    private final RestClient restClient;

    public AuthServiceClient(RestClient.Builder builder) {

        this.restClient = builder.clone()
                .baseUrl("http://auth-service")
                .build();
    }

    public AuthUserResponse getCurrentUser(String token) {

        if (token == null || token.isBlank()) {
            return null;
        }

        String authorization = token.startsWith("Bearer ")
                ? token
                : "Bearer " + token;

        try {

            return restClient.get()
                    .uri("/api/auth/me")
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            authorization
                    )
                    .retrieve()
                    .body(AuthUserResponse.class);

        } catch (RestClientResponseException ex) {

            int status = ex.getStatusCode().value();

            if (status == 401 || status == 403) {
                return null;
            }

            throw new ServiceUnavailableException(
                    "Authentication service unavailable",
                    ex
            );

        } catch (RestClientException ex) {

            throw new ServiceUnavailableException(
                    "Authentication service unavailable",
                    ex
            );
        }
    }
}
