package ec.cat.bl.product.service;

import ec.cat.bl.product.exception.ProductConflictException;
import ec.cat.bl.product.exception.ProductNotFoundException;
import ec.cat.bl.product.model.Product;
import ec.cat.bl.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository repository;

    @Value("${app.delay-ms:0}")
    private long delayMs;

    private void applyDelay() {
        if (delayMs > 0) {
            try {
                log.info("[RÉPLICA] Simulando retardo de {} ms", delayMs);
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public record CreateResult(Product product, boolean created) {}

    @Transactional
    public CreateResult create(Product product) {
        applyDelay();
        Optional<Product> existingOpt = repository.findById(product.getId());

        if (existingOpt.isPresent()) {
            Product existing = existingOpt.get();
            if (existing.hasSameData(product)) {
                log.info("[RÉPLICA] Producto {} ya existía con los mismos datos (idempotente 200)", product.getId());
                return new CreateResult(existing, false);
            } else {
                log.warn("[RÉPLICA] Conflicto al crear producto {}: datos distintos", product.getId());
                throw new ProductConflictException(product.getId());
            }
        }

        Product saved = repository.save(product);
        log.info("[RÉPLICA] Producto {} creado exitosamente (201)", saved.getId());
        return new CreateResult(saved, true);
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        applyDelay();
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(String id) {
        applyDelay();
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public Product update(String id, Product updatedData) {
        applyDelay();
        Product existing = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        existing.setNombre(updatedData.getNombre());
        existing.setDescripcion(updatedData.getDescripcion());
        existing.setPrecio(updatedData.getPrecio());
        existing.setStock(updatedData.getStock());

        return repository.save(existing);
    }

    @Transactional
    public void delete(String id) {
        applyDelay();
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
