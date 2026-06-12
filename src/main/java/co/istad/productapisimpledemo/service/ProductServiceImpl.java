package co.istad.productapisimpledemo.service;
import co.istad.productapisimpledemo.dto.ProductRequest;
import co.istad.productapisimpledemo.dto.ProductResponse;
import co.istad.productapisimpledemo.dto.UpdateProductRequest;
import co.istad.productapisimpledemo.entity.Product;
import co.istad.productapisimpledemo.mapper.ProductMapper;
import co.istad.productapisimpledemo.repository.ProductRepository;
import co.istad.productapisimpledemo.repository.ProductRepositoryOld;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultLifecycleProcessor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.core.support.RepositoryMethodInvocationListener;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {
    // inject the repository here
    //private final ProductRepositoryOld productRepositoryOld;
   private final ProductRepository productRepository;
   private final ProductMapper productMapper;


    private Product mapToEntity(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());

        return product;
    }
    // mapToResponse -> convert Entity to Response
//   private ProductResponse mapToResponse(Product product) {

    ////        return new ProductResponse(
    ////                product.getId(),
    ////                product.getName(),
    ////                product.getDescription(),
    ////                product.getPrice()
    ////    }    private ProductResponse mapToResponse(Product product) {
//        return new ProductResponse(
//                product.getId(),
//                product.getName(),
//                product.getDescription(),
//                product.getPrice()
//    }

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        // create entity product from the request
        var product = productMapper.mapToProduct(request);
        // set static userID
        product.setUserId(1);
      // insert the data to the table only need to
        // repository.save(entity) = insert
        return productMapper.mapToResponse(productRepository.save(product));

    }

    @Override
    public List<ProductResponse> findProducts() {
        // repository.findAll()
      return productRepository.findAll()
              .stream()
              .map(productMapper::mapToResponse)
              .toList();
    }



    @Override
    public Page<ProductResponse> findAllProducts(String keyword, Pageable pageable) {
        // if no keyword → return all, else filter by keyword in name or description
        if (keyword == null || keyword.isBlank()) {
            return productRepository.findAll(pageable)
                    .map(productMapper::mapToResponse);
        }
        return productRepository.findByKeyword(keyword, pageable)
                .map(productMapper::mapToResponse);
    }


    @Override
    public ProductResponse findProductById(Integer id) {
       var product =  productRepository.findById(id)
               .orElseThrow(()-> new NoSuchElementException("Product with ID = "+id+" not found"));

        return productMapper.mapToResponse(product);
    }

    @Override
    public ProductResponse updateProduct(Integer id , UpdateProductRequest request) {
        // find existing product
        // repository.findById
        var existingProduct = productRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Product with ID = "+id+" not found"));

        if(request.name()!=null)
            existingProduct.setName(request.name());
        if(request.description()!=null)
            existingProduct.setDescription(request.description());
        if(request.price()!=null)
            existingProduct.setPrice(request.price());
        // update product
        productRepository.save(existingProduct);
        return productMapper.mapToResponse(existingProduct);
    }


    @Override
    public boolean deleteProduct(Integer id) {
        // find if the product exist
        // if it's we delete it and return true
        // else return false

        if(productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }



}
