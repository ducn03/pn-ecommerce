package com.premiernuts.ecommerce.features.reconciliation.parser;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ParsedWithdrawalRow {
    private String txType;
    private String referenceId;
    private LocalDate requestedAt;
    private LocalDate succeededAt;
    private BigDecimal amount = BigDecimal.ZERO;
    private String txStatus;
    private String bankAccountMasked;
}
