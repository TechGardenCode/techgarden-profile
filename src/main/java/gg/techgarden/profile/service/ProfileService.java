package gg.techgarden.profile.service;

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

import java.util.UUID;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {
    private final ProfileRepository profileRepository;
    private final RestClient restClient;

    @Value("${app.blog.url:http://localhost:8081}")
    private String blogServiceUrl;

    public Profile updateProfile(Profile profile) {
        profile = profileRepository.save(profile);
        restClient.put().uri(blogServiceUrl + "/profiles/" + profile.getSub()).body(profile).retrieve().body(Void.class);
        return profile;
    }
}
