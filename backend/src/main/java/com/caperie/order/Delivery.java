package com.caperie.order;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 배송 정보 */
@Embeddable
public record Delivery(@NotBlank @Size(max = 30) String receiverName,
                       @NotBlank @Pattern(regexp = "[0-9-]{9,20}") String phone,
                       @NotBlank @Size(max = 200) String address,
                       @Size(max = 100) String addressDetail,
                       @Size(max = 200) String message) {
}
