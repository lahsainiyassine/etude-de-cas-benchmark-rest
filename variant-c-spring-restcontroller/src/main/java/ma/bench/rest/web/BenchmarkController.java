package ma.bench.rest.web;

import lombok.RequiredArgsConstructor;
import ma.bench.rest.entity.Category;
import ma.bench.rest.entity.Item;
import ma.bench.rest.repo.CategoryRepository;
import ma.bench.rest.repo.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class BenchmarkController {
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @GetMapping("/categories")
    public Page<Category> listCategories(@RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        return categoryRepository.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<Category> getCategory(@PathVariable Long id) {
        return categoryRepository.findById(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/categories")
    public Category createCategory(@RequestBody Category category) {
        category.setUpdatedAt(Instant.now());
        return categoryRepository.save(category);
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category req) {
        return categoryRepository.findById(id).map(cat -> {
            cat.setCode(req.getCode());
            cat.setName(req.getName());
            cat.setUpdatedAt(Instant.now());
            return ResponseEntity.ok(categoryRepository.save(cat));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories/{id}/items")
    public Page<ItemDto> getCategoryItems(@PathVariable Long id,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "50") int size) {
        return itemRepository.findByCategoryId(id, PageRequest.of(page, size)).map(ItemDto::from);
    }

    @GetMapping("/items")
    public Page<ItemDto> listItems(@RequestParam(required = false) Long categoryId,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "50") int size) {
        Page<Item> p = (categoryId != null)
                ? itemRepository.findByCategoryId(categoryId, PageRequest.of(page, size))
                : itemRepository.findAll(PageRequest.of(page, size));
        return p.map(ItemDto::from);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ItemDto> getItem(@PathVariable Long id) {
        return itemRepository.findById(id).map(ItemDto::from).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/items")
    public ResponseEntity<ItemDto> createItem(@RequestBody Map<String, Object> body) {
        Long catId = Long.valueOf(body.get("categoryId").toString());
        return categoryRepository.findById(catId).map(cat -> {
            Item item = new Item();
            item.setSku(body.get("sku").toString());
            item.setName(body.get("name").toString());
            item.setPrice(new BigDecimal(body.get("price").toString()));
            item.setStock(Integer.valueOf(body.get("stock").toString()));
            item.setCategory(cat);
            item.setUpdatedAt(Instant.now());
            return ResponseEntity.ok(ItemDto.from(itemRepository.save(item)));
        }).orElse(ResponseEntity.badRequest().build());
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ItemDto> updateItem(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return itemRepository.findById(id).map(item -> {
            if (body.containsKey("sku")) item.setSku(body.get("sku").toString());
            if (body.containsKey("name")) item.setName(body.get("name").toString());
            if (body.containsKey("price")) item.setPrice(new BigDecimal(body.get("price").toString()));
            if (body.containsKey("stock")) item.setStock(Integer.valueOf(body.get("stock").toString()));
            item.setUpdatedAt(Instant.now());
            return ResponseEntity.ok(ItemDto.from(itemRepository.save(item)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record ItemDto(Long id, String sku, String name, BigDecimal price, Integer stock, Long categoryId, Instant updatedAt) {
        static ItemDto from(Item i) {
            return new ItemDto(i.getId(), i.getSku(), i.getName(), i.getPrice(), i.getStock(), i.getCategory().getId(), i.getUpdatedAt());
        }
    }
}
