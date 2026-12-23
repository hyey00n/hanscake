package com.caperie.product;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BrandControllerTest {

    @Autowired
    BrandController brandController;

    @Test
    void 브랜드를_모두_조회한다() {
        assertThat(brandController.findAll()).hasSize(7)
                .first().extracting(BrandController.BrandResponse::name).isEqualTo("투썸플레이스");
    }
}
