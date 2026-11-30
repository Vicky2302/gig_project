package com.gigplatform.config;

import com.gigplatform.entity.Skill;
import com.gigplatform.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final SkillRepository skillRepository;

    @Bean
    @Order(1)
    CommandLineRunner seedSkills() {
        return args -> {
            List<String> defaultSkills = List.of(
                    "Electrician",
                    "Plumber",
                    "Cook",
                    "Delivery Helper",
                    "Restaurant Helper"
            );

            for (String name : defaultSkills) {
                if (!skillRepository.existsByNameIgnoreCase(name)) {
                    skillRepository.save(Skill.builder().name(name).build());
                }
            }

            log.info("Skills seed check complete ({} skills in database)", skillRepository.count());
        };
    }
}
