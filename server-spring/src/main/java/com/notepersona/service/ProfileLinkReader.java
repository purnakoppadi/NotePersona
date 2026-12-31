package com.notepersona.service;

import com.notepersona.enums.Platform;
import com.notepersona.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Locale;

/** Reads the username from a profile link, or checks a typed username. For safety, it never opens the link. */
@Component
public class ProfileLinkReader {

    /** The user can type "asha" or paste "https://leetcode.com/u/asha/". */
    public String readUsername(Platform platform, String profile) {
        String text = profile == null ? "" : profile.trim();
        String username = text.contains("/") ? readFromLink(platform, text) : text;

        if (!username.matches("[A-Za-z0-9._-]{1,50}")) {
            throw wrongProfile(platform);
        }
        return username;
    }

    /** The path of a profile link looks like "/u/name", so the username is the second part. */
    private String readFromLink(Platform platform, String link) {
        URI uri = toUri(platform, link);
        // Only the real website counts, so "leetcode.com.evil.com" is not LeetCode
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (!("." + host).endsWith("." + platform.getDomain())) {
            throw wrongProfile(platform);
        }

        String[] parts = uri.getRawPath().split("/");
        if (parts.length < 3 || !platform.getProfilePaths().contains(parts[1])) {
            throw new BadRequestException("This is not a profile link. Open your " + platform.getDisplayName()
                    + " profile and copy that link.");
        }
        return parts[2];
    }

    private URI toUri(Platform platform, String link) {
        try {
            return URI.create(link.contains("://") ? link : "https://" + link);
        } catch (IllegalArgumentException ex) {
            throw wrongProfile(platform);
        }
    }

    private BadRequestException wrongProfile(Platform platform) {
        return new BadRequestException("Use your " + platform.getDisplayName() + " username or profile link.");
    }
}
