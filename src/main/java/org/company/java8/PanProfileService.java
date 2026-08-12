package com.los.mvp.pan;

import com.los.mvp.common.exception.BadRequestException;
import com.los.mvp.mock.MockCustomer;
import com.los.mvp.mock.MockCustomerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class PanProfileService {

    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");
    private static final String BYPASS_PAN = "EQCPA9154E";

    private final MockCustomerRegistry mockCustomerRegistry;

    /* ── 1. fetchPanProfileDetails ──────────────────────────────── */

    public PanApiResponse<PanProfileData> fetchPanProfileDetails(PanProfileRequest req) {
        validateApplicationUuid(req.applicationUuid(), "fetchPanProfileDetails");
        validatePanNumber(req.panNumber(), "fetchPanProfileDetails");
        String pan = req.panNumber().trim().toUpperCase();
        log.info("[PAN-PROFILE] applicationUuid={} pan={}", req.applicationUuid(), maskPan(pan));

        if (BYPASS_PAN.equalsIgnoreCase(pan)) {
            return PanApiResponse.success("PAN Validation Successfully Verified!!",
                    new PanProfileData("true", "true", "true", "Active", true));
        }

        Optional<MockCustomer> customer = mockCustomerRegistry.findByPan(pan);
        if (customer.isEmpty()) {
            return PanApiResponse.error(404, "PAN Validation Failed To Verified!!", null);
        }

        MockCustomer c = customer.get();
        boolean aadhaarLinked = req.aadhaarNumber() == null || req.aadhaarNumber().isBlank()
                || (c.aadhaar() != null && c.aadhaar().trim().equals(req.aadhaarNumber().trim()));

        return PanApiResponse.success("PAN Validation Successfully Verified!!",
                new PanProfileData("true", aadhaarLinked ? "true" : "false", "true", "Active", true));
    }

    /* ── 2. validateCfrCheck ────────────────────────────────────── */

    public PanApiResponse<CfrData> validateCfrCheck(ValidateCfrRequest req) {
        validateApplicationUuid(req.applicationUuid(), "validateCfrCheck");
        validatePanNumber(req.panNumber(), "validateCfrCheck");
        String pan = req.panNumber().trim().toUpperCase();
        log.info("[CFR-CHECK] applicationUuid={} pan={}", req.applicationUuid(), maskPan(pan));

        if (BYPASS_PAN.equalsIgnoreCase(pan)) {
            return PanApiResponse.success("Validate CFR Check Successfully Verified!!", new CfrData("false"));
        }

        boolean known = mockCustomerRegistry.findByPan(pan).isPresent();
        if (!known) {
            return PanApiResponse.error(404, "Validate CFR Check Failed To Verified!!", null);
        }
        return PanApiResponse.success("Validate CFR Check Successfully Verified!!", new CfrData("false"));
    }

    /* ── 3. checkNameMatch ──────────────────────────────────────── */

    public PanApiResponse<NameMatchResultData> checkNameMatch(ApplicantNameMatchRequest req) {
        if (req.applicationUuid() == null || req.applicationUuid().isBlank())
            throw new BadRequestException("applicationUuid is required for checkNameMatch");
        if (req.applicantName() == null || req.applicantName().isBlank())
            throw new BadRequestException("applicantName is required for checkNameMatch");
        if (req.applicantUuid() == null || req.applicantUuid().isBlank())
            throw new BadRequestException("applicantUuid is required for checkNameMatch");

        String submittedName = req.applicantName().trim().replaceAll("\\s+", " ");
        Optional<MockCustomer> byName = mockCustomerRegistry.all().stream()
                .filter(c -> c.fullName() != null &&
                        c.fullName().trim().replaceAll("\\s+", " ").equalsIgnoreCase(submittedName))
                .findFirst();

        boolean matched = byName.isPresent();
        String resolvedName = matched ? byName.get().fullName() : submittedName;

        if (!matched) {
            return PanApiResponse.error(404, "Pan and Applicant Name Match checked Failed!!!",
                    new NameMatchResultData(req.applicationUuid(), resolvedName, "PAN",
                            false, "0 %", "BORROWER", req.applicantUuid()));
        }
        return PanApiResponse.success("Pan and Applicant Name Match checked Successfully!!!",
                new NameMatchResultData(req.applicationUuid(), resolvedName, "PAN",
                        true, "100 %", "BORROWER", req.applicantUuid()));
    }

    /* ── 4. checkPanAndAadhaarName ──────────────────────────────── */

    public PanApiResponse<PanAadhaarNameMatchData> checkPanAndAadhaarName(PanAadhaarNameMatchRequest req) {
        if (req.applicationUuid() == null || req.applicationUuid().isBlank())
            throw new BadRequestException("applicationUuid is required for checkPanAndAadhaarName");

        String panName    = req.panName()    != null ? req.panName().trim()    : "";
        String aadhaarName = req.aadhaarName() != null ? req.aadhaarName().trim() : "";

        boolean isMatched = !panName.isEmpty() && !aadhaarName.isEmpty() &&
                panName.replaceAll("\\s+", " ").equalsIgnoreCase(aadhaarName.replaceAll("\\s+", " "));

        PanAadhaarNameMatchData data = new PanAadhaarNameMatchData(
                req.applicationUuid(), req.applicantUuid(),
                aadhaarName.isEmpty() ? panName : aadhaarName,
                "PAN", panName, "AADHAAR", true, isMatched,
                isMatched ? "100%" : "0%", isMatched ? "Match Found" : "Match Not Found"
        );

        if (isMatched) {
            return PanApiResponse.success("Pan and Aadhaar Name Match checked Successfully!!!", data);
        }
        log.warn("[PAN-AADHAAR-NAME] Name mismatch — panName='{}' aadhaarName='{}'", panName, aadhaarName);
        return PanApiResponse.error(200, "Pan and Aadhaar Name Match Failed!!!", data);
    }

    /* ── Helpers ────────────────────────────────────────────────── */

    private static void validateApplicationUuid(String uuid, String method) {
        if (uuid == null || uuid.isBlank())
            throw new BadRequestException("applicationUuid is required for " + method);
    }

    private static void validatePanNumber(String pan, String method) {
        if (pan == null || pan.isBlank())
            throw new BadRequestException("panNumber is required for " + method);
        if (!PAN_PATTERN.matcher(pan.trim().toUpperCase()).matches())
            throw new BadRequestException("Invalid PAN format '" + pan + "'");
    }

    private static String maskPan(String pan) {
        if (pan == null || pan.length() < 4) return "***";
        return pan.substring(0, 2) + "****" + pan.charAt(pan.length() - 1);
    }
}
