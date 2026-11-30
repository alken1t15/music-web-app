package kz.alken1t.backend.dto;

import kz.alken1t.backend.entity.DeletedTrackFile.Failure;

import java.time.Instant;
import java.util.Map;

public record FileCleanupSummary(long pending, Instant oldestEnqueuedAt, Long oldestAgeSeconds,
                                 Map<Failure, Long> pendingByLastFailure) {}
