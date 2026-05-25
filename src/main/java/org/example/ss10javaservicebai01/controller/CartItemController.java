package org.example.ss10javaservicebai01.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ss10javaservicebai01.model.CartItem;
import org.example.ss10javaservicebai01.model.CartItemDTO;
import org.example.ss10javaservicebai01.service.CartItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@Slf4j
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartItemDTO request, BindingResult bindingResult) {
        log.info("Incoming add-to-cart request: userId={}, productId={}, quantity={}", request == null ? null : request.getUserId(), request == null ? null : request.getProductId(), request == null ? null : request.getQuantity());

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining(", "));
            log.warn("Validation failed for add-to-cart request: {}", message);
            return ResponseEntity.badRequest().body(Map.of("message", message));
        }

        CartItem savedItem = cartItemService.addToCart(request);
        log.info("Add-to-cart processed successfully: id={}, userId={}, productId={}, quantity={}", savedItem.getId(), savedItem.getUserId(), savedItem.getProductId(), savedItem.getQuantity());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedItem);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCartByUserId(@PathVariable String userId) {
        log.info("Incoming get-cart request: userId={}", userId);
        List<CartItem> items = cartItemService.getCartItemsByUserId(userId);
        log.info("Get-cart processed successfully: userId={}, itemCount={}", userId, items.size());
        return ResponseEntity.ok(items);
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getAll() {
        log.info("Incoming request to fetch all cart items");
        List<CartItem> items = cartItemService.findAll();
        log.info("Fetch-all processed successfully: itemCount={}", items.size());
        return ResponseEntity.ok(items);
    }

    @GetMapping("/item/{id}")
    public ResponseEntity<CartItem> getById(@PathVariable Long id) {
        log.info("Incoming request to fetch cart item by id={}", id);
        return cartItemService.findById(id)
                .map(item -> {
                    log.info("Fetch-by-id processed successfully: id={}", id);
                    return ResponseEntity.ok(item);
                })
                .orElseGet(() -> {
                    log.warn("Cart item not found by id={}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/item/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody CartItemDTO request, BindingResult bindingResult) {
        log.info("Incoming update request: id={}, userId={}, productId={}, quantity={}", id, request == null ? null : request.getUserId(), request == null ? null : request.getProductId(), request == null ? null : request.getQuantity());

        if (bindingResult.hasErrors()) {
            String message = bindingResult.getFieldErrors().stream()
                    .map(FieldError::getDefaultMessage)
                    .collect(Collectors.joining(", "));
            log.warn("Validation failed for update request: {}", message);
            return ResponseEntity.badRequest().body(Map.of("message", message));
        }

        CartItem updatedItem = cartItemService.update(id, CartItem.builder()
                .userId(request.getUserId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .build());
        log.info("Update processed successfully: id={}, userId={}, productId={}, quantity={}", updatedItem.getId(), updatedItem.getUserId(), updatedItem.getProductId(), updatedItem.getQuantity());
        return ResponseEntity.ok(updatedItem);
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        log.info("Incoming delete request: id={}", id);
        cartItemService.delete(id);
        log.info("Delete processed successfully: id={}", id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Request rejected: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }
}

