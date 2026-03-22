package lt.viko.eif.documenttimestamp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lt.viko.eif.documenttimestamp.blockchain.FileTimestampContract;
import lt.viko.eif.documenttimestamp.dto.SignResponse;
import lt.viko.eif.documenttimestamp.dto.VerifyResponse;
import lt.viko.eif.documenttimestamp.util.HashUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimestampService {

    private final FileTimestampContract contract;
    private final HashUtil hashUtil;
    private final Credentials credentials;

    public SignResponse signFile(MultipartFile file) throws Exception {
        byte[] hashBytes = hashUtil.hashFile(file);
        String hashHex = hashUtil.toHexString(hashBytes);
        String fileName = file.getOriginalFilename();

        log.info("Signing file: {} | hash: {}", fileName, hashHex);

        TransactionReceipt receipt = contract.signFile(hashBytes, fileName);

        log.info("Transaction submitted: {}", receipt.getTransactionHash());

        return SignResponse.builder()
                .fileHash(hashHex)
                .fileName(fileName)
                .transactionHash(receipt.getTransactionHash())
                .signerAddress(credentials.getAddress())
                .status(receipt.getStatus().equals("0x1") ? "SUCCESS" : "FAILED")
                .build();
    }

    public VerifyResponse verifyFile(MultipartFile file) throws Exception {
        byte[] hashBytes = hashUtil.hashFile(file);
        String hashHex = hashUtil.toHexString(hashBytes);

        log.info("Verifying file hash: {}", hashHex);

        FileTimestampContract.VerifyResult result = contract.verifyFile(hashBytes);

        if (!result.exists()) {
            return VerifyResponse.builder()
                    .fileHash(hashHex)
                    .verified(false)
                    .message("This file has not been signed on the blockchain.")
                    .build();
        }

        return VerifyResponse.builder()
                .fileHash(hashHex)
                .verified(true)
                .signerAddress(result.signer())
                .blockTimestamp(result.timestamp())
                .signedAt(Instant.ofEpochSecond(result.timestamp()).toString())
                .fileName(result.fileName())
                .message("File signature verified successfully.")
                .build();
    }

    public VerifyResponse verifyByHash(String hashHex) throws Exception {
        byte[] hashBytes = hashUtil.hexToBytes(hashHex);
        FileTimestampContract.VerifyResult result = contract.verifyFile(hashBytes);

        if (!result.exists()) {
            return VerifyResponse.builder()
                    .fileHash(hashHex)
                    .verified(false)
                    .message("No record found for this hash.")
                    .build();
        }

        return VerifyResponse.builder()
                .fileHash(hashHex)
                .verified(true)
                .signerAddress(result.signer())
                .blockTimestamp(result.timestamp())
                .signedAt(Instant.ofEpochSecond(result.timestamp()).toString())
                .fileName(result.fileName())
                .message("File signature verified successfully.")
                .build();
    }
}
