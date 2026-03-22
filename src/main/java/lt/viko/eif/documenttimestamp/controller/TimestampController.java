package lt.viko.eif.documenttimestamp.controller;

import lombok.RequiredArgsConstructor;
import lt.viko.eif.documenttimestamp.dto.SignResponse;
import lt.viko.eif.documenttimestamp.dto.VerifyResponse;
import lt.viko.eif.documenttimestamp.service.TimestampService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/api/v1/timestamp")
@RequiredArgsConstructor
@Tag(name = "Timestamp API", description = "Endpoints for file timestamping and blockchain verification")
public class TimestampController {

    private final TimestampService timestampService;

    @Operation(
            summary = "Sign file",
            description = "Uploads a file, generates its hash, and stores the hash on the blockchain"
    )
    @PostMapping(value = "/sign", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SignResponse> signFile(
            @Parameter(description = "File to be signed", required = true)
            @RequestPart("file") MultipartFile file
    ) throws Exception {
        return ResponseEntity.ok(timestampService.signFile(file));
    }

    @Operation(
            summary = "Verify file",
            description = "Uploads a file and checks whether its hash exists on the blockchain"
    )
    @PostMapping(value = "/verify", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VerifyResponse> verifyFile(
            @Parameter(description = "File to verify", required = true)
            @RequestPart("file") MultipartFile file
    ) throws Exception {
        return ResponseEntity.ok(timestampService.verifyFile(file));
    }

    @Operation(
            summary = "Verify by hash",
            description = "Checks if the provided hash exists on the blockchain without uploading a file"
    )
    @GetMapping("/verify/{hash}")
    public ResponseEntity<VerifyResponse> verifyByHash(
            @Parameter(description = "Hash string to verify", example = "abc123...", required = true)
            @PathVariable String hash
    ) throws Exception {
        return ResponseEntity.ok(timestampService.verifyByHash(hash));
    }
}