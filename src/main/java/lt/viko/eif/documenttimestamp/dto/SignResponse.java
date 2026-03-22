package lt.viko.eif.documenttimestamp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignResponse {
    private String fileHash;
    private String fileName;
    private String transactionHash;
    private String signerAddress;
    private String status;
}
