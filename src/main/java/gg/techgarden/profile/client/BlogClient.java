package gg.techgarden.profile.client;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.*;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class BlogClient {

    private final OAuth2AuthorizedClientManager manager;
    private final RestClient.Builder builder;

    private String token() {
        var req = OAuth2AuthorizeRequest.withClientRegistrationId("svc-profile")
                .principal("svc-profile") // any non-null principal key for cache keying
                .build();
        var client = manager.authorize(req);
        OAuth2AccessToken at = client.getAccessToken();
        return at.getTokenValue();
    }

    public void upsertProfileCache(String blogBaseUrl, String sub) {
        var rest = builder
                .requestInterceptor((request, body, exec) -> {
                    request.getHeaders().setBearerAuth(token());
                    return exec.execute(request, body);
                })
                .build();

        rest.put()
                .uri(blogBaseUrl + "/profiles/{sub}", sub)
                .retrieve()
                .toBodilessEntity();
    }

    public RestClient blogClient() {
        return builder
                .requestInterceptor((request, body, exec) -> {
                    request.getHeaders().setBearerAuth(token());
                    return exec.execute(request, body);
                })
                .build();
    }
}