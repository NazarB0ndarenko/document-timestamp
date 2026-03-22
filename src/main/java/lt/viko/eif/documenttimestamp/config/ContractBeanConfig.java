package lt.viko.eif.documenttimestamp.config;

import lt.viko.eif.documenttimestamp.blockchain.FileTimestampContract;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.StaticGasProvider;

@Configuration
public class ContractBeanConfig {

    @Bean
    public FileTimestampContract fileTimestampContract(
            Web3j web3j,
            Credentials credentials,
            StaticGasProvider gasProvider,
            BlockchainConfig blockchainConfig) {

        return new FileTimestampContract(
                web3j, credentials, gasProvider,
                blockchainConfig.getContractAddress()
        );
    }
}
