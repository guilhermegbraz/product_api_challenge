package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * {@code CachedProductRepository} is a high-performance decorator over a {@link ProductRepository}
 * that uses a Caffeine-based in-memory cache to reduce expensive lookups to the persistence layer.
 *
 * <p>This implementation provides automatic eviction based on size and expiration policies,
 * leveraging Caffeine's concurrent, non-blocking architecture and adaptive eviction algorithm (W-TinyLFU).</p>
 */
@Slf4j
public class CachedProductRepository implements ProductRepository {

    private final ProductRepository delegate;
    private final Cache<UUID, Product> cache;

    /**
     * Constructs a Caffeine-backed cache repository.
     *
     * @param delegate      The underlying persistence repository.
     * @param maxCacheSize  Maximum number of entries to retain in memory.
     * @param ttlSeconds    Time-to-live for each cache entry, in seconds.
     */
    public CachedProductRepository(ProductRepository delegate, int maxCacheSize, long ttlSeconds) {
        this.delegate = delegate;

        this.cache = Caffeine.newBuilder()
                .maximumSize(maxCacheSize)
                .expireAfterWrite(ttlSeconds, TimeUnit.SECONDS)
                .recordStats()
                .build();

        log.info("Initialized CachedProductRepository with Caffeine (maxSize={}, ttl={}s)", maxCacheSize, ttlSeconds);
    }

    @Override
    public UUID save(Product product) {
        UUID id = delegate.save(product);
        cache.put(id, product);
        log.debug("Product {} saved and cached", id);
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
        Product cached = cache.getIfPresent(id);
        if (cached != null) {
            log.debug("Cache hit for product {}", id);
            return Optional.of(cached);
        }

        log.debug("Cache miss for product {}", id);
        Optional<Product> found = delegate.findById(id);
        found.ifPresent(product -> cache.put(id, product));
        return found;
    }

    @Override
    public boolean update(Product updated) {
        boolean success = delegate.update(updated);
        if (success) {
            cache.put(updated.getId(), updated);
            log.debug("Product {} updated and refreshed in cache", updated.getId());
        }
        return success;
    }

    @Override
    public boolean delete(UUID id) {
        boolean deleted = delegate.delete(id);
        if (deleted) {
            cache.invalidate(id);
            log.debug("Product {} deleted and invalidated from cache", id);
        }
        return deleted;
    }

    @Override
    public void deleteAll() {
        cache.cleanUp();
        delegate.deleteAll();
        log.info("All products deleted from cache and repository");
    }

    @Override
    public List<Product> findByIds(List<UUID> ids) {
        List<Product> results = new ArrayList<>();
        List<UUID> missing = new ArrayList<>();

        for (UUID id : ids) {
            Product cached = cache.getIfPresent(id);
            if (cached != null) {
                results.add(cached);
            } else {
                missing.add(id);
            }
        }

        if (!missing.isEmpty()) {
            log.debug("Cache miss for {} products, fetching from repository", missing.size());
            List<Product> fromRepo = delegate.findByIds(missing);
            fromRepo.forEach(p -> cache.put(p.getId(), p));
            results.addAll(fromRepo);
        }

        return results;
    }
}
