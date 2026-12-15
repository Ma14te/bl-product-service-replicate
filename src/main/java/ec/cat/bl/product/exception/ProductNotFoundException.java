package ec.cat.bl.product.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String id) {
        super("Producto no encontrado en réplica con id: " + id);
    }
}
