package gg.techgarden.profile.controller;

import gg.techgarden.profile.persistence.entity.Profile;
import gg.techgarden.profile.service.ProfileService;
import gg.techgarden.profile.util.SecurityUtil;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PutMapping("/{sub}")
    public Profile updateProfile(@PathVariable UUID sub, @RequestBody @Nullable Profile profile) {
        Profile secProfile = SecurityUtil.getCurrentUserProfile().orElseThrow(() -> new HttpClientErrorException(HttpStatus.UNAUTHORIZED));
        if (profile == null) {
            profile = secProfile;
        }
        if (profile.getSub() == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Sub is required for update");
        }
        if (!secProfile.getSub().equals(profile.getSub())) {
            throw new HttpClientErrorException(HttpStatus.FORBIDDEN);
        }
        if (!sub.equals(profile.getSub())) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST, "Path Sub and Profile Sub do not match");
        }
        return profileService.updateProfile(profile);
    }

    @GetMapping
    public Profile getProfile(@RequestParam(required = false) UUID sub, @RequestParam(required = false) String username) {
        if (sub == null && username == null) {
            throw new HttpClientErrorException(HttpStatus.BAD_REQUEST);
        }
        Optional<Profile> profileOpt;
        if (sub == null) {
            profileOpt = profileService.getProfileByUsername(username);
        } else {
            profileOpt = profileService.getProfile(sub);
        }
        if (profileOpt.isEmpty()) {
            throw new HttpClientErrorException(HttpStatus.NOT_FOUND);
        } else {
            return profileOpt.get();
        }
    }
}