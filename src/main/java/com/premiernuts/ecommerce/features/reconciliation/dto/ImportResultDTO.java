package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportResultDTO {
    private String channel;
    private int orderRowsProcessed;
    private int orderInserted;
    private int orderUpdated;
    private int incomeRowsProcessed;
    private int incomeMatched;
    private int withdrawalRowsProcessed;
    private int discrepancyOrders;
    private String message;
}
