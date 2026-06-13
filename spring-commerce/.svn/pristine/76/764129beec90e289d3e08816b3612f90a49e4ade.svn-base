package com.commerce.controller;

import com.commerce.model.CartItem;
import com.commerce.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")

public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** 장바구니 조회 */
    @GetMapping("/{sessionId}")
    public Map<String, Object> getCart(@PathVariable String sessionId) {
        List<CartItem> items = cartService.getCart(sessionId);
        BigDecimal total = cartService.getTotal(sessionId);

        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("total", total);
        result.put("count", items.size());
        return result;
    }

    /** 장바구니 담기 */
    @PostMapping("/add")
    public ResponseEntity<CartItem> addToCart(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.get("sessionId");
        Long productId = Long.valueOf(body.get("productId").toString());
        int quantity = Integer.parseInt(body.getOrDefault("quantity", 1).toString());
        CartItem item = cartService.addToCart(sessionId, productId, quantity);
        return ResponseEntity.ok(item);
    }

    /** 수량 변경 */
    @PutMapping("/{cartItemId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long cartItemId,
                                            @RequestBody Map<String, Object> body) {
        int quantity = Integer.parseInt(body.get("quantity").toString());
        CartItem updated = cartService.updateQuantity(cartItemId, quantity);
        if (updated == null) {
            return ResponseEntity.ok(Map.of("message", "항목 삭제됨"));
        }
        return ResponseEntity.ok(updated);
    }

    /** 항목 삭제 */
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long cartItemId) {
        cartService.removeItem(cartItemId);
        return ResponseEntity.noContent().build();
    }

    /** 장바구니 전체 비우기 */
    @DeleteMapping("/clear/{sessionId}")
    public ResponseEntity<Void> clearCart(@PathVariable String sessionId) {
        cartService.clearCart(sessionId);
        return ResponseEntity.noContent().build();
    }

    /** 주문 완료 (장바구니 비우기) */
    @PostMapping("/order/{sessionId}")
    public ResponseEntity<Map<String, Object>> placeOrder(@PathVariable String sessionId) {
        List<CartItem> items = cartService.getCart(sessionId);
        if (items.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "장바구니가 비어있습니다."));
        }
        BigDecimal total = cartService.getTotal(sessionId);
        cartService.clearCart(sessionId);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "주문이 완료되었습니다!");
        result.put("orderTotal", total);
        result.put("itemCount", items.size());
        return ResponseEntity.ok(result);
    }
}
