package com.banking.dto.response;


import com.banking.client.dto.Transaction;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class CustomerHistory {

private String name;
private BigDecimal balance;
private List<Transaction> topUpTransactions;
private List<Transaction> purchaseAndRefund;

}
