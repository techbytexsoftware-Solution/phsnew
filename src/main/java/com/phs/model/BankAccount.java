package com.phs.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "bankaccounts")
public class BankAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String accountNo;
    private String accountHolderName;
    private String ifscCode;
    private String branchName;
    private String bankHolderMobile;
    private String branchAddress;
    private String pincode;
}
