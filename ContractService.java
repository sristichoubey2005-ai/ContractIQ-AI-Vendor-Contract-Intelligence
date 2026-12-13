package com.contractiq.service;

import com.contractiq.entity.Contract;
import com.contractiq.entity.ContractChunk;
import com.contractiq.entity.User;
import com.contractiq.entity.Vendor;
import com.contractiq.repository.ContractChunkRepository;
import com.contractiq.repository.ContractRepository;
import com.contractiq.repository.UserRepository;
import com.contractiq.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final ContractChunkRepository chunkRepository;
    private final VendorRepository vendorRepository;
    private final UserRepository userRepository;
    private final PdfProcessingService pdfProcessingService;

    public Contract uploadContract(MultipartFile file, String title, String vendorName,
                                   LocalDate startDate, LocalDate expiryDate) throws Exception {

        // Save file
        String filePath = pdfProcessingService.saveFile(file);

        // Get current logged-in user
        // Temporary: use first admin user if no authenticated user
        User uploadedBy = userRepository.findByEmail("sristi@contractiq.com")
                .orElseGet(() -> userRepository.findAll().stream().findFirst()
                        .orElseThrow(() -> new RuntimeException("No user found in    databaseRegister first.")));
        // Find or create vendor
        Vendor vendor = vendorRepository.findAll().stream()
                .filter(v -> v.getName().equalsIgnoreCase(vendorName))
                .findFirst()
                .orElseGet(() -> {
                    Vendor newVendor = Vendor.builder().name(vendorName).build();
                    return vendorRepository.save(newVendor);
                });

        // Create contract
        Contract contract = Contract.builder()
                .title(title)
                .vendor(vendor)
                .fileName(file.getOriginalFilename())
                .filePath(filePath)
                .startDate(startDate)
                .expiryDate(expiryDate)
                .status(Contract.Status.ACTIVE)
                .uploadedBy(uploadedBy)
                .searchable(false)
                .build();

        contract = contractRepository.save(contract);

        // Extract text + chunk
        List<String> pages = pdfProcessingService.extractTextByPage(filePath);
        List<String> chunks = pdfProcessingService.chunkText(pages);

        int index = 0;
        for (String chunkText : chunks) {
            ContractChunk chunk = ContractChunk.builder()
                    .contract(contract)
                    .chunkIndex(index++)
                    .content(chunkText)
                    .build();
            chunkRepository.save(chunk);
        }

        contract.setSearchable(true);
        return contractRepository.save(contract);
    }

    public List<Contract> getAllContracts() {
        return contractRepository.findAll();
    }

    public Contract getContractById(Long id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contract not found"));
    }
}