package gg.techgarden.profile.service;

import gg.techgarden.profile.client.BlogClient;
import gg.techgarden.profile.persistence.entity.Profile;
import gg.techgarden.profile.persistence.repository.ProfileRepository;
import gg.techgarden.profile.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final BlogClient blogClient;

    @Value("${app.blog.url:http://localhost:8081}")
    private String blogServiceUrl;

    public Profile updateProfile(Profile profile) {
        profile = profileRepository.save(profile);
        blogClient.blogClient()
                .put()
                .uri(blogServiceUrl + "/profiles/{sub}", profile.getSub())
                .body(profile)
                .retrieve()
                .toBodilessEntity();
        return profile;
    }

    public Optional<Profile> getProfile(UUID sub) {
        return profileRepository.findById(sub);
    }

    public Optional<Profile> getProfileByUsername(String username) {
        return profileRepository.findByDisplayName((username));
    }
}
