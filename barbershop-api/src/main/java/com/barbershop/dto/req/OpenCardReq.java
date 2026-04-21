package com.barbershop.dto.req;

import lombok.Data;

@Data
public class OpenCardReq {
    private Long userId;
    private String cardType;
    private String cardName;
}
