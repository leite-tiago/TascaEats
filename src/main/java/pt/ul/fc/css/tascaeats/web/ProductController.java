package pt.ul.fc.css.tascaeats.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import pt.ul.fc.css.tascaeats.service.ProductService;
import pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest;
import pt.ul.fc.css.tascaeats.web_dto.ProductResponse;
import pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping("/restaurant/{restaurantId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse addProduct(@PathVariable Long restaurantId, @RequestBody CreateProductRequest request) {
        return productService.addToRestaurant(restaurantId, request);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<ProductResponse> listByRestaurant(@PathVariable Long restaurantId) {
        return productService.listByRestaurant(restaurantId);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.softDelete(id);
    }
}
