package lt.viko.eif.documenttimestamp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyResponse {
    private String fileHash;
    private boolean verified;
    private String signerAddress;
    private Long blockTimestamp;
    private String signedAt;
    private String fileName;
    private String message;
}