package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class WithdrawalDTO {
    private Long id;
    private String channel;
    private String txType;
    private String referenceId;
    private LocalDate requestedAt;
    private LocalDate succeededAt;
    private BigDecimal amount;
    private String txStatus;
    private String bankAccountMasked;
}
