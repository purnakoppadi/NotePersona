package com.notepersona.client;

import com.notepersona.dto.ProblemDetailsDto;
import com.notepersona.dto.RecentSolveDto;
import com.notepersona.entity.SolvedProblem;
import com.notepersona.enums.Platform;
import com.notepersona.exception.ExternalServiceException;
import com.notepersona.exception.ResourceNotFoundException;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import java.util.List;

/** Reads public data from one coding platform. Every platform has its own class. */
public interface PlatformClient {

    int MAX_SOLVES = 20;

    Platform getPlatform();

    /** The newest solved problems, newest first. It is an error if the profile cannot be opened. */
    List<RecentSolveDto> fetchRecentSolves(String username);

    /** False for problems that are not DSA, for example SQL. Only HackerRank mixes them. */
    default boolean isDsaProblem(String slug) {
        return true;
    }

    /** The problem text and its topics. The text is empty if the platform does not show it. */
    ProblemDetailsDto fetchDetails(SolvedProblem problem);

    /** The user does not exist, or the profile is private. */
    default ResourceNotFoundException profileNotFound() {
        return new ResourceNotFoundException("We could not open this " + getPlatform().getDisplayName()
                + " profile. Check the link and make sure your profile is public.");
    }

    /** The platform is down, blocks us or is too slow. The real reason is only written to the log. */
    default ExternalServiceException notResponding(Exception reason) {
        String name = getPlatform().getDisplayName();
        LoggerFactory.getLogger(getClass()).warn("{} request failed: {}", name, reason.toString());
        return new ExternalServiceException(
                HttpStatus.BAD_GATEWAY, name + " is not responding right now. Please try again later.");
    }

    /** Picks the client of one platform. */
    static PlatformClient find(List<PlatformClient> clients, Platform platform) {
        for (PlatformClient client : clients) {
            if (client.getPlatform() == platform) {
                return client;
            }
        }
        throw new IllegalStateException("No client for " + platform);
    }
}
