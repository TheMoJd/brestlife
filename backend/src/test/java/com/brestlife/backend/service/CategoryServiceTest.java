package com.brestlife.backend.service;

import com.brestlife.backend.entity.CategoryEntity;
import com.brestlife.backend.repository.CategoryRepository;
import com.brestlife.generate.dto.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    private CategoryRepository repository;
    private CategoryService service;

    @BeforeEach
    void setUp() {
        repository = mock(CategoryRepository.class);
        service = new CategoryService(repository);
    }

    @Test
    void getCategoryByIdMapsEntityToDto() {
        when(repository.findById(1)).thenReturn(Optional.of(entity(1, "Museums", Category.TypeEnum.PLACE)));

        Optional<Category> result = service.getCategoryById(1);

        assertTrue(result.isPresent());
        assertEquals("Museums", result.get().getSubCategory());
        assertEquals(Category.TypeEnum.PLACE, result.get().getType());
    }

    @Test
    void getCategoryByIdReturnsEmptyWhenMissing() {
        when(repository.findById(42)).thenReturn(Optional.empty());

        assertTrue(service.getCategoryById(42).isEmpty());
    }

    @Test
    void listCategoriesByTypeReturnsOnlyRepositoryMatches() {
        when(repository.findByType(Category.TypeEnum.JOB)).thenReturn(List.of(
                entity(1, "Internship", Category.TypeEnum.JOB),
                entity(2, "Student job", Category.TypeEnum.JOB)));

        List<Category> result = service.listCategoriesByType(Category.TypeEnum.JOB);

        assertEquals(List.of("Internship", "Student job"),
                result.stream().map(Category::getSubCategory).toList());
    }

    @Test
    void updateCategoryKeepsThePathId() {
        when(repository.existsById(5)).thenReturn(true);
        when(repository.save(any(CategoryEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        Category update = new Category();
        update.setId(999);
        update.setSubCategory("Concerts");
        update.setType(Category.TypeEnum.EVENT);

        Category result = service.updateCategoryById(5, update);

        ArgumentCaptor<CategoryEntity> saved = ArgumentCaptor.forClass(CategoryEntity.class);
        verify(repository).save(saved.capture());
        assertEquals(5, saved.getValue().getId());
        assertEquals(5, result.getId());
        assertEquals("Concerts", result.getSubCategory());
    }

    @Test
    void updateUnknownCategoryFailsWithoutSaving() {
        when(repository.existsById(5)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.updateCategoryById(5, new Category()));
        verify(repository, never()).save(any());
    }

    @Test
    void deleteUnknownCategoryFailsWithoutDeleting() {
        when(repository.existsById(8)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> service.deleteCategoryById(8));
        verify(repository, never()).deleteById(any());
    }

    private static CategoryEntity entity(int id, String subCategory, Category.TypeEnum type) {
        CategoryEntity entity = new CategoryEntity();
        entity.setId(id);
        entity.setSubCategory(subCategory);
        entity.setType(type);
        return entity;
    }
}
