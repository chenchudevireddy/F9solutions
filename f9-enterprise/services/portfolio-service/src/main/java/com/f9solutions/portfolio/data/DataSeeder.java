package com.f9solutions.portfolio.data;

import com.f9solutions.portfolio.model.Project;
import com.f9solutions.portfolio.model.ProjectStatus;
import com.f9solutions.portfolio.model.Testimonial;
import com.f9solutions.portfolio.repository.ProjectRepository;
import com.f9solutions.portfolio.repository.TestimonialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Seeds sample portfolio data on first startup if the database is empty.
 * Data represents real-world project types typical for a software consultancy.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ProjectRepository projectRepository;
    private final TestimonialRepository testimonialRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedProjects();
        seedTestimonials();
    }

    // ----------------------------------------------------------------
    // Projects
    // ----------------------------------------------------------------

    private void seedProjects() {
        if (projectRepository.count() > 0) {
            log.info("Projects already seeded — skipping.");
            return;
        }

        List<Project> projects = List.of(

            Project.builder()
                .title("HealthTrack Patient Portal")
                .slug("healthtrack-patient-portal")
                .shortDescription(
                    "A HIPAA-compliant patient portal allowing patients to view records, " +
                    "book appointments and message care teams in real time.")
                .fullDescription(
                    "F9 Solutions designed and built a comprehensive patient-facing portal for " +
                    "HealthTrack Medical Group, one of the fastest-growing outpatient networks in " +
                    "the Northeast US. The platform replaced three disconnected legacy tools with " +
                    "a single React SPA backed by a Spring Boot microservices API.\n\n" +
                    "Key capabilities include role-based access for patients, nurses and physicians, " +
                    "real-time appointment scheduling powered by WebSockets, secure document upload " +
                    "for lab results and imaging reports, and a FHIR-compliant REST API that " +
                    "integrates with the client's existing EHR system.\n\n" +
                    "The portal handles over 40 000 monthly active users with sub-200 ms p95 " +
                    "response times, deployed on AWS EKS with automated blue-green releases.")
                .category("Enterprise Software")
                .tags("React,Spring Boot,PostgreSQL,AWS,EKS,WebSocket,FHIR,Docker")
                .clientName("HealthTrack Medical Group")
                .clientUrl("https://healthtrack-example.com")
                .projectUrl("https://portal.healthtrack-example.com")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/healthtrack-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/healthtrack-1.webp",
                    "https://assets.f9solutions.dev/portfolio/healthtrack-2.webp",
                    "https://assets.f9solutions.dev/portfolio/healthtrack-3.webp"))
                .techStack(List.of("React 18", "TypeScript", "Spring Boot 3", "PostgreSQL 15",
                    "Redis", "AWS EKS", "Terraform", "GitHub Actions"))
                .status(ProjectStatus.PUBLISHED)
                .featured(true)
                .sortOrder(1)
                .startDate(LocalDate.of(2023, 1, 10))
                .endDate(LocalDate.of(2023, 8, 25))
                .build(),

            Project.builder()
                .title("LogiFlow Supply Chain Platform")
                .slug("logiflow-supply-chain-platform")
                .shortDescription(
                    "End-to-end supply chain visibility platform connecting 200+ suppliers " +
                    "with real-time shipment tracking, predictive analytics and ERP integration.")
                .fullDescription(
                    "LogiFlow needed to replace a 15-year-old on-premise system that was " +
                    "blocking their expansion into Southeast Asian markets. F9 Solutions " +
                    "delivered a cloud-native platform in eight months.\n\n" +
                    "The architecture uses an event-driven backbone (Apache Kafka) to ingest " +
                    "telemetry from IoT sensors on shipping containers, normalise data from " +
                    "five third-party logistics APIs, and surface it through a live dashboard " +
                    "and alerting engine.\n\n" +
                    "Machine-learning models trained on three years of historical data provide " +
                    "72-hour delay predictions with 87 % accuracy, cutting demurrage charges by " +
                    "31 % in the first quarter of operation.")
                .category("Enterprise Software")
                .tags("Angular,Kafka,Microservices,ML,AWS,IoT,ERP Integration")
                .clientName("LogiFlow International")
                .clientUrl("https://logiflow-example.com")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/logiflow-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/logiflow-1.webp",
                    "https://assets.f9solutions.dev/portfolio/logiflow-2.webp"))
                .techStack(List.of("Angular 17", "Java 21", "Apache Kafka", "MongoDB",
                    "Python (ML)", "AWS Lambda", "Docker", "Kubernetes"))
                .status(ProjectStatus.PUBLISHED)
                .featured(true)
                .sortOrder(2)
                .startDate(LocalDate.of(2022, 9, 1))
                .endDate(LocalDate.of(2023, 4, 30))
                .build(),

            Project.builder()
                .title("Novu E-Commerce Mobile App")
                .slug("novu-ecommerce-mobile-app")
                .shortDescription(
                    "Cross-platform iOS and Android shopping app with personalised " +
                    "recommendations, AR product preview and one-tap checkout.")
                .fullDescription(
                    "Novu is a D2C fashion brand that wanted to migrate from a third-party " +
                    "marketplace to a first-party mobile experience that could own the full " +
                    "customer relationship.\n\n" +
                    "F9 Solutions built the app with Flutter for simultaneous iOS and Android " +
                    "delivery, reducing time-to-market by four months compared to native " +
                    "development. The backend is a GraphQL API sitting in front of a " +
                    "microservices cluster, handling 15 000 concurrent sessions on peak sale days.\n\n" +
                    "The AR try-on feature uses Apple ARKit and Google ARCore via a shared Dart " +
                    "plugin, enabling customers to visualise garments in their space before purchase. " +
                    "Conversion rate on products with AR previews is 2.4× the site-wide average.")
                .category("Mobile App Development")
                .tags("Flutter,Dart,GraphQL,ARKit,ARCore,Stripe,Firebase")
                .clientName("Novu Fashion")
                .clientUrl("https://novu-example.com")
                .projectUrl("https://apps.apple.com/novu-example")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/novu-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/novu-1.webp",
                    "https://assets.f9solutions.dev/portfolio/novu-2.webp",
                    "https://assets.f9solutions.dev/portfolio/novu-3.webp"))
                .techStack(List.of("Flutter 3", "Dart", "GraphQL", "Node.js", "PostgreSQL",
                    "Stripe", "Firebase", "ARKit", "ARCore"))
                .status(ProjectStatus.PUBLISHED)
                .featured(true)
                .sortOrder(3)
                .startDate(LocalDate.of(2023, 3, 15))
                .endDate(LocalDate.of(2023, 11, 10))
                .build(),

            Project.builder()
                .title("CivicPulse Open Data Portal")
                .slug("civicpulse-open-data-portal")
                .shortDescription(
                    "Municipal open-data platform surfacing 300+ datasets to citizens and " +
                    "developers via a searchable catalogue, REST API and interactive maps.")
                .fullDescription(
                    "The City of Westfield engaged F9 Solutions to build a modern open-data " +
                    "infrastructure as part of their digital-government initiative.\n\n" +
                    "The portal ingests data from 14 city departments through scheduled " +
                    "ETL pipelines, validates schemas and publishes versioned datasets in CSV, " +
                    "JSON and GeoJSON formats. A developer API key system allows third-party " +
                    "apps to consume live feeds with rate limiting and usage analytics.\n\n" +
                    "Interactive choropleth and point maps are powered by Mapbox GL JS. " +
                    "The platform is fully WCAG 2.1 AA accessible and supports English, Spanish " +
                    "and Mandarin through a CMS-driven translation workflow.")
                .category("Web Application Development")
                .tags("Next.js,Python,ETL,PostgreSQL,Mapbox,Open Data,WCAG")
                .clientName("City of Westfield")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/civicpulse-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/civicpulse-1.webp",
                    "https://assets.f9solutions.dev/portfolio/civicpulse-2.webp"))
                .techStack(List.of("Next.js 14", "Python 3.12", "FastAPI", "PostgreSQL 15",
                    "Mapbox GL JS", "Apache Airflow", "Azure"))
                .status(ProjectStatus.PUBLISHED)
                .featured(false)
                .sortOrder(4)
                .startDate(LocalDate.of(2022, 6, 1))
                .endDate(LocalDate.of(2022, 12, 20))
                .build(),

            Project.builder()
                .title("Finterra Wealth Management Dashboard")
                .slug("finterra-wealth-management-dashboard")
                .shortDescription(
                    "Real-time portfolio analytics dashboard for independent financial advisors " +
                    "with live market data, risk modelling and PDF reporting.")
                .fullDescription(
                    "Finterra needed a white-label analytics suite to sell to their network of " +
                    "300 independent financial advisors (IFAs). The existing product was a " +
                    "spreadsheet-based workflow that couldn't scale.\n\n" +
                    "F9 Solutions rebuilt the product as a multi-tenant SaaS platform. Each IFA " +
                    "firm gets an isolated workspace with branded colours and logo. Live price " +
                    "feeds are sourced from a WebSocket connection to a market-data vendor, " +
                    "pushed through a normalisation layer and stored in a time-series database.\n\n" +
                    "Risk modelling runs Monte Carlo simulations serverlessly on AWS Lambda, " +
                    "completing 10 000-iteration runs in under 3 seconds. PDF reports are " +
                    "generated on-demand using a headless Chromium pipeline and stored in S3.")
                .category("Web Application Development")
                .tags("Vue.js,Python,TimescaleDB,AWS Lambda,WebSocket,Multi-tenant SaaS,PDF")
                .clientName("Finterra Wealth Technologies")
                .clientUrl("https://finterra-example.com")
                .projectUrl("https://app.finterra-example.com")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/finterra-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/finterra-1.webp",
                    "https://assets.f9solutions.dev/portfolio/finterra-2.webp"))
                .techStack(List.of("Vue.js 3", "TypeScript", "Python 3.12", "TimescaleDB",
                    "Redis", "AWS Lambda", "S3", "Terraform"))
                .status(ProjectStatus.PUBLISHED)
                .featured(false)
                .sortOrder(5)
                .startDate(LocalDate.of(2023, 5, 1))
                .endDate(LocalDate.of(2024, 1, 15))
                .build(),

            Project.builder()
                .title("EduPath Learning Management System")
                .slug("edupath-learning-management-system")
                .shortDescription(
                    "Scalable LMS built for a network of 80 K+ university students with " +
                    "live classes, adaptive quizzes and LTI-compatible grade sync.")
                .fullDescription(
                    "EduPath University Consortium required an LMS that could replace Moodle " +
                    "for eight member institutions while preserving their existing course content " +
                    "and Grade Center integrations.\n\n" +
                    "The platform supports synchronous live lectures via WebRTC (up to 500 " +
                    "concurrent attendees per session), asynchronous video content hosted on " +
                    "a private CDN, and adaptive-learning quiz paths that adjust difficulty " +
                    "based on historical student performance using a Bayesian knowledge model.\n\n" +
                    "LTI 1.3 connectors allow grade passback to each institution's existing " +
                    "SIS. The migration tooling F9 built ingested 12 years of Moodle course " +
                    "archives with zero content loss, validated against an automated test suite " +
                    "of 4 200 assertions.")
                .category("Enterprise Software")
                .tags("React,WebRTC,Node.js,MongoDB,LTI,Adaptive Learning,CDN")
                .clientName("EduPath University Consortium")
                .coverImageUrl("https://assets.f9solutions.dev/portfolio/edupath-cover.webp")
                .imageUrls(List.of(
                    "https://assets.f9solutions.dev/portfolio/edupath-1.webp",
                    "https://assets.f9solutions.dev/portfolio/edupath-2.webp",
                    "https://assets.f9solutions.dev/portfolio/edupath-3.webp"))
                .techStack(List.of("React 18", "Node.js 20", "MongoDB", "WebRTC", "Redis",
                    "LTI 1.3", "AWS CloudFront", "Docker", "Kubernetes"))
                .status(ProjectStatus.PUBLISHED)
                .featured(true)
                .sortOrder(6)
                .startDate(LocalDate.of(2022, 2, 1))
                .endDate(LocalDate.of(2023, 1, 31))
                .build()
        );

        projectRepository.saveAll(projects);
        log.info("Seeded {} projects.", projects.size());
    }

    // ----------------------------------------------------------------
    // Testimonials
    // ----------------------------------------------------------------

    private void seedTestimonials() {
        if (testimonialRepository.count() > 0) {
            log.info("Testimonials already seeded — skipping.");
            return;
        }

        List<Testimonial> testimonials = List.of(

            Testimonial.builder()
                .clientName("Dr. Priya Nair")
                .clientRole("Chief Digital Officer")
                .clientCompany("HealthTrack Medical Group")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/priya-nair.webp")
                .text("F9 Solutions transformed a fragmented mix of legacy tools into a " +
                      "single, elegant patient portal that our care teams genuinely enjoy using. " +
                      "Their engineers asked the right questions from day one, understood our " +
                      "HIPAA obligations without being hand-held through them, and delivered " +
                      "every milestone on schedule. Eighteen months on, the platform is still " +
                      "running flawlessly at twice the initial load projection.")
                .rating(5)
                .featured(true)
                .active(true)
                .build(),

            Testimonial.builder()
                .clientName("Marcus Engelhardt")
                .clientRole("VP of Technology")
                .clientCompany("LogiFlow International")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/marcus-engelhardt.webp")
                .text("We had tried twice with other vendors to modernise our supply chain " +
                      "system and failed both times. F9 Solutions took the time to understand " +
                      "the real bottleneck — data quality at the edge — before writing a single " +
                      "line of code. The result cut our demurrage charges by nearly a third in " +
                      "the first quarter. That's not a marketing number; that came straight out " +
                      "of our finance team's report.")
                .rating(5)
                .featured(true)
                .active(true)
                .build(),

            Testimonial.builder()
                .clientName("Aisha Okonkwo")
                .clientRole("Head of Product")
                .clientCompany("Novu Fashion")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/aisha-okonkwo.webp")
                .text("The AR try-on feature F9 built for us is the single biggest driver of " +
                      "our conversion rate improvement this year. What impressed me most was " +
                      "how they handled the cross-platform complexity — one Flutter codebase, " +
                      "ARKit on iOS, ARCore on Android, all feeling native on both. The team " +
                      "communicated clearly throughout and flagged scope risks early enough for " +
                      "us to make real decisions.")
                .rating(5)
                .featured(true)
                .active(true)
                .build(),

            Testimonial.builder()
                .clientName("James Whitfield")
                .clientRole("Director of Digital Services")
                .clientCompany("City of Westfield")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/james-whitfield.webp")
                .text("Working with a government budget and timeline constraints, we needed " +
                      "a partner who could deliver quality without overruns. F9 Solutions did " +
                      "exactly that. The open-data portal launched on time, passed our " +
                      "accessibility audit on the first submission, and has already seen " +
                      "over 200 third-party integrations from local developers. The city " +
                      "council is now commissioning Phase 2.")
                .rating(5)
                .featured(false)
                .active(true)
                .build(),

            Testimonial.builder()
                .clientName("Sophie Beaumont")
                .clientRole("CEO")
                .clientCompany("Finterra Wealth Technologies")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/sophie-beaumont.webp")
                .text("We went from a spreadsheet product to a credible SaaS platform in " +
                      "nine months. F9's architects made multi-tenancy feel like a first-class " +
                      "feature rather than an afterthought, and their approach to security " +
                      "gave our IFA clients the confidence they needed to sign enterprise " +
                      "contracts. The Monte Carlo engine running in under three seconds is " +
                      "something our competitors still can't match.")
                .rating(5)
                .featured(true)
                .active(true)
                .build(),

            Testimonial.builder()
                .clientName("Prof. Daniel Cho")
                .clientRole("CTO")
                .clientCompany("EduPath University Consortium")
                .clientAvatarUrl("https://assets.f9solutions.dev/avatars/daniel-cho.webp")
                .text("Migrating twelve years of course archives across eight institutions " +
                      "without losing a single file — and validating it with 4 200 automated " +
                      "assertions — is exactly the kind of rigour you need when faculty " +
                      "livelihoods depend on the content. F9 Solutions brought that discipline " +
                      "to every phase of the project. The LMS has been live for over a year " +
                      "with zero unplanned downtime during exam periods.")
                .rating(5)
                .featured(true)
                .active(true)
                .build()
        );

        testimonialRepository.saveAll(testimonials);
        log.info("Seeded {} testimonials.", testimonials.size());
    }
}
