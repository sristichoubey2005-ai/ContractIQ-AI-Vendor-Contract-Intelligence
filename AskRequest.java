package com.contractiq.dto;

import lombok.Data;

@Data
public class AskRequest {
    private Long contractId;
    private String question;
}