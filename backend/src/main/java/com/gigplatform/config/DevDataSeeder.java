package com.gigplatform.config;

import com.gigplatform.entity.ApplicationStatus;
import com.gigplatform.entity.AvailabilityStatus;
import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobApplication;
import com.gigplatform.entity.JobStatus;
import com.gigplatform.entity.Rating;
import com.gigplatform.entity.Role;
import com.gigplatform.entity.Skill;
import com.gigplatform.entity.User;
import com.gigplatform.entity.WorkGiverProfile;
import com.gigplatform.entity.WorkerProfile;
import com.gigplatform.repository.JobApplicationRepository;
import com.gigplatform.repository.JobRepository;
import com.gigplatform.repository.RatingRepository;
import com.gigplatform.repository.SkillRepository;
import com.gigplatform.repository.UserRepository;
import com.gigplatform.repository.WorkGiverProfileRepository;
import com.gigplatform.repository.WorkerProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Configuration
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder {

    private static final String SEED_MARKER_EMAIL = "ramesh.worker@gigconnect.app";
    private static final String DEMO_PASSWORD = "Password1";

    private final SeedProperties seedProperties;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkGiverProfileRepository workGiverProfileRepository;
    private final SkillRepository skillRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final RatingRepository ratingRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    @Order(2)
    CommandLineRunner seedDemoData() {
        return args -> {
            if (!seedProperties.isDemoData()) {
                log.info("Demo data seeding disabled");
                return;
            }
            if (userRepository.existsByEmail(SEED_MARKER_EMAIL)) {
                log.info("Demo data already present — skipping seed");
                return;
            }
            seedDemoDataInternal();
        };
    }

    @Transactional
    void seedDemoDataInternal() {
        Skill electrician = requireSkill("Electrician");
        Skill plumber = requireSkill("Plumber");
        Skill cook = requireSkill("Cook");
        Skill delivery = requireSkill("Delivery Helper");
        Skill restaurant = requireSkill("Restaurant Helper");

        User ramesh = createUser("Ramesh Kumar", "ramesh.worker@gigconnect.app", "9876543210", Role.ROLE_WORKER);
        User priya = createUser("Priya Sharma", "priya.worker@gigconnect.app", "9876543211", Role.ROLE_WORKER);
        User suresh = createUser("Suresh Vel", "suresh.worker@gigconnect.app", "9876543212", Role.ROLE_WORKER);

        User spiceGiver = createUser("Anita Reddy", "spice.giver@gigconnect.app", "9876543220", Role.ROLE_WORK_GIVER);
        User eventsGiver = createUser("Karthik Menon", "events.giver@gigconnect.app", "9876543221", Role.ROLE_WORK_GIVER);

        createWorkerProfile(ramesh, "Licensed electrician with 5 years of commercial experience.", 5,
                new BigDecimal("180.00"), Set.of(electrician, plumber));
        createWorkerProfile(priya, "Experienced cook for restaurants and catering events.", 3,
                new BigDecimal("150.00"), Set.of(cook, restaurant));
        createWorkerProfile(suresh, "Reliable delivery and event helper.", 2,
                new BigDecimal("120.00"), Set.of(delivery, restaurant));

        createWorkGiverProfile(spiceGiver, "Spice Route Restaurant", "Family restaurant in Salem needing weekend staff.");
        createWorkGiverProfile(eventsGiver, "Salem Events Co.", "Event management company for weddings and corporate events.");

        Job openRestaurant = createJob(spiceGiver, "Weekend Restaurant Helper", "Help with food prep and serving on Saturday.",
                "Restaurant Helper", "Salem", new BigDecimal("900.00"), 6, JobStatus.OPEN);
        Job openElectrician = createJob(eventsGiver, "Stage Lighting Setup", "Assist with lighting setup for a corporate event.",
                "Electrician", "Salem", new BigDecimal("1200.00"), 8, JobStatus.OPEN);
        Job openCook = createJob(spiceGiver, "Wedding Catering Cook", "Cook for a 200-guest wedding buffet.",
                "Cook", "Salem", new BigDecimal("2500.00"), 10, JobStatus.OPEN);

        Job selectedPlumber = createJob(eventsGiver, "Venue Plumbing Check", "Inspect and fix minor plumbing before an event.",
                "Plumber", "Salem", new BigDecimal("800.00"), 4, JobStatus.WORKER_SELECTED);
        selectedPlumber.setSelectedWorker(ramesh);
        jobRepository.save(selectedPlumber);
        createApplication(selectedPlumber, ramesh, new BigDecimal("750.00"), "Available immediately.", ApplicationStatus.ACCEPTED);
        createApplication(selectedPlumber, priya, new BigDecimal("700.00"), "Can assist if needed.", ApplicationStatus.REJECTED);

        Job inProgressDelivery = createJob(spiceGiver, "Supply Delivery Run", "Deliver ingredients to three branch kitchens.",
                "Delivery Helper", "Salem", new BigDecimal("600.00"), 5, JobStatus.IN_PROGRESS);
        inProgressDelivery.setSelectedWorker(suresh);
        jobRepository.save(inProgressDelivery);
        createApplication(inProgressDelivery, suresh, new BigDecimal("550.00"), "Have own two-wheeler.", ApplicationStatus.ACCEPTED);

        Job completedRestaurant = createJob(spiceGiver, "Sunday Brunch Service", "Completed brunch service for 80 guests.",
                "Restaurant Helper", "Salem", new BigDecimal("1000.00"), 7, JobStatus.COMPLETED);
        completedRestaurant.setSelectedWorker(priya);
        jobRepository.save(completedRestaurant);
        createApplication(completedRestaurant, priya, new BigDecimal("950.00"), "Handled brunch service.", ApplicationStatus.ACCEPTED);
        createRating(completedRestaurant, spiceGiver, priya, 5, "Excellent service and very professional.");

        Job completedEvent = createJob(eventsGiver, "Corporate Event Setup", "Completed setup and teardown for corporate gala.",
                "Electrician", "Salem", new BigDecimal("1500.00"), 8, JobStatus.COMPLETED);
        completedEvent.setSelectedWorker(ramesh);
        jobRepository.save(completedEvent);
        createApplication(completedEvent, ramesh, new BigDecimal("1400.00"), "Handled all electrical work.", ApplicationStatus.ACCEPTED);
        createRating(completedEvent, eventsGiver, ramesh, 4, "Good work, arrived on time.");

        createJob(spiceGiver, "Cancelled Festival Stall", "Job cancelled due to venue change.",
                "Cook", "Salem", new BigDecimal("500.00"), 4, JobStatus.CANCELLED);

        createApplication(openRestaurant, suresh, new BigDecimal("850.00"), "Available on weekends.", ApplicationStatus.PENDING);
        createApplication(openCook, priya, new BigDecimal("2300.00"), "Experienced with large catering.", ApplicationStatus.PENDING);

        log.info("Demo data seeded: 3 workers, 2 work givers, 8 jobs, applications, and 2 ratings");
        log.info("Demo login password for all accounts: {}", DEMO_PASSWORD);
    }

    private Skill requireSkill(String name) {
        return skillRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new IllegalStateException("Missing skill: " + name));
    }

    private User createUser(String name, String email, String phone, Role role) {
        return userRepository.save(User.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .password(passwordEncoder.encode(DEMO_PASSWORD))
                .role(role)
                .build());
    }

    private void createWorkerProfile(User user, String bio, int experienceYears, BigDecimal hourlyRate, Set<Skill> skills) {
        WorkerProfile profile = WorkerProfile.builder()
                .user(user)
                .bio(bio)
                .experienceYears(experienceYears)
                .hourlyRate(hourlyRate)
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .skills(new HashSet<>(skills))
                .build();
        workerProfileRepository.save(profile);
    }

    private void createWorkGiverProfile(User user, String businessName, String bio) {
        WorkGiverProfile profile = WorkGiverProfile.builder()
                .user(user)
                .businessName(businessName)
                .bio(bio)
                .build();
        workGiverProfileRepository.save(profile);
    }

    private Job createJob(User workGiver, String title, String description, String category, String location,
                          BigDecimal budget, int durationHours, JobStatus status) {
        return jobRepository.save(Job.builder()
                .workGiver(workGiver)
                .title(title)
                .description(description)
                .category(category)
                .location(location)
                .budget(budget)
                .durationHours(durationHours)
                .status(status)
                .build());
    }

    private void createApplication(Job job, User worker, BigDecimal proposedPrice, String message,
                                   ApplicationStatus status) {
        jobApplicationRepository.save(JobApplication.builder()
                .job(job)
                .worker(worker)
                .proposedPrice(proposedPrice)
                .message(message)
                .status(status)
                .build());
    }

    private void createRating(Job job, User fromUser, User toUser, int rating, String review) {
        ratingRepository.save(Rating.builder()
                .job(job)
                .fromUser(fromUser)
                .toUser(toUser)
                .rating(rating)
                .review(review)
                .build());
    }
}
