package lt.viko.eif.documenttimestamp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.StaticGasProvider;

import java.math.BigInteger;

@Configuration
@ConfigurationProperties(prefix = "blockchain")
@Data
public class BlockchainConfig {

    private String nodeUrl;
    private String privateKey;
    private String contractAddress;
    private long gasLimit;
    private long gasPrice;

    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(nodeUrl));
    }

    @Bean
    public Credentials credentials() {
        return Credentials.create(privateKey);
    }

    @Bean
    public StaticGasProvider gasProvider() {
        return new StaticGasProvider(
                BigInteger.valueOf(gasPrice),
                BigInteger.valueOf(gasLimit)
        );
    }
}