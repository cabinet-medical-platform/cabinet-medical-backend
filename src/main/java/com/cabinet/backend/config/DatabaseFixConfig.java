package com.cabinet.backend.config;

import com.cabinet.backend.enums.MotifRendezVous;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.Arrays;
import java.util.stream.Collectors;

@Configuration
public class DatabaseFixConfig {

    @Bean
    public CommandLineRunner fixDatabaseConstraints(JdbcTemplate jdbcTemplate) {
        return args -> {
            try {
                // Construct the list of allowed values dynamically from the Enum
                String allowedValues = Arrays.stream(MotifRendezVous.values())
                        .map(Enum::name)
                        .map(name -> "'" + name + "'")
                        .collect(Collectors.joining(", "));

                // Drop the constraint
                jdbcTemplate.execute("ALTER TABLE rendez_vous DROP CONSTRAINT IF EXISTS rendez_vous_motif_check");
                
                // Add the constraint with dynamic values
                String sql = "ALTER TABLE rendez_vous ADD CONSTRAINT rendez_vous_motif_check CHECK (motif IN (" + allowedValues + "))";
                jdbcTemplate.execute(sql);
                
                System.out.println("✅ Constraint rendez_vous_motif_check updated successfully with values: " + allowedValues);
            } catch (Exception e) {
                System.err.println("⚠️ Warning: Could not update database constraint: " + e.getMessage());
            }
        };
    }
}