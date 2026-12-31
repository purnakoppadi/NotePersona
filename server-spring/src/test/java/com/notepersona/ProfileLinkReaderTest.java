package com.notepersona;

import com.notepersona.enums.Platform;
import com.notepersona.exception.BadRequestException;
import com.notepersona.service.ProfileLinkReader;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests which usernames and profile links are accepted, and that fake websites are not. */
class ProfileLinkReaderTest {

    private final ProfileLinkReader linkReader = new ProfileLinkReader();

    @Test
    void acceptsAUsername() {
        for (Platform platform : Platform.values()) {
            assertThat(linkReader.readUsername(platform, " asha_1 ")).isEqualTo("asha_1");
        }
        assertThat(linkReader.readUsername(Platform.CODEFORCES, "asha.rao-k")).isEqualTo("asha.rao-k");
    }

    @Test
    void readsTheUsernameFromAProfileLink() {
        expectUsername(Platform.LEETCODE, "https://leetcode.com/u/asha_1/", "asha_1");
        expectUsername(Platform.LEETCODE, "leetcode.com/u/asha_1", "asha_1");
        expectUsername(Platform.GEEKSFORGEEKS, "https://www.geeksforgeeks.org/profile/asha?tab=activity", "asha");
        expectUsername(Platform.GEEKSFORGEEKS, "https://auth.geeksforgeeks.org/user/asha/practice", "asha");
        expectUsername(Platform.CODECHEF, " HTTPS://WWW.CODECHEF.COM/users/asha.rao ", "asha.rao");
        expectUsername(Platform.HACKERRANK, "https://www.hackerrank.com/profile/asha", "asha");
        expectUsername(Platform.CODEFORCES, "https://codeforces.com/profile/asha", "asha");
    }

    @Test
    void theLinkThatWeShowCanBePastedAgain() {
        for (Platform platform : Platform.values()) {
            expectUsername(platform, platform.getProfileUrl("asha"), "asha");
        }
    }

    @Test
    void theWebsiteMustMatchTheRow() {
        expectWrongProfile(Platform.LEETCODE, "https://www.codechef.com/users/asha", "LeetCode");
        expectWrongProfile(Platform.CODECHEF, "https://leetcode.com/u/asha", "CodeChef");
        expectWrongProfile(Platform.CODEFORCES, "https://www.hackerrank.com/profile/asha", "Codeforces");
    }

    @Test
    void otherTextsAndFakeWebsitesAreRejected() {
        List<String> profiles = List.of(
                "",
                "hello world",
                "asha@example.com",
                "https://example.com/u/asha",
                "https://leetcode.com.evil.com/u/asha",
                "https://evil-leetcode.com/u/asha",
                "https://leetcode.com@evil.com/u/asha",
                "https://evil.com/leetcode.com/u/asha",
                "javascript:alert(1)"
        );
        for (String profile : profiles) {
            expectWrongProfile(Platform.LEETCODE, profile, "LeetCode");
        }
        expectWrongProfile(Platform.LEETCODE, null, "LeetCode");
    }

    @Test
    void linksWithoutUsernameAreRejected() {
        expectNoProfile(Platform.LEETCODE, "https://leetcode.com/problems/two-sum/", "LeetCode");
        expectNoProfile(Platform.LEETCODE, "https://leetcode.com/u/", "LeetCode");
        expectNoProfile(Platform.LEETCODE, "https://leetcode.com/", "LeetCode");
        expectNoProfile(Platform.GEEKSFORGEEKS, "https://www.geeksforgeeks.org/problems/two-sum/1", "GeeksforGeeks");
        expectNoProfile(Platform.CODECHEF, "https://www.codechef.com/problems/FLOW001", "CodeChef");
        expectNoProfile(Platform.HACKERRANK, "https://www.hackerrank.com/challenges/box-it/problem", "HackerRank");
        expectNoProfile(Platform.CODEFORCES, "https://codeforces.com/contest/2301/problem/F", "Codeforces");
    }

    @Test
    void encodedCharactersAreRejected() {
        expectWrongProfile(Platform.CODECHEF, "https://www.codechef.com/users/asha%2F..%2Fadmin", "CodeChef");
    }

    private void expectUsername(Platform platform, String profile, String username) {
        assertThat(linkReader.readUsername(platform, profile)).isEqualTo(username);
    }

    private void expectWrongProfile(Platform platform, String profile, String name) {
        expectError(platform, profile, "Use your " + name + " username or profile link.");
    }

    private void expectNoProfile(Platform platform, String profile, String name) {
        expectError(platform, profile, "This is not a profile link. Open your " + name + " profile and copy that link.");
    }

    private void expectError(Platform platform, String profile, String message) {
        BadRequestException error = assertThrows(
                BadRequestException.class, () -> linkReader.readUsername(platform, profile));
        assertThat(error).hasMessage(message);
    }
}
