package de.ityreh.vilicus.finance.internal.service;

import de.ityreh.vilicus.finance.internal.repository.CategoryRepository;
import de.ityreh.vilicus.finance.internal.web.dto.CategoryDto;
import de.ityreh.vilicus.identity.api.AccessControl;
import de.ityreh.vilicus.identity.api.ModuleKey;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categories;
    private final AccessControl access;

    /** Household-global categories, readable by everyone with the finance module. */
    public List<CategoryDto> list() {
        access.requireModule(ModuleKey.FINANCE);
        return categories.findAll(Sort.by("sortOrder")).stream()
                .map(category -> new CategoryDto(category.getId(), category.getName(), category.getColor()))
                .toList();
    }
}
