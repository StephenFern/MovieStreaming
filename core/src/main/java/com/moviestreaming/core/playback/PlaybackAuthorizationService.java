package com.moviestreaming.core.playback;

import com.moviestreaming.common.api.PlaybackAuthorizationDTO;
import com.moviestreaming.core.auth.AccessDeniedException;
import com.moviestreaming.data.StreamVariantRepository;
import com.moviestreaming.data.SubscriptionRepository;

/**
 * The one authoritative entitlement check the architecture doc requires
 * before a new playback is authorized: a valid, active subscription and at
 * least one encoded variant actually ready to serve. Doesn't yet enforce the
 * plan's resolution ceiling against which variants are offered - see the
 * architecture plan's named limitation (one master manifest already bakes
 * in every encoded variant; capping would need per-plan manifests or
 * segment-level signing, both deferred).
 */
public class PlaybackAuthorizationService {

    private final SubscriptionRepository subscriptionRepository;
    private final StreamVariantRepository streamVariantRepository;

    public PlaybackAuthorizationService(SubscriptionRepository subscriptionRepository,
            StreamVariantRepository streamVariantRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.streamVariantRepository = streamVariantRepository;
    }

    public PlaybackAuthorizationDTO authorize(int userId, int movieId) {
        subscriptionRepository.findActiveByUser(userId)
                .orElseThrow(() -> new AccessDeniedException("No active subscription"));

        if (streamVariantRepository.findReadyByMovieId(movieId).isEmpty()) {
            throw new AccessDeniedException("Movie " + movieId + " is not yet available for streaming");
        }

        return new PlaybackAuthorizationDTO(movieId, masterManifestKeyFor(movieId));
    }

    /** The one place this convention is defined - the Media Worker's HLSGenerator must write to exactly this key. */
    public static String masterManifestKeyFor(int movieId) {
        return "movies/" + movieId + "/master.m3u8";
    }
}
