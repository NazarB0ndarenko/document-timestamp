package lt.viko.eif.documenttimestamp.blockchain;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.*;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.StaticGasProvider;
import org.web3j.tx.response.PollingTransactionReceiptProcessor;
import org.web3j.tx.response.TransactionReceiptProcessor;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;

public class FileTimestampContract {

    private final Web3j web3j;
    private final Credentials credentials;
    private final StaticGasProvider gasProvider;
    private final String contractAddress;

    public FileTimestampContract(Web3j web3j, Credentials credentials,
                                 StaticGasProvider gasProvider, String contractAddress) {
        this.web3j = web3j;
        this.credentials = credentials;
        this.gasProvider = gasProvider;
        this.contractAddress = contractAddress;
    }

    public TransactionReceipt signFile(byte[] fileHash, String fileName) throws Exception {
        Function function = new Function(
                "signFile",
                Arrays.asList(new Bytes32(fileHash), new Utf8String(fileName)),
                List.of()
        );

        String encodedFunction = FunctionEncoder.encode(function);
        RawTransactionManager txManager = new RawTransactionManager(web3j, credentials);

        EthSendTransaction ethSendTransaction = txManager.sendTransaction(
                gasProvider.getGasPrice("signFile"),
                gasProvider.getGasLimit("signFile"),
                contractAddress,
                encodedFunction,
                BigInteger.ZERO
        );

        if (ethSendTransaction.hasError()) {
            throw new RuntimeException("Transaction failed: " + ethSendTransaction.getError().getMessage());
        }

        String txHash = ethSendTransaction.getTransactionHash();

        TransactionReceiptProcessor receiptProcessor = new PollingTransactionReceiptProcessor(
                web3j,
                TransactionManager.DEFAULT_POLLING_FREQUENCY,
                TransactionManager.DEFAULT_POLLING_ATTEMPTS_PER_TX_HASH
        );

        return receiptProcessor.waitForTransactionReceipt(txHash);
    }

    public VerifyResult verifyFile(byte[] fileHash) throws IOException {
        if (fileHash.length != 32) {
            throw new IllegalArgumentException("Hash must be 32 bytes, got: " + fileHash.length);
        }

        Function function = new Function(
                "verifyFile",
                List.of(new Bytes32(fileHash)),
                Arrays.asList(
                        new TypeReference<Bool>() {},
                        new TypeReference<Address>() {},
                        new TypeReference<Uint256>() {},
                        new TypeReference<Utf8String>() {}
                )
        );

        String encodedFunction = FunctionEncoder.encode(function);
        System.out.println("Encoded call: " + encodedFunction);
        System.out.println("First 10 chars (selector): " + encodedFunction.substring(0, 10));

        EthCall response = web3j.ethCall(
                Transaction.createEthCallTransaction(
                        credentials.getAddress(), contractAddress, encodedFunction
                ),
                DefaultBlockParameterName.LATEST
        ).send();

        System.out.println("EthCall error: " + response.getError());
        System.out.println("EthCall raw value: " + response.getValue());

        if (response.hasError()) {
            throw new RuntimeException("EthCall failed: " + response.getError().getMessage());
        }

        if (response.getValue() == null || response.getValue().equals("0x")) {
            throw new RuntimeException("Empty response from contract");
        }

        List<Type> results = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        System.out.println("Decoded results size: " + results.size());

        if (results.isEmpty()) {
            throw new RuntimeException("ABI decode returned empty");
        }

        boolean exists = ((Bool) results.get(0)).getValue();
        String signer = ((Address) results.get(1)).getValue();
        long timestamp = ((Uint256) results.get(2)).getValue().longValue();
        String fileName = ((Utf8String) results.get(3)).getValue();

        return new VerifyResult(exists, signer, timestamp, fileName);
    }

    public record VerifyResult(boolean exists, String signer, long timestamp, String fileName) {}
}