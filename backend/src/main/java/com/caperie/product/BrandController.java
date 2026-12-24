package com.caperie.product;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 브랜드 목록 요청을 받는 곳. 로그인하지 않아도 볼 수 있다. */
@RestController
public class BrandController {

    private final BrandRepository brandRepository;

    public BrandController(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    @GetMapping("/api/v1/brands")
    public List<BrandResponse> findAll() {
        // stream().map(...): 목록을 하나씩 돌면서 화면에 보낼 모양으로 바꾼다.
        return brandRepository.findAllByOrderById().stream()
                .map(brand -> new BrandResponse(brand.getId(), brand.getName()))
                .toList();
    }

    public record BrandResponse(Long id, String name) {
    }
}
