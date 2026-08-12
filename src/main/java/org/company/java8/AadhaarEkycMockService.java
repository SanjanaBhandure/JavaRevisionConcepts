package com.los.mvp.mock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class AadhaarEkycMockService {

    public static final String FIXED_DEMO_OTP = "123456";
    private static final Pattern AADHAAR_PATTERN = Pattern.compile("^[0-9]{12}$");

    private final ConcurrentHashMap<String, String> pendingOtps = new ConcurrentHashMap<>();
    private final MockCustomerRegistry mockCustomerRegistry;

    public AadhaarEkycResult.SendOtp sendOtp(String rawAadhaar) {
        if (rawAadhaar == null || rawAadhaar.isBlank()) {
            return new AadhaarEkycResult.SendOtp(false, null, 0, 0, "Aadhaar number is required");
        }
        String aadhaar = normalise(rawAadhaar);
        if (!AADHAAR_PATTERN.matcher(aadhaar).matches()) {
            return new AadhaarEkycResult.SendOtp(false, null, 0, 0, "Invalid Aadhaar number — must be 12 digits");
        }
        if (aadhaar.startsWith("0000")) {
            return new AadhaarEkycResult.SendOtp(false, null, 0, 0, "Aadhaar number blocked at UIDAI — eKYC not allowed");
        }
        String refId = "EKYC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        pendingOtps.put(refId, aadhaar);
        log.info("[MOCK-AADHAAR] sendOtp refId={} last4={}", refId, last4(aadhaar));
        return new AadhaarEkycResult.SendOtp(true, refId, 30, 600,
                "OTP sent to the registered mobile (demo OTP is " + FIXED_DEMO_OTP + ")");
    }

    public AadhaarEkycResult.Verify verify(String refId, String otp, String aadhaarFallback) {
        if (refId == null || refId.isBlank()) {
            return verifyFail(null, "Reference id is required");
        }
        if (!FIXED_DEMO_OTP.equals(otp == null ? null : otp.trim())) {
            return verifyFail(refId, "Incorrect OTP — demo OTP is " + FIXED_DEMO_OTP);
        }
        String aadhaar = pendingOtps.getOrDefault(refId,
                aadhaarFallback != null ? normalise(aadhaarFallback) : null);
        if (aadhaar == null || !AADHAAR_PATTERN.matcher(aadhaar).matches()) {
            return verifyFail(refId, "Reference id expired or unknown — re-send OTP");
        }
        pendingOtps.remove(refId);
        log.info("[MOCK-AADHAAR] verify success refId={} last4={}", refId, last4(aadhaar));
        return buildVerifyResponse(aadhaar, refId);
    }

    private AadhaarEkycResult.Verify buildVerifyResponse(String aadhaar, String refId) {
        Optional<MockCustomer> found = mockCustomerRegistry.all().stream()
                .filter(c -> aadhaar.equals(c.normalisedAadhaar()))
                .findFirst();

        if (found.isEmpty()) {
            log.warn("[MOCK-AADHAAR] Aadhaar ...{} not in mock-customers.json", last4(aadhaar));
            return verifyFail(refId, "Aadhaar not found in mock registry — add it to mock-customers.json");
        }

        MockCustomer c = found.get();
        MockCustomer.MockAddress a = c.address();

        AadhaarEkycResult.Address address = new AadhaarEkycResult.Address(
                a != null ? nvl(a.careOf())      : "",
                a != null ? nvl(a.house())       : "",
                a != null ? nvl(a.street())      : "",
                a != null ? nvl(a.landmark())    : "",
                a != null ? nvl(a.locality())    : "",
                a != null ? nvl(a.vtc())         : "",
                a != null ? nvl(a.subDistrict()) : "",
                a != null ? nvl(a.district())    : "",
                a != null ? nvl(a.state())       : "",
                a != null ? nvl(a.pincode())     : "",
                a != null ? nvl(a.country())     : "India"
        );

        String genderCode = "FEMALE".equalsIgnoreCase(c.gender()) ? "F" : "M";
        String maskedAadhaar = "XXXX-XXXX-" + aadhaar.substring(8);

        return new AadhaarEkycResult.Verify(
                true, refId, maskedAadhaar,
                c.fullName(),
                c.dob() != null ? c.dob() : "",
                genderCode, address,
                "data:image/jpeg;base64,/9j/4AAQSkZJRgABA\u2026(truncated in mock)",
                "eKYC verified"
        );
    }

    private static AadhaarEkycResult.Verify verifyFail(String refId, String msg) {
        return new AadhaarEkycResult.Verify(false, refId, null, null, null, null, null, null, msg);
    }

    private static String normalise(String raw) {
        return raw == null ? "" : raw.replaceAll("[\\s-]", "");
    }

    private static String nvl(String s) { return s != null ? s : ""; }

    private static String last4(String aadhaar) {
        return aadhaar == null || aadhaar.length() < 4
                ? "****" : "****" + aadhaar.substring(aadhaar.length() - 4);
    }
}
