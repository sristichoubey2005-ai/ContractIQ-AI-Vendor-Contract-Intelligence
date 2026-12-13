package com.contractiq.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contracts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;

    private String title;
    private String contractNumber;
    private String fileName;
    private String filePath;

    private LocalDate startDate;
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    private String paymentTerms;
    private String terminationNotice;
    private Boolean autoRenewal = false;

    @ManyToOne
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    private LocalDateTime uploadedAt = LocalDateTime.now();
    private boolean searchable = false;

    public enum Status {
        DRAFT, ACTIVE, EXPIRING_SOON, EXPIRED, TERMINATED
    }
}