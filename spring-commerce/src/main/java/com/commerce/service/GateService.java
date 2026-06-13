package com.commerce.service;

import com.commerce.model.Product;
import com.commerce.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Jenkins REST API Gate Plugin 이 호출하는 게이트 판단 로직.
 * 각 메서드는 게이트 통과 여부(true/false)를 반환합니다.
 */
@Service
public class GateService {

    private final ProductRepository productRepository;

    public GateService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * 시스템 헬스 게이트.
     * DB가 정상적으로 접근 가능하고 상품 데이터가 1건 이상 존재하면 true.
     */
    public boolean isSystemHealthy() {
        try {
            return productRepository.count() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 특정 상품 재고 가용 게이트.
     * 해당 상품이 존재하고 재고(stock)가 1 이상이면 true.
     *
     * @param productId 상품 ID
     */
    public boolean isProductAvailable(Long productId) {
        Optional<Product> product = productRepository.findById(productId);
        if (product.isEmpty()) {
            return false;
        }
        Integer stock = product.get().getStock();
        return stock != null && stock > 0;
    }

    /**
     * 최소 재고 보유 게이트.
     * minStock 이상의 재고를 보유한 상품이 하나라도 존재하면 true.
     *
     * @param minStock 최소 재고 수량 (1 이상)
     */
    public boolean hasMinimumStock(int minStock) {
        int threshold = Math.max(minStock - 1, 0);
        List<Product> products = productRepository.findByStockGreaterThan(threshold);
        return !products.isEmpty();
    }
}
