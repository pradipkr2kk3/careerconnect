package com.careerconnect.config;

import com.careerconnect.entity.Skill;
import com.careerconnect.entity.User;
import com.careerconnect.repository.SkillRepository;
import com.careerconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    public static final String ADMIN_EMAIL = "adminofcareerconnect@gmail.com";
    public static final String ADMIN_PASSWORD = "Pradipkr@123";
    private static final String OLD_ADMIN_EMAIL = "admin@careerconnect.com";

    private final UserRepository users;
    private final SkillRepository skills;

    @Override
    public void run(String... args) {
        if (!OLD_ADMIN_EMAIL.equalsIgnoreCase(ADMIN_EMAIL)) {
            users.findByEmail(OLD_ADMIN_EMAIL).ifPresent(oldAdmin -> {
                try {
                    users.delete(oldAdmin);
                    System.out.println(">>> Old admin deleted: " + OLD_ADMIN_EMAIL);
                } catch (Exception ex) {
                    oldAdmin.setRole("USER");
                    users.save(oldAdmin);
                    System.out.println(">>> Old admin demoted to USER: " + OLD_ADMIN_EMAIL);
                }
            });
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User admin = users.findByEmail(ADMIN_EMAIL).orElseGet(User::new);
        admin.setUserName("Administrator");
        admin.setEmail(ADMIN_EMAIL);
        admin.setPassword(encoder.encode(ADMIN_PASSWORD));
        admin.setAddress("Head office");
        admin.setRole("ADMIN");
        users.save(admin);
        System.out.println(">>> Admin synced: " + ADMIN_EMAIL);

        if (skills.count() == 0) {
            String[][] seed = {
                {"Java", "Programming"}, {"Spring Boot", "Programming"}, {"Python", "Programming"},
                {"JavaScript", "Programming"}, {"SQL", "Database"}, {"PostgreSQL", "Database"},
                {"HTML & CSS", "Web"}, {"React", "Web"}, {"Data Analysis", "Analytics"},
                {"Communication", "Soft skill"}, {"Project Management", "Management"}, {"Teamwork", "Soft skill"}
            };
            for (String[] s : seed) {
                Skill skill = new Skill();
                skill.setSkillName(s[0]);
                skill.setSkillCategory(s[1]);
                skills.save(skill);
            }
        }
    }
}