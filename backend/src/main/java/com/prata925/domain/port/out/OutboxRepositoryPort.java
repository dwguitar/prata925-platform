package com.prata925.domain.port.out;

import com.prata925.domain.model.OutboxEventRecord;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OutboxRepositoryPort {
    OutboxEventRecord save(String eventType, Map<String, Object> payload);

    List<OutboxEventRecord> findUnpublished(int limit);

    void markPublished(UUID id);
}
