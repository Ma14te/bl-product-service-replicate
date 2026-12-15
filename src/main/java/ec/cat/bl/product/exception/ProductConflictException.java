package ec.cat.bl.product.exception;

public class ProductConflictException extends RuntimeException {
    public ProductConflictException(String id) {
        super("Ya existe un producto en réplica con id " + id + " pero con datos distintos");
    }
}
