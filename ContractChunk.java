package com.contractiq.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "contract_chunks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContractChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "contract_id")
    private Contract contract;

    private Integer chunkIndex;
    private Integer pageNumber;
    private String sectionTitle;
    private String clauseNumber;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String vectorId;
}