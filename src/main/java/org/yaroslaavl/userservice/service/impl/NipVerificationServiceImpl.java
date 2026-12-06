package org.yaroslaavl.userservice.service.impl;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaroslaavl.userservice.database.entity.Company;
import org.yaroslaavl.userservice.database.repository.CompanyRepository;
import org.yaroslaavl.userservice.dto.integrations.CompanyExecutedDto;
import org.yaroslaavl.userservice.dto.integrations.GusRootElement;
import org.yaroslaavl.userservice.mapper.CompanyMapper;
import org.yaroslaavl.userservice.service.NipVerificationService;
import org.yaroslaavl.userservice.service.soap.GusReportClient;

import java.io.StringReader;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NipVerificationServiceImpl implements NipVerificationService {

    private final CompanyMapper companyMapper;
    private final CompanyRepository companyRepository;
    private final GusReportClient gusReportClient;

    @Override
    public CompanyExecutedDto verification(String nip, String email) {
        Optional<Company> companyByNip = companyRepository.findCompanyByNip(nip);
        log.info("Entered nip: {}", nip);

        if (companyByNip.isEmpty()) {
            try {
                String report = gusReportClient.findByNip(nip);
                if (report == null || report.trim().isEmpty()) {
                    throw new RuntimeException("GUS report is empty or null");
                }

                JAXBContext jaxbContext = JAXBContext.newInstance(GusRootElement.class);
                Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                GusRootElement root = (GusRootElement) unmarshaller.unmarshal(new StringReader(report));

                return root.getDane();
            } catch (Exception e) {
                log.error("Error during verification NIP: {}", e.getMessage(), e);
                throw new RuntimeException("Error during NIP verification: " + e.getMessage(), e);
            }
        }

        return companyMapper.toExecutedDto(companyByNip.get());
    }
}
