package com.notepersona.enums;

import java.util.List;

/**
 * The coding platforms a user can connect: their name, website and the start of a profile link.
 * If you add one, run drop-platform-checks.sql on databases that already have the tables.
 */
public enum Platform {

    LEETCODE("LeetCode", "leetcode.com", List.of("u")),
    GEEKSFORGEEKS("GeeksforGeeks", "geeksforgeeks.org", List.of("profile", "user")),
    CODECHEF("CodeChef", "codechef.com", List.of("users")),
    HACKERRANK("HackerRank", "hackerrank.com", List.of("profile")),
    CODEFORCES("Codeforces", "codeforces.com", List.of("profile"));

    private final String displayName;
    private final String domain;
    private final List<String> profilePaths;

    Platform(String displayName, String domain, List<String> profilePaths) {
        this.displayName = displayName;
        this.domain = domain;
        this.profilePaths = profilePaths;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDomain() {
        return domain;
    }

    /** For example "u", because a LeetCode profile link looks like leetcode.com/u/name. */
    public List<String> getProfilePaths() {
        return profilePaths;
    }

    /** The public page of a user, for example https://leetcode.com/u/name. */
    public String getProfileUrl(String username) {
        return "https://" + domain + "/" + profilePaths.get(0) + "/" + username;
    }
}
