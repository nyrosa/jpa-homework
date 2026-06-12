package co.istad.productapisimpledemo.service;

import co.istad.productapisimpledemo.advisor.ResourceAlreadyExistException;
import co.istad.productapisimpledemo.dto.CategoryRequest;
import co.istad.productapisimpledemo.dto.CategoryResponse;
import co.istad.productapisimpledemo.entity.Category;
import co.istad.productapisimpledemo.mapper.CategoryMapper;
import co.istad.productapisimpledemo.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService{
    private final CategoryMapper categoryMapper;

    private final CategoryRepository categoryRepository;


    @Override
    public CategoryResponse createCategory(CategoryRequest request) {
        // map form request to entity
        Category category = categoryMapper.toEntity(request);

        if(categoryRepository.existsByName(request.name())){
            // throw conflict exception handler
//            throw new RuntimeException("Category already exists");
            throw new ResourceAlreadyExistException("Category with name = "+ request.name() + "already exists" );

        }
        // TODO: check if the name already exit
        var newCategory = categoryRepository.save(category);
        return categoryMapper.toResponse(newCategory);
    }

    @Override
    public void deleteCategory(Integer id) {
//       if(categoryRepository.existsById(id)){
//           categoryRepository.deleteById(id);
//           return true;
//       }
//        return false;
        if(!categoryRepository.existsById(id)){
            throw new NoSuchElementException("Category with id = "+ id + "does not exist");
        }
        categoryRepository.deleteById(id);
    }

    @Override
    public Page<CategoryResponse> findAllCategory(Pageable pageable) {
//        return categoryRepository.findAll(pageable)
//                .map(categoryMapper::toResponse);

        return categoryRepository.findAllByIsDeletedFalse(pageable)
                .map(categoryMapper::toResponse);
    }

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();


    }
    @Override
    public CategoryResponse findById(Integer id) {
        var category = categoryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Category with id = " + id + "do not exist"));
        return categoryMapper.toResponse(category);

    }

    @Override
    public List<CategoryResponse> findByName(String name) {

        return categoryRepository.findByNameContainingIgnoreCaseAndIsDeletedFalse(name)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();

    }

    @Override
    public CategoryResponse updateCategory(Integer id, CategoryRequest request) {
        var category = categoryRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new NoSuchElementException("Category with id = "+ id + "does not exist"));
        if (request.name() != null) category.setName(request.name());
        if (request.description() != null) category.setDescription(request.description());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }
}
