package ma.bench.jersey.ws;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import ma.bench.jersey.entity.Category;
import ma.bench.jersey.entity.Item;
import ma.bench.jersey.repo.CategoryRepository;
import ma.bench.jersey.repo.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Component
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class BenchmarkResource {
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @GET
    @Path("/categories")
    public Page<Category> listCategories(@QueryParam("page") @DefaultValue("0") int page,
                                         @QueryParam("size") @DefaultValue("20") int size) {
        return categoryRepository.findAll(PageRequest.of(page, size));
    }

    @GET
    @Path("/categories/{id}")
    public Response getCategory(@PathParam("id") Long id) {
        return categoryRepository.findById(id)
                .map(c -> Response.ok(c).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Path("/categories")
    public Category createCategory(Category category) {
        category.setUpdatedAt(Instant.now());
        return categoryRepository.save(category);
    }

    @PUT
    @Path("/categories/{id}")
    public Response updateCategory(@PathParam("id") Long id, Category req) {
        return categoryRepository.findById(id).map(cat -> {
            cat.setCode(req.getCode());
            cat.setName(req.getName());
            cat.setUpdatedAt(Instant.now());
            return Response.ok(categoryRepository.save(cat)).build();
        }).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/categories/{id}")
    public Response deleteCategory(@PathParam("id") Long id) {
        categoryRepository.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/categories/{id}/items")
    public Page<ItemDto> getCategoryItems(@PathParam("id") Long id,
                                          @QueryParam("page") @DefaultValue("0") int page,
                                          @QueryParam("size") @DefaultValue("50") int size) {
        return itemRepository.findByCategoryId(id, PageRequest.of(page, size)).map(ItemDto::from);
    }

    @GET
    @Path("/items")
    public Page<ItemDto> listItems(@QueryParam("categoryId") Long categoryId,
                                   @QueryParam("page") @DefaultValue("0") int page,
                                   @QueryParam("size") @DefaultValue("50") int size) {
        Page<Item> p = (categoryId != null)
                ? itemRepository.findByCategoryId(categoryId, PageRequest.of(page, size))
                : itemRepository.findAll(PageRequest.of(page, size));
        return p.map(ItemDto::from);
    }

    @GET
    @Path("/items/{id}")
    public Response getItem(@PathParam("id") Long id) {
        return itemRepository.findById(id).map(ItemDto::from)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @Path("/items")
    public Response createItem(Map<String, Object> body) {
        Long catId = Long.valueOf(body.get("categoryId").toString());
        return categoryRepository.findById(catId).map(cat -> {
            Item item = new Item();
            item.setSku(body.get("sku").toString());
            item.setName(body.get("name").toString());
            item.setPrice(new BigDecimal(body.get("price").toString()));
            item.setStock(Integer.valueOf(body.get("stock").toString()));
            item.setCategory(cat);
            item.setUpdatedAt(Instant.now());
            return Response.ok(ItemDto.from(itemRepository.save(item))).build();
        }).orElse(Response.status(Response.Status.BAD_REQUEST).build());
    }

    @PUT
    @Path("/items/{id}")
    public Response updateItem(@PathParam("id") Long id, Map<String, Object> body) {
        return itemRepository.findById(id).map(item -> {
            if (body.containsKey("sku")) item.setSku(body.get("sku").toString());
            if (body.containsKey("name")) item.setName(body.get("name").toString());
            if (body.containsKey("price")) item.setPrice(new BigDecimal(body.get("price").toString()));
            if (body.containsKey("stock")) item.setStock(Integer.valueOf(body.get("stock").toString()));
            item.setUpdatedAt(Instant.now());
            return Response.ok(ItemDto.from(itemRepository.save(item))).build();
        }).orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/items/{id}")
    public Response deleteItem(@PathParam("id") Long id) {
        itemRepository.deleteById(id);
        return Response.noContent().build();
    }

    public record ItemDto(Long id, String sku, String name, BigDecimal price, Integer stock, Long categoryId, Instant updatedAt) {
        static ItemDto from(Item i) {
            return new ItemDto(i.getId(), i.getSku(), i.getName(), i.getPrice(), i.getStock(), i.getCategory().getId(), i.getUpdatedAt());
        }
    }
}
