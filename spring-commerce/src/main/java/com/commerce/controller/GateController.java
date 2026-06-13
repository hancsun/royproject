package com.commerce.controller;

import com.commerce.service.GateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Jenkins REST API Gate Plugin 전용 게이트 컨트롤러.
 *
 * 모든 엔드포인트는 GET 방식으로 true 또는 false(JSON Boolean)를 반환합니다.
 * Jenkins 플러그인의 isTrue() 판별 로직은 응답 바디가 "true" 일 때 게이트를 엽니다.
 *
 * 등록 예시 (Manage Jenkins → System → REST API Gate Plugin):
 *   이름   : health-gate
 *   URL    : http://spring-commerce:8080/api/gate/health
 *   Method : GET
 */
@RestController
@RequestMapping("/api/gate")
@CrossOrigin(origins = "*")
public class GateController {

    private final GateService gateService;

    public GateController(GateService gateService) {
        this.gateService = gateService;
    }

    /**
     * 시스템 헬스 게이트.
     *
     * GET /api/gate/health
     * → true  : DB 정상 + 상품 데이터 존재 → 빌드 진행
     * → false : DB 오류 또는 데이터 없음  → 빌드 중단
     */
    @GetMapping("/health")
    public ResponseEntity<Boolean> health() {
        return ResponseEntity.ok(gateService.isSystemHealthy());
    }

    /**
     * 특정 상품 재고 가용 게이트.
     *
     * GET /api/gate/product/{id}/available
     * → true  : 해당 상품 재고 1 이상 → 빌드 진행
     * → false : 상품 없음 또는 품절   → 빌드 중단
     *
     * @param id 상품 ID
     */
    @GetMapping("/product/{id}/available")
    public ResponseEntity<Boolean> productAvailable(@PathVariable Long id) {
        return ResponseEntity.ok(gateService.isProductAvailable(id));
    }

    /**
     * 최소 재고 보유 게이트.
     *
     * GET /api/gate/stock?min={n}   (min 생략 시 기본값 1)
     * → true  : min 이상 재고 보유 상품 존재 → 빌드 진행
     * → false : 조건 충족 상품 없음           → 빌드 중단
     *
     * @param min 최소 재고 수량 (기본값: 1)
     */
    @GetMapping("/stock")
    public ResponseEntity<Boolean> minimumStock(
            @RequestParam(name = "min", defaultValue = "1") int min) {
        return ResponseEntity.ok(gateService.hasMinimumStock(min));
    }
}
