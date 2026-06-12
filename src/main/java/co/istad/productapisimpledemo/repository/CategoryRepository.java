package co.istad.productapisimpledemo.repository;

import co.istad.productapisimpledemo.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository  extends JpaRepository<Category, Integer> {
   // derived qeuries
    Boolean existsByName(String name);
    Page<Category> findAllByIsDeletedFalse(Pageable pageable);
    Optional<Category> findByIdAndIsDeletedFalse(Integer id);
    List<Category> findByNameContainingIgnoreCaseAndIsDeletedFalse(String name);

    @Modifying
    @Query("UPDATE category_tbl c SET c.isDeleted = true WHERE c.id = :id")
    void softDeleteById(@Param("id") Integer id);

 Integer id(Integer id);
}
