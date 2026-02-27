package stark.bank.challenge.config;

import com.starkbank.Project;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.nio.file.Files;
import java.nio.file.Path;

@Data
@Configuration
@ConfigurationProperties(prefix = "starkbank")
public class StarkBankConfig {
    private String projectId;
    private String privateKey;
    private String environment;
    private TransferConfig transfer;

    @Data
    public static class TransferConfig {
        private String bankCode;
        private String branchCode;
        private String accountNumber;
        private String taxId;
        private String name;
    }

    @Bean
    @Profile("local")
    public Project starkBankProjectLocal() throws Exception {

        privateKey = Files.readString(Path.of(privateKey));

        Project project = new Project(
                environment,
                projectId,
                privateKey
        );
        /**
         * Tive que setar dessa forma porque na SDK esta estar usando o user do settings e não do parametro
         * java
         * public static Event parse(String content, String signature, User user) throws Exception {
         *     return Parse.parseAndVerify(data, content, signature, Settings.user);
         *     //                                                      ^^^^^^^^^^^^
         *     // Deveria usar o parâmetro 'user', mas usa Settings.user
         * }
         */
        com.starkbank.Settings.user = project;
        
        return project;
    }

    @Bean
    @Profile("!local")
    public Project starkBankProject() throws Exception {

        String key = privateKey;
        
        // Decodifica base64 se necessário
        if (!privateKey.startsWith("-----BEGIN")) {
            key = new String(java.util.Base64.getDecoder().decode(privateKey));
        }

        Project project = new Project(
                environment,
                projectId,
                key
        );
        
        com.starkbank.Settings.user = project;
        
        return project;
    }
}
