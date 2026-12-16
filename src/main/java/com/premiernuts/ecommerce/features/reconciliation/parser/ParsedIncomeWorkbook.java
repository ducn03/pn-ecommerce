package com.premiernuts.ecommerce.features.reconciliation.parser;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ParsedIncomeWorkbook {
    private List<ParsedIncomeRow> incomeRows = new ArrayList<>();
    private List<ParsedWithdrawalRow> withdrawalRows = new ArrayList<>();
}
