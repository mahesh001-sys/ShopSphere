
package com.shopsphere.category;

import com.shopsphere.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setDescription("Electronic products");
        category.setActive(true);
    }

    @Test
    void createCategoryShouldSaveCategoryWithNullId() {
        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category result = categoryService.createCategory(category);

        assertNull(result.getId());
        assertEquals("Electronics", result.getName());
        verify(categoryRepository).save(category);
    }

    @Test
    void createCategoryShouldRejectDuplicateName() {
        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> categoryService.createCategory(category));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void getAllCategoriesShouldReturnAllCategories() {
        when(categoryRepository.findAll()).thenReturn(List.of(category));

        List<Category> result = categoryService.getAllCategories();

        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).getName());
    }

    @Test
    void getActiveCategoriesShouldReturnActiveCategories() {
        when(categoryRepository.findByActiveTrue())
                .thenReturn(List.of(category));

        List<Category> result = categoryService.getActiveCategories();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());
        verify(categoryRepository).findByActiveTrue();
    }

    @Test
    void getCategoryByIdShouldReturnCategory() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        Category result = categoryService.getCategoryById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Electronics", result.getName());
    }

    @Test
    void getCategoryByIdShouldThrowWhenNotFound() {
        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(99L));
    }

    @Test
    void getCategoryByNameShouldReturnCategory() {
        when(categoryRepository.findByNameIgnoreCase("electronics"))
                .thenReturn(Optional.of(category));

        Category result = categoryService.getCategoryByName("electronics");

        assertEquals("Electronics", result.getName());
    }

    @Test
    void getCategoryByNameShouldThrowWhenNotFound() {
        when(categoryRepository.findByNameIgnoreCase("Unknown"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> categoryService.getCategoryByName("Unknown"));
    }

    @Test
    void updateCategoryShouldUpdateExistingCategory() {
        Category updatedCategory = new Category();
        updatedCategory.setName("Home Appliances");
        updatedCategory.setDescription("Home appliance products");
        updatedCategory.setActive(false);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase("Home Appliances"))
                .thenReturn(false);
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category result = categoryService.updateCategory(1L, updatedCategory);

        assertEquals("Home Appliances", result.getName());
        assertEquals("Home appliance products", result.getDescription());
        assertFalse(result.getActive());
        verify(categoryRepository).save(category);
    }

    @Test
    void updateCategoryShouldRejectDuplicateName() {
        Category updatedCategory = new Category();
        updatedCategory.setName("Books");
        updatedCategory.setDescription("Books");
        updatedCategory.setActive(true);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase("Books"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> categoryService.updateCategory(1L, updatedCategory));

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategoryShouldAllowSameNameIgnoringCase() {
        Category updatedCategory = new Category();
        updatedCategory.setName("ELECTRONICS");
        updatedCategory.setDescription("Updated description");
        updatedCategory.setActive(true);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Category result = categoryService.updateCategory(1L, updatedCategory);

        assertEquals("ELECTRONICS", result.getName());
        assertEquals("Updated description", result.getDescription());
        verify(categoryRepository, never())
                .existsByNameIgnoreCase(anyString());
        verify(categoryRepository).save(category);
    }

    @Test
    void deleteCategoryShouldDeleteExistingCategory() {
        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }
}
