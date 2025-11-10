package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Repository decorator that adds an in-memory LRU cache layer on top of the CSV repository.
 */
@Slf4j
public class CachedProductRepository implements ProductRepository {

    private final ProductRepository delegate;

    private final Map<UUID, CacheEntry> cache;
    private final int maxCacheSize;
    private final Duration ttl;

    public CachedProductRepository(ProductRepository delegate, int maxCacheSize, long ttlSeconds) {
        this.delegate = delegate;
        this.maxCacheSize = maxCacheSize;
        this.ttl = Duration.ofSeconds(ttlSeconds);
        this.cache = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<UUID, CacheEntry> eldest) {
                boolean shouldRemove = size() > CachedProductRepository.this.maxCacheSize;
                if (shouldRemove) {
                    log.debug("Evicting LRU product {} from cache", eldest.getKey());
                }
                return shouldRemove;
            }
        });
    }

    @Override
    public UUID save(Product product) {
        UUID id = delegate.save(product);
        cache.put(id, new CacheEntry(product));
        log.debug("Product {} saved and added to cache", id);
        return id;
    }

    @Override
    public long count() {
        return delegate.count();
    }

    @Override
    public List<Product> listProducts(int offset, int size) {
        return delegate.listProducts(offset, size);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        CacheEntry cached = cache.get(id);
        if (cached != null && !cached.isExpired(ttl)) {
            log.debug("Cache hit for product {}", id);
            return Optional.of(cached.product);
        }

        log.debug("Cache miss for product {}", id);
        Optional<Product> found = delegate.findById(id);
        found.ifPresent(product -> cache.put(id, new CacheEntry(product)));
        return found;
    }

    @Override
    public boolean update(Product updated) {
        boolean success = delegate.update(updated);
        if (success) {
            cache.put(updated.getId(), new CacheEntry(updated));
            log.debug("Product {} updated and refreshed in cache", updated.getId());
        }
        return success;
    }

    @Override
    public boolean delete(UUID id) {
        boolean deleted = delegate.delete(id);
        if (deleted) {
            cache.remove(id);
            log.debug("Product {} removed from cache after deletion", id);
        }
        return deleted;
    }

    @Override
    public List<Product> findByIds(List<UUID> list) {
        List<Product> results = new ArrayList<>();
        List<UUID> missingIds = new ArrayList<>();

        for (UUID id : list) {
            CacheEntry cached = cache.get(id);
            if (cached != null && !cached.isExpired(ttl)) {
                results.add(cached.product);
            } else {
                missingIds.add(id);
            }
        }

        if (!missingIds.isEmpty()) {
            log.debug("Fetching {} missing products from CSV", missingIds.size());
            List<Product> fromRepo = delegate.findByIds(missingIds);
            fromRepo.forEach(p -> cache.put(p.getId(), new CacheEntry(p)));
            results.addAll(fromRepo);
        }

        return results;
    }

    private record CacheEntry(Product product, Instant createdAt) {
        CacheEntry(Product product) {
            this(product, Instant.now());
        }

        boolean isExpired(Duration ttl) {
            return Instant.now().isAfter(createdAt.plus(ttl));
        }
    }
}
