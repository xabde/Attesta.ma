
package ma.attesta.company.client;

import ma.attesta.company.dto.AuthUserResponse;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuthClient {

    private final RestClient restClient;

    public AuthClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://auth-service")
                .build();
    }

    public AuthUserResponse getCurrentUser(String token) {

        return restClient.get()
                .uri("/api/auth/me")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + token
                )
                .retrieve()
                .body(AuthUserResponse.class);
    }
}
